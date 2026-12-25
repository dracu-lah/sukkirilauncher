// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.LruCache;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.xmlpull.v1.XmlPullParser;

final class Apps {
    static volatile List<App> all;

    /** One thread that exists only while there is work, so nothing idles in the background. */
    static java.util.concurrent.ExecutorService worker() {
        return new java.util.concurrent.ThreadPoolExecutor(0, 1, 1, java.util.concurrent.TimeUnit.SECONDS,
                new java.util.concurrent.LinkedBlockingQueue<Runnable>());
    }
    static final java.util.concurrent.ExecutorService io = worker();
    static volatile boolean dirty = true;
    static volatile int gen;
    static final java.util.concurrent.ExecutorService usage = worker();
    /** Today's foreground time per package in ms, built off the UI thread and cached for a minute. */
    static volatile Map<String, Long> used = new HashMap<>();
    static volatile long usedAt;
    static volatile boolean usedBusy;
    /** Usage worker state, so each refresh reads only the events since the last one. */
    private static long dayFrom, seen;
    private static final HashMap<String, Long> closed = new HashMap<>(), open = new HashMap<>();

    /** Refreshes the usage cache on the usage thread when it is older than 60 s; done runs on the main thread. */
    static void loadUsage(MainActivity a, Runnable done) {
        if (usedBusy || System.currentTimeMillis() - usedAt < 60000 || !Sys.usageOk(a)) return;
        usedBusy = true;
        usage.execute(() -> {
            HashMap<String, Long> m = new HashMap<>();
            try {
                java.util.Calendar c = java.util.Calendar.getInstance();
                c.set(java.util.Calendar.HOUR_OF_DAY, 0); c.set(java.util.Calendar.MINUTE, 0);
                c.set(java.util.Calendar.SECOND, 0); c.set(java.util.Calendar.MILLISECOND, 0);
                long from = c.getTimeInMillis(), now = System.currentTimeMillis();
                if (from != dayFrom) { dayFrom = from; seen = from; closed.clear(); open.clear(); }
                android.app.usage.UsageStatsManager u = (android.app.usage.UsageStatsManager) a.getSystemService(Context.USAGE_STATS_SERVICE);
                android.app.usage.UsageEvents ev = u.queryEvents(seen, now);
                android.app.usage.UsageEvents.Event e = new android.app.usage.UsageEvents.Event();
                while (ev.hasNextEvent()) {
                    ev.getNextEvent(e);
                    String pk = e.getPackageName();
                    int t = e.getEventType();
                    seen = Math.max(seen, e.getTimeStamp() + 1);
                    if (t == android.app.usage.UsageEvents.Event.ACTIVITY_RESUMED) open.put(pk, e.getTimeStamp());
                    else if (t == android.app.usage.UsageEvents.Event.ACTIVITY_PAUSED) {
                        Long st = open.remove(pk);
                        if (st != null) { Long o = closed.get(pk); closed.put(pk, (o == null ? 0 : o) + e.getTimeStamp() - st); }
                    }
                }
                m.putAll(closed);
                for (Map.Entry<String, Long> en : open.entrySet()) {
                    Long o = m.get(en.getKey());
                    m.put(en.getKey(), (o == null ? 0 : o) + now - en.getValue());
                }
            } catch (Exception ignored) { }
            HashMap<String, String> tx = new HashMap<>();
            for (Map.Entry<String, Long> en : m.entrySet()) tx.put(en.getKey(), fmtUsage(a, en.getValue() / 1000));
            usedText = tx;
            used = m;
            usedAt = System.currentTimeMillis();
            usedBusy = false;
            post(a, done);
        });
    }

    /** "1 hr 05 min", "07 min", "42 sec"; empty when 1 s or less. */
    static String usageText(Context c, String pkg) {
        String t = Prefs.b(Prefs.USAGE, true) ? usedText.get(pkg) : null;
        return t == null ? "" : t;
    }

    static volatile Map<String, String> usedText = new HashMap<>();

