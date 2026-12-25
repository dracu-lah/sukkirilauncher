// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;

/**
 * Icons drawn from path data instead of one vector XML file each. Every file in the APK costs about 450 B
 * (headers, two signature digests, an arsc entry), so 6 icons as code are smaller. Spec per icon:
 * "viewport,dx,dy;layer;layer", a layer is F(fill) or S(stroke width):(round caps and joins) then SVG path data.
 */
final class Ic extends Drawable {
    static final int BACK = 0, DOWN = 1, X = 2, CHECK = 3, EMPTY = 4, SWIPE = 5, EDIT = 6, HEART = 10, PHONE = 11;
    private static final String[] SPEC = {
        "24,0,0;S1.5:M19 12H5M11 6L5 12 11 18",
        "24,0,0;S1.5:M6 9l6 6 6-6",
        "24,0,0;S1.5:M7 7L17 17M17 7L7 17",
        "24,0,-0.25;S1.5:M5 12.5L9.5 17 19 7.5",
        "24,0,0;S.72:M3 13l3-8h12l3 8v6H3zM3 13h5l1 3h6l1-3h5",
        "24,0,0;S1.25:M14 7l-5 5 5 5M20 7l-5 5 5 5M4 12h3",
        "24,.5,-.5;S1.5:M4 20H8L19 9 15 5 4 16ZM13 7L17 11",
        "",
        "",
        "",
        "24,0,0;FM12 21l-1.5-1.4C5.4 15.4 2 12.3 2 8.5 2 5.4 4.4 3 7.5 3c1.7 0 3.4 .8 4.5 2.1C13.1 3.8 14.8 3 16.5 3 19.6 3 22 5.4 22 8.5c0 3.8-3.4 6.9-8.5 11.1z",
        "40,8,8;FM-8 12A20 20 0 1 1 32 12A20 20 0 1 1 -8 12ZM19.23 15.26l-2.54-.29c-.61-.07-1.21 .14-1.64 .57l-1.84 1.84c-2.83-1.44-5.15-3.75-6.59-6.59l1.85-1.85c.43-.43 .64-1.03 .57-1.64l-.29-2.52c-.12-1.01-.97-1.77-1.99-1.77H5.03c-1.13 0-2.07 .94-2 2.07 .53 8.54 7.36 15.36 15.89 15.89 1.13 .07 2.07-.87 2.07-2v-1.73c.01-1.01-.75-1.86-1.76-1.98z",
        "",
        "",
        "",
        "",
    };
    private final Paint p = new Paint(Paint.FILTER_BITMAP_FLAG), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private android.graphics.Bitmap bmp;
    private final Path[] path;
    private final float[] stroke;
    private final float vw, dx, dy;
    private final boolean mirror;

    Ic(int id) {
        String[] s = SPEC[id].split(";");
        String[] h = s[0].split(",");
        vw = Float.parseFloat(h[0]);
        dx = Float.parseFloat(h[1]);
        dy = Float.parseFloat(h[2]);
        mirror = id == BACK;
        path = new Path[s.length - 1];
        stroke = new float[s.length - 1];
        for (int i = 1; i < s.length; i++) {
            String d = s[i].substring(1);
            if (s[i].charAt(0) == 'S') {
                int c = d.indexOf(':');
                stroke[i - 1] = Float.parseFloat(d.substring(0, c));
                d = d.substring(c + 1);
            }
            path[i - 1] = parse(d);
            path[i - 1].setFillType(Path.FillType.EVEN_ODD); // a shape inside another is a hole (phone button)
        }
        ink.setColor(0xFFFFFFFF);
        ink.setStrokeCap(Paint.Cap.ROUND);
        ink.setStrokeJoin(Paint.Join.ROUND);
    }

