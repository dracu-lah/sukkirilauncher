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

final class Pal {
    /** Theme table (6 rows of 7): bg, surface (sheets), field (sheet dividers), track, text, dim text, card. 0 derives the slot. */
    static final int W = 7;
    /** Theme value for the user's own two colours. */
    static final int CUSTOM = 6;
    static final int[] ALL = {
        0xFF000000, 0xFF212121, 0xFF363636, 0xFF474747, 0xFFE2E2E2, 0xFFA0A0A0, 0xFF141414,
        0xFFFAF7F0, 0xFFF1ECE0, 0xFFE7E1D3, 0xFFD8D1C0, 0xFF1C1B18, 0xFF66625A, 0xFFF1ECE0,
        0xFF14102B, 0xFF241E48, 0, 0, 0xFFE9E4F7, 0, 0,
        0xFF0E140A, 0xFF1C2814, 0, 0, 0xFFE8EDDA, 0, 0,
        0xFFEFE3CC, 0xFFDFD0B2, 0, 0, 0xFF2A2316, 0, 0,
        0xFF1D130E, 0xFF31221A, 0, 0, 0xFFF2E6DB, 0, 0
    };
    static boolean dark;
    static int bg, fg, surf, field, dim, track;


    static int mix(int a, int b, float t) {
        int r = 0xFF000000;
        for (int s = 0; s < 24; s += 8) r |= Math.round((a >> s & 255) * (1 - t) + (b >> s & 255) * t) << s;
        return r;
    }

    static void load(Context c) {
        int m = Prefs.i(Prefs.THEME, -1);
        if (m < 0) m = Prefs.i(Prefs.MODE, 0) == 1 ? 1 : 0;
        int[] all = ALL;
        if (m != CUSTOM && (m < 0 || (m + 1) * W > all.length)) m = 0;
        int[] t = m == CUSTOM
                ? new int[] {Prefs.i(Prefs.C_BG, ALL[0]), 0, 0, 0, Prefs.i(Prefs.C_FG, ALL[4]), 0}
                : java.util.Arrays.copyOfRange(all, m * W, m * W + W);
        bg = t[0];
        fg = t[4];
        dark = lum(bg) < 0.4f;
        // Themes with a 0 slot derive it from bg and text.
        surf = t[1] != 0 ? t[1] : mix(bg, fg, 0.08f);
        field = t[2] != 0 ? t[2] : mix(bg, fg, 0.14f);
        track = t[3] != 0 ? t[3] : mix(bg, fg, 0.22f);
        dim = t[5] != 0 ? t[5] : mix(fg, bg, 0.22f);
    }

    static float lum(int c) {
        float[] v = {(c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f};
        for (int i = 0; i < 3; i++) v[i] = v[i] <= 0.03928f ? v[i] / 12.92f : (float) Math.pow((v[i] + 0.055f) / 1.055f, 2.4);
        return 0.2126f * v[0] + 0.7152f * v[1] + 0.0722f * v[2];
    }

    static float ratio(int a, int b) {
        float x = lum(a), y = lum(b);
        return (Math.max(x, y) + 0.05f) / (Math.min(x, y) + 0.05f);
    }
}