    private static String fmtUsage(Context c, long s) {
        if (s <= 1) return "";
        if (s >= 3600) return S.g(S.usage_hm, s / 3600, s % 3600 / 60);
        if (s >= 60) return S.g(S.usage_m, s / 60);
        return S.g(S.usage_s, s);
    }

    static final String[] PACK_ACTIONS = {"org.adw.launcher.THEMES", "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME"};
    static final LruCache<String, Drawable> cache = new LruCache<String, Drawable>(3 << 20) {
        @Override protected int sizeOf(String k, Drawable d) { return ((android.graphics.drawable.BitmapDrawable) d).getBitmap().getByteCount(); }
    };
    static HashMap<String, String> pack;
    static Resources packRes;
    static String packName;

    /** Runs done on the main thread unless the activity is gone. */
    static void post(MainActivity a, Runnable done) {
        a.runOnUiThread(() -> { if (!a.isDestroyed()) done.run(); });
    }

    /** Builds the list (and the first icons) on a worker, then runs done on the main thread. */
    static void load(MainActivity a, Runnable done) {
        io.execute(() -> {
            try {
                List<App> l = all(a);
                if (Prefs.b(Prefs.ICONS, false)) for (int i = 0; i < Math.min(40, l.size()); i++) icon(a, l.get(i));
            } catch (Throwable ignored) { }
            post(a, done);
        });
    }

    /** On the main thread a stale list is returned at once and rebuilt on the worker. */
    static List<App> all(Context c) {
        List<App> l = all;
        if (l != null && !dirty) return l;
        if (l != null && android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) {
            Context ac = c.getApplicationContext();
            io.execute(() -> build(ac));
            return l;
        }
        return build(c);
    }