    /**
     * Like VectorDrawable: the paths are rasterised once at the size they are drawn on screen (bounds times the
     * canvas scale, so an ImageView that scales the icon stays crisp), then blitted 1:1.
     */
    @Override public void draw(Canvas c) {
        android.graphics.Rect b = getBounds();
        if (b.width() <= 0 || b.height() <= 0) return;
        float[] v = new float[9];
        c.getMatrix().getValues(v);
        float sx = Math.abs(v[0]), sy = Math.abs(v[4]);
        int w = Math.max(1, (int) (b.width() * (sx > 0 ? sx : 1))), h = Math.max(1, (int) (b.height() * (sy > 0 ? sy : 1)));
        if (bmp == null || bmp.getWidth() != w || bmp.getHeight() != h) {
            bmp = android.graphics.Bitmap.createBitmap(w, h, android.graphics.Bitmap.Config.ARGB_8888);
            Canvas bc = new Canvas(bmp);
            // Transform the path points, scale the stroke width, draw unscaled (as VectorDrawable does).
            float k = w / vw;
            android.graphics.Matrix m = new android.graphics.Matrix();
            m.setScale(k, h / vw);
            m.preTranslate(dx, dy);
            Path t = new Path();
            for (int i = 0; i < path.length; i++) {
                ink.setStyle(stroke[i] > 0 ? Paint.Style.STROKE : Paint.Style.FILL);
                ink.setStrokeWidth(stroke[i] * k);
                path[i].transform(m, t);
                bc.drawPath(t, ink);
            }
        }
        if (mirror && UI.rtl()) { c.save(); c.translate(b.left + b.right, 0); c.scale(-1, 1); c.drawBitmap(bmp, null, b, p); c.restore(); }
        else c.drawBitmap(bmp, null, b, p);
    }

    /** Like the vector XML (24dp): views that centre the drawable without scaling (SetupScreen's check chip) rely on it. */
    @Override public int getIntrinsicWidth() { return UI.dp((int) vw); }
    @Override public int getIntrinsicHeight() { return UI.dp((int) vw); }

    @Override public void setAlpha(int a) { p.setAlpha(a); invalidateSelf(); }
    @Override public void setColorFilter(ColorFilter f) { p.setColorFilter(f); invalidateSelf(); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }

    private static String ds;
    private static int di;

    private static boolean more() {
        while (di < ds.length() && ds.charAt(di) == ' ') di++;
        if (di >= ds.length()) return false;
        char c = ds.charAt(di);
        return c == '-' || c == '.' || (c >= '0' && c <= '9');
    }

    private static float num() {
        more();
        int st = di;
        boolean dot = false;
        if (ds.charAt(di) == '-') di++;
        while (di < ds.length()) {
            char c = ds.charAt(di);
            if (c >= '0' && c <= '9') di++;
            else if (c == '.' && !dot) { dot = true; di++; }
            else break;
        }
        return Float.parseFloat(ds.substring(st, di));
    }

    /** SVG path data (M L H V C S A Z, absolute and relative) to a Path; arcs follow the platform's VectorDrawable maths. */
    private static Path parse(String d) {
        ds = d;
        di = 0;
        Path p = new Path();
        float x = 0, y = 0, sx = 0, sy = 0, lx = 0, ly = 0;
        boolean smooth = false;
        char cmd = 0;
        while (true) {
            while (di < d.length() && d.charAt(di) == ' ') di++;
            if (di >= d.length()) break;
            char c = d.charAt(di);
            if (c > '9' && c != '.') { di++; cmd = c; } else if (cmd == 'z' || cmd == 'Z') break;
            boolean r = cmd >= 'a';
            float ox = r ? x : 0, oy = r ? y : 0;
            boolean wasSmooth = smooth;
            smooth = false;
            switch (cmd | 32) {
                case 'm': x = num() + ox; y = num() + oy; p.moveTo(x, y); sx = x; sy = y; cmd = r ? 'l' : 'L'; break;
                case 'l': x = num() + ox; y = num() + oy; p.lineTo(x, y); break;
                case 'h': x = num() + ox; p.lineTo(x, y); break;
                case 'v': y = num() + oy; p.lineTo(x, y); break;
                case 'c': case 's': {
                    float x1, y1;
                    if ((cmd | 32) == 'c') { x1 = num() + ox; y1 = num() + oy; }
                    else { x1 = wasSmooth ? 2 * x - lx : x; y1 = wasSmooth ? 2 * y - ly : y; }
                    lx = num() + ox; ly = num() + oy;
                    float ex = num() + ox, ey = num() + oy;
                    p.cubicTo(x1, y1, lx, ly, ex, ey);
                    x = ex; y = ey; smooth = true;
                    break;
                }
                case 'a': {
                    float rx = num(), ry = num(), rot = num(), big = num(), sw = num();
                    float ex = num() + ox, ey = num() + oy;
                    arc(p, x, y, ex, ey, rx, ry, rot, big != 0, sw != 0);
                    x = ex; y = ey;
                    break;
                }
                default: p.close(); x = sx; y = sy;
            }
        }
        return p;
    }

