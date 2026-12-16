// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Battery pill like the status bar: rounded rect filled to the level, % inside; a knocked-out bolt (charging) or ! (low) replaces the number. */
final class Batt extends View {
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF r = new RectF();
    final Path bolt = new Path();
    static final android.graphics.PorterDuffXfermode CLEAR = new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR);
    android.graphics.CornerPathEffect soft;
    float softD;
    int level = 100;
    boolean chg, low;

    Batt(Context c) { super(c); p.setTextAlign(Paint.Align.CENTER); }

    void set(int lv, boolean c) {
        lv = Math.max(0, Math.min(100, lv));
        if (lv == level && c == chg && getContentDescription() != null) return;
        level = lv;
        chg = c;
        low = !c && level <= 15;
        setContentDescription(level + "%");
        invalidate();
    }

    /** Pill scale; the % and state text beside it use the same factor. */
    static final float K = 1.25f;

    @Override protected void onMeasure(int w, int h) { float u = getResources().getDisplayMetrics().density * K;
        setMeasuredDimension(Math.round(29 * u), Math.round(16 * u)); }

    @Override protected void onDraw(Canvas c) {
        float d = getResources().getDisplayMetrics().density * K, w = d * 26, h = d * 14, y = (getHeight() - h) / 2f;
        float rad = UI.dp(UI.R_BAR); // same corner as the year and day bars (Bar.java)
        int on = Pal.fg;
        int sv = c.saveLayer(0, 0, getWidth(), getHeight(), null);
        r.set(d / 2, y + d / 2, w - d / 2, y + h - d / 2);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(d);
        p.setColor(on);
        c.drawRoundRect(r, rad, rad, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(d * 11);
        p.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        float ty = y + h / 2 + p.getTextSize() * 0.35f;
        p.setColor(Pal.fg);
        glyph(c, w / 2, y + h / 2, ty, d);
        c.save();
        r.set(0, y, w * level / 100f, y + h);
        c.clipRect(r);
        p.setColor(on);
        r.set(0, y, w, y + h);
        c.drawRoundRect(r, rad, rad, p);
        p.setXfermode(CLEAR);
        glyph(c, w / 2, y + h / 2, ty, d);
        p.setXfermode(null);
        c.restore();
        p.setColor(on);
        r.set(w + d, getHeight() / 2f - d * 2.5f, w + d * 3, getHeight() / 2f + d * 2.5f);
        c.drawRoundRect(r, d, d, p);
        c.restoreToCount(sv);
    }

    /** The pill's centre mark: bolt while charging, ! when low, else the level. */
    void glyph(Canvas c, float cx, float cy, float ty, float d) {
        if (chg) {
            float u = d * 1.12f, x = cx - 3 * u;
            bolt.reset();
            bolt.moveTo(x + 4 * u, cy - 6 * u);
            bolt.lineTo(x, cy + 1 * u);
            bolt.lineTo(x + 3 * u, cy + 1 * u);
            bolt.lineTo(x + 2 * u, cy + 6 * u);
            bolt.lineTo(x + 6 * u, cy - 1 * u);
            bolt.lineTo(x + 3 * u, cy - 1 * u);
            bolt.close();
            c.save();
            c.rotate(90, cx, cy);
            // A round-joined outline on the fill thickens the bolt and softens its points.
            p.setStyle(Paint.Style.FILL_AND_STROKE);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeWidth(d * 1.1f);
            if (soft == null || softD != d) { soft = new android.graphics.CornerPathEffect(d * 0.6f); softD = d; }
            p.setPathEffect(soft);
            c.drawPath(bolt, p);
            p.setPathEffect(null);
            p.setStrokeJoin(Paint.Join.MITER);
            p.setStyle(Paint.Style.FILL);
            c.restore();
        } else if (low) c.drawText("!", cx, ty, p);
    }
}
