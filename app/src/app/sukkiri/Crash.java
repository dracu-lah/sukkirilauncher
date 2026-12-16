// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

/** Remembers crashes so a crash loop opens a safe screen instead of trapping the user. */
final class Crash {
    static boolean done;

    static void install() {
        if (done) return;
        done = true;
        final Thread.UncaughtExceptionHandler old = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            log(e);
            try {
                long now = System.currentTimeMillis();
                int n = now - Prefs.p.getLong("crash_t", 0) < 60000 ? Prefs.p.getInt("crash_n", 0) + 1 : 1;
                Prefs.p.edit().putLong("crash_t", now).putInt("crash_n", n).commit();
            } catch (Throwable ignored) { }
            if (old != null) old.uncaughtException(t, e);
        });
    }

    /** Logs the full stack and keeps a short copy for the safe screen. */
    static String log(Throwable e) {
        String s = android.util.Log.getStackTraceString(e);
        android.util.Log.e("Sukkiri", s);
        try { Prefs.p.edit().putString("crash_s", s.length() > 600 ? s.substring(0, 600) : s).commit(); } catch (Throwable ignored) { }
        return s;
    }

    /** Two crashes within a minute: show the safe screen. */
    static boolean loop() {
        return System.currentTimeMillis() - Prefs.p.getLong("crash_t", 0) < 60000 && Prefs.p.getInt("crash_n", 0) >= 2;
    }

    static void clear() { Prefs.p.edit().remove("crash_t").remove("crash_n").remove("crash_s").apply(); }
}