    private static void arc(Path p, double x0, double y0, double x1, double y1, double a, double b, double theta, boolean big, boolean pos) {
        double t = Math.toRadians(theta), ct = Math.cos(t), st = Math.sin(t);
        double x0p = (x0 * ct + y0 * st) / a, y0p = (-x0 * st + y0 * ct) / b;
        double x1p = (x1 * ct + y1 * st) / a, y1p = (-x1 * st + y1 * ct) / b;
        double dx = x0p - x1p, dy = y0p - y1p, xm = (x0p + x1p) / 2, ym = (y0p + y1p) / 2;
        double dsq = dx * dx + dy * dy;
        if (dsq == 0) return;
        double disc = 1 / dsq - 0.25;
        if (disc < 0) {
            float adj = (float) (Math.sqrt(dsq) / 1.99999);
            arc(p, x0, y0, x1, y1, a * adj, b * adj, theta, big, pos);
            return;
        }
        double s = Math.sqrt(disc), sdx = s * dx, sdy = s * dy, cx, cy;
        if (big == pos) { cx = xm - sdy; cy = ym + sdx; } else { cx = xm + sdy; cy = ym - sdx; }
        double e0 = Math.atan2(y0p - cy, x0p - cx), e1 = Math.atan2(y1p - cy, x1p - cx);
        double sweep = e1 - e0;
        if (pos != (sweep >= 0)) sweep += sweep > 0 ? -2 * Math.PI : 2 * Math.PI;
        cx *= a; cy *= b;
        double tcx = cx;
        cx = cx * ct - cy * st;
        cy = tcx * st + cy * ct;
        int n = (int) Math.ceil(Math.abs(sweep * 4 / Math.PI));
        double step = sweep / n, ex1 = x0, ey1 = y0;
        double ep1x = -a * ct * Math.sin(e0) - b * st * Math.cos(e0), ep1y = -a * st * Math.sin(e0) + b * ct * Math.cos(e0);
        for (int i = 0; i < n; i++) {
            double e2 = e0 + step, c2 = Math.cos(e2), s2 = Math.sin(e2);
            double ex2 = cx + a * ct * c2 - b * st * s2, ey2 = cy + a * st * c2 + b * ct * s2;
            double ep2x = -a * ct * s2 - b * st * c2, ep2y = -a * st * s2 + b * ct * c2;
            double td = Math.tan((e2 - e0) / 2), al = Math.sin(e2 - e0) * (Math.sqrt(4 + 3 * td * td) - 1) / 3;
            p.cubicTo((float) (ex1 + al * ep1x), (float) (ey1 + al * ep1y), (float) (ex2 - al * ep2x), (float) (ey2 - al * ep2y), (float) ex2, (float) ey2);
            e0 = e2; ex1 = ex2; ey1 = ey2; ep1x = ep2x; ep1y = ep2y;
        }
    }
}