    static synchronized List<App> build(Context c) {
        if (all == null || dirty) {
            dirty = false;
            try {
            PackageManager pm = c.getPackageManager();
            Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            ArrayList<App> l = new ArrayList<>();
            Labels lb = new Labels(c);
            for (ResolveInfo ri : pm.queryIntentActivities(i, 0)) {
                if (ri.activityInfo.packageName.equals(c.getPackageName())) continue;
                ComponentName cn = new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name);
                String o = lb.get(cn.getPackageName() + "/" + cn.getClassName(), ri.activityInfo.applicationInfo.sourceDir);
                if (o == null) o = lb.put(ri.loadLabel(pm).toString());
                l.add(new App(ri, o));
            }
            work(c, l, lb);
            lb.save();
            for (App a : l) {
                String r = Prefs.s("r:" + a.key);
                a.label = r != null ? r : a.orig;
                a.low = App.fold(a.label);
            }
            Collections.sort(l, new Comparator<App>() {
                public int compare(App x, App y) { return x.low.compareTo(y.low); }
            });
            all = l;
            } catch (RuntimeException e) { dirty = true; throw e; }
        }
        return all;
    }

    /** Work-profile apps via LauncherApps. Private space profiles are skipped, so they never leak into the list or search. */
    static void work(Context c, List<App> l, Labels lb) {
        try {
            LauncherApps la = (LauncherApps) c.getSystemService(Context.LAUNCHER_APPS_SERVICE);
            UserManager um = (UserManager) c.getSystemService(Context.USER_SERVICE);
            UserHandle me = Process.myUserHandle();
            for (UserHandle u : um.getUserProfiles()) {
                if (u.equals(me)) continue;
                try {
                    if (Build.VERSION.SDK_INT >= 35) {
                        android.content.pm.LauncherUserInfo ui = la.getLauncherUserInfo(u);
                        if (ui != null && !UserManager.USER_TYPE_PROFILE_MANAGED.equals(ui.getUserType())) continue;
                    }
                    long ser = um.getSerialNumberForUser(u);
                    for (LauncherActivityInfo i : la.getActivityList(null, u)) {
                        String k = i.getComponentName().getPackageName() + "/" + i.getComponentName().getClassName() + "@" + ser;
                        String o = lb.get(k, i.getApplicationInfo().sourceDir);
                        if (o == null) o = lb.put(i.getLabel() + S.g(S.work_suffix));
                        l.add(new App(i, u, ser, o));
                    }
                } catch (Exception ignored) { }
            }
        } catch (Exception ignored) { }
    }

    /**
     * Label cache on disk, keyed by component and the APK's modified time. Reading every app's label
     * maps every app's resources into this process (about 17 MB), so only new or updated apps are read.
     */
    static final class Labels {
        final java.io.File f;
        final String loc = java.util.Locale.getDefault().toString();
        final HashMap<String, String[]> old = new HashMap<>();
        final StringBuilder out = new StringBuilder();
        String k, m;
        boolean miss;
        int n;

        Labels(Context c) {
            f = new java.io.File(c.getFilesDir(), "lbl");
            out.append(loc).append('\n');
            try (java.io.BufferedReader r = new java.io.BufferedReader(new java.io.FileReader(f))) {
                if (loc.equals(r.readLine())) {
                    for (String s = r.readLine(); s != null; s = r.readLine()) {
                        String[] p = s.split("\t", 3);
                        if (p.length == 3) old.put(p[0], p);
                    }
                }
            } catch (Exception ignored) { }
        }

        /** Cached label, or null (call put with the real one next). */
        String get(String key, String apk) {
            k = key;
            m = Long.toString(new java.io.File(apk).lastModified());
            String[] p = old.get(key);
            if (p != null && p[1].equals(m)) { n++; out.append(key).append('\t').append(m).append('\t').append(p[2]).append('\n'); return p[2]; }
            return null;
        }

        String put(String label) {
            miss = true;
            n++;
            out.append(k).append('\t').append(m).append('\t').append(label.replace('\n', ' ').replace('\t', ' ')).append('\n');
            return label.replace('\n', ' ').replace('\t', ' ');
        }

        void save() {
            if (!miss && n == old.size()) return;
            resetIcons(); // an app was installed, updated or removed
            try (java.io.FileWriter w = new java.io.FileWriter(f)) { w.write(out.toString()); } catch (Exception ignored) { }
        }
    }

    static List<App> visible(Context c) {
        if (all == null) return new ArrayList<>();
        Set<String> h = Prefs.set(Prefs.HIDDEN);
        ArrayList<App> l = new ArrayList<>();
        for (App a : all(c)) if (!h.contains(a.key)) l.add(a);
        return l;
    }

    static synchronized void resetIcons() {
        gen++;
        cache.evictAll();
        pack = null;
        packRes = null;
        packName = null;
    }

    static Drawable icon(Context c, App a) {
        Drawable d = cache.get(a.key);
        if (d != null) return d;
        int g = gen;
        String pk = Prefs.s(Prefs.PACK);
        if (pk != null) d = packIcon(c, a, pk);
        if (d == null) d = Prefs.b(Prefs.THEMED, false) ? themedIcon(c, a) : sysIcon(c, a);
        d = flat(c, d);
        synchronized (Apps.class) { if (g == gen) cache.put(a.key, d); }
        return d;
    }

    /** Draws the icon once at row size so the cache holds a small bitmap, not the app's layered drawable and resources. */
    static Drawable flat(Context c, Drawable d) {
        int s = UI.dp(UI.ICON_APP);
        android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(s, s, android.graphics.Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, s, s);
        d.draw(new android.graphics.Canvas(b));
        return new android.graphics.drawable.BitmapDrawable(c.getResources(), b);
    }

    /** The app's own icon, fetched on demand so the list keeps no ResolveInfo. */
    static Drawable sysIcon(Context c, App a) {
        try {
            if (a.user == null) return c.getPackageManager().getActivityIcon(a.cn);
            LauncherActivityInfo i = ((LauncherApps) c.getSystemService(Context.LAUNCHER_APPS_SERVICE))
                    .resolveActivity(new Intent().setComponent(a.cn), a.user);
            if (i != null) return i.getBadgedIcon(0);
        } catch (Exception ignored) { }
        return c.getPackageManager().getDefaultActivityIcon();
    }

    /** Themed app icon. A work app is themed from its unbadged icon, then badged again. */
    static Drawable themedIcon(Context c, App a) {
        try {
            if (a.user == null) return themed(c, sysIcon(c, a));
            LauncherActivityInfo i = ((LauncherApps) c.getSystemService(Context.LAUNCHER_APPS_SERVICE))
                    .resolveActivity(new Intent().setComponent(a.cn), a.user);
            if (i != null) return c.getPackageManager().getUserBadgedIcon(themed(c, i.getIcon(0)), a.user);
        } catch (Exception ignored) { }
        return sysIcon(c, a);
    }

    /** Circle in the card colour: the monochrome layer in the text colour (API 33), else the icon in grey. */
    static Drawable themed(Context c, Drawable d) {
        int s = UI.dp(UI.ICON_APP);
        Bitmap b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Pal.surf);
        cv.drawCircle(s / 2f, s / 2f, s / 2f, p);
        p.setColor(0xFF000000);
        p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)); // keeps the icon inside the circle
        Drawable mono = Build.VERSION.SDK_INT >= 33 && d instanceof AdaptiveIconDrawable
                ? ((AdaptiveIconDrawable) d).getMonochrome() : null;
        if (mono == null) {
            ColorMatrix grey = new ColorMatrix();
            grey.setSaturation(0);
            p.setColorFilter(new ColorMatrixColorFilter(grey));
        }
        cv.saveLayer(0, 0, s, s, p);
        // Adaptive layers reach 25% past the visible icon on every side.
        int o = s / 4;
        if (mono != null) {
            mono.mutate().setTint(Pal.fg);
            draw(cv, mono, -o, s + o);
        } else if (Build.VERSION.SDK_INT >= 26 && d instanceof AdaptiveIconDrawable) {
            draw(cv, ((AdaptiveIconDrawable) d).getBackground(), -o, s + o);
            draw(cv, ((AdaptiveIconDrawable) d).getForeground(), -o, s + o);
        } else draw(cv, d, 0, s);
        cv.restore();
        return new BitmapDrawable(c.getResources(), b);
    }

    private static void draw(Canvas cv, Drawable d, int from, int to) {
        if (d == null) return;
        d.setBounds(from, from, to, to);
        d.draw(cv);
    }

    static synchronized Drawable packIcon(Context c, App a, String pk) {
        try {
            if (pack == null || !pk.equals(packName)) loadPack(c, pk);
            String n = a.user != null ? null : pack.get(a.comp());
            if (n != null && packRes != null) {
                int id = packRes.getIdentifier(n, "drawable", pk);
                if (id != 0) return packRes.getDrawable(id, null);
            }
        } catch (Exception ignored) { }
        return null;
    }

    static synchronized void loadPack(Context c, String pk) throws Exception {
        pack = new HashMap<>();
        packName = pk;
        packRes = c.getPackageManager().getResourcesForApplication(pk);
        XmlPullParser x;
        int id = packRes.getIdentifier("appfilter", "xml", pk);
        if (id != 0) {
            x = packRes.getXml(id);
        } else {
            InputStream in = packRes.getAssets().open("appfilter.xml");
            x = android.util.Xml.newPullParser();
            x.setInput(in, null);
        }
        for (int e = x.getEventType(); e != XmlPullParser.END_DOCUMENT; e = x.next()) {
            if (e == XmlPullParser.START_TAG && "item".equals(x.getName())) {
                String comp = x.getAttributeValue(null, "component");
                String dr = x.getAttributeValue(null, "drawable");
                if (comp == null || dr == null) continue;
                int s = comp.indexOf('{'), en = comp.indexOf('}');
                if (s >= 0 && en > s) pack.put(comp.substring(s + 1, en), dr);
            }
        }
        if (x instanceof XmlResourceParser) ((XmlResourceParser) x).close();
    }

    static List<ResolveInfo> packs(Context c) {
        PackageManager pm = c.getPackageManager();
        ArrayList<ResolveInfo> l = new ArrayList<>();
        HashMap<String, Boolean> seen = new HashMap<>();
        for (String a : PACK_ACTIONS)
            for (ResolveInfo ri : pm.queryIntentActivities(new Intent(a), 0))
                if (seen.put(ri.activityInfo.packageName, true) == null) l.add(ri);
        return l;
    }
}
