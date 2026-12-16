// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.content.Intent;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

final class ThemeScreen extends Screen {

    static final int[] NAMES = {R.string.theme_0, R.string.theme_1, R.string.theme_2, R.string.theme_3, R.string.theme_4, R.string.theme_5};

    ThemeScreen(MainActivity a) {
        super(a, R.string.theme_title);
        int cur = Prefs.i(Prefs.THEME, Prefs.i(Prefs.MODE, 0) == 1 ? 1 : 0);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = UI.row(a);
            row.setPadding(UI.dp(8), UI.dp(8), UI.dp(8), UI.dp(8));
            for (int k = 0; k < 2; k++) {
                final int m = r * 2 + k;
                LinearLayout.LayoutParams p = UI.lp(0, -2);
                p.weight = 1;
                p.setMargins(UI.dp(8), 0, UI.dp(8), 0);
                row.addView(card(m, a.getString(NAMES[m]), cur == m, () -> change(() -> Prefs.put(Prefs.THEME, m))), p);
            }
            body.addView(row);
        }
    }

    static final int[] DEMO = {R.string.demo_app1, R.string.demo_app2, R.string.demo_app3, R.string.demo_app4, R.string.cd_phone};

    /** Mini app list in the theme's palette; thick border when selected. */
    View card(int m, String label, boolean sel, Runnable go) {
        int bg = a.getResources().getIntArray(R.array.pal)[m * Pal.W], fg = a.getResources().getIntArray(R.array.pal)[m * Pal.W + 4];
        LinearLayout c = UI.col(a);
        c.setBackground(UI.box(bg, sel ? Pal.fg : Pal.track, sel ? 2 : 1, UI.R_CARD));
        c.setPaddingRelative(UI.dp(UI.SP_4), UI.dp(UI.SP_2), UI.dp(UI.SP_1), UI.dp(UI.SP_2));
        for (int i = 0; i < DEMO.length; i++) {
            TextView t = UI.tv(a, a.getString(DEMO[i]), UI.TS_OPTION, fg);
            t.setPadding(0, UI.dp(10), 0, UI.dp(10));
            c.addView(t);
        }
        c.setMinimumHeight(UI.dp(260));
        c.setContentDescription(label);
        c.setSelected(sel);
        c.setFocusable(true);
        android.graphics.drawable.StateListDrawable fs = new android.graphics.drawable.StateListDrawable();
        fs.addState(new int[] {android.R.attr.state_focused}, new android.graphics.drawable.ColorDrawable(UI.overlay()));
        c.setForeground(fs); // D-pad focus only, same overlay as UI.focusRing
        UI.clk(c, v -> go.run());
        return c;
    }

    void change(Runnable r) { r.run(); a.themeChanged(); }
}
