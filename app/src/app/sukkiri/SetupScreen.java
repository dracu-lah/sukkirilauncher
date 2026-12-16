// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.os.Build;
import android.provider.Settings;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Optional permission and service rows. State is re-read on every resume. */
final class SetupScreen extends Screen {
    LinearLayout card;
    SetupScreen(MainActivity a) {
        super(a, R.string.setup_title);
        View back = ((LinearLayout) getChildAt(0)).getChildAt(0);
                addBottomBack0();
        refresh();
    }

    void addBottomBack0() { bottomBar(new int[] {R.string.back}, new Runnable[] {a::back}); }

    @Override void refresh() {
        body.removeAllViews();
        note(a.getString(R.string.setup_intro));
        card = UI.col(a);
        card.setBackground(UI.round(Pal.surf, UI.R_CARD));
        card.setPadding(0, UI.dp(8), 0, UI.dp(8));
        LinearLayout.LayoutParams cp = UI.lp(-1, -2);
        cp.setMargins(UI.dp(UI.CARD_M), UI.dp(8), UI.dp(UI.CARD_M), 0);
        body.addView(card, cp);
        row(R.string.setup_home, R.string.setup_home_why, Sys.homeHeld(a), () -> Sys.askHome(a), 0);
        row(R.string.setup_usage, R.string.setup_usage_why, Sys.usageOk(a),
                () -> Sys.open(a, Settings.ACTION_USAGE_ACCESS_SETTINGS), 0);
        row(R.string.setup_admin, R.string.setup_admin_why, Sys.adminOk(a), () -> Sys.needAdmin(a, false), 0);
        if (android.os.Build.VERSION.SDK_INT >= 28 && !a.getResources().getBoolean(R.bool.play_build))
            row(R.string.setup_a11y, R.string.setup_a11y_why, Sys.a11yOn(a), () -> Sys.needA11y(a), 0);
    }

    void row(int title, int why, boolean on, Runnable go, int extra) { row(title, why, on, go, extra, R.string.open); }

    /** Whole row is the 48dp+ target: title and reason on the left, a fixed 72 x 40 visual on the right. */
    void row(int title, int why, boolean on, Runnable go, int extra, int label) {
        LinearLayout r = UI.item(a, a.getString(title), a.getString(why), UI.TS_OPTION, UI.CARD_PAD);
        FrameLayout slot = UI.slot(r);
        LinearLayout.LayoutParams sp = UI.lp(btnW(), -2);
        sp.setMarginStart(UI.dp(UI.SP_2));
        slot.setLayoutParams(sp);
        slot.addView(btn(on, label), new FrameLayout.LayoutParams(-1, UI.dp(40), android.view.Gravity.CENTER));
        r.setContentDescription(a.getString(title));
        if (!on) {
            UI.press(r);
            UI.clk(r, v -> go.run());
        }
        state(r, on);
        card.addView(r);
    }

    /** Same width in both states: 72dp, or wider when the large font needs it. */
    int btnW() {
        TextView t = UI.tv(a, "", UI.TS_ROW, 0);
        float w = Math.max(t.getPaint().measureText(a.getString(R.string.open)), t.getPaint().measureText(a.getString(R.string.app_info_btn)));
        return Math.max(UI.dp(72), Math.round(w) + UI.dp(20));
    }

    /** Visual only (the row is the target): outlined check when granted, filled "Open" when not. */
    View btn(boolean on, int label) {
        if (on) {
            android.widget.ImageView c = UI.icon(a, R.drawable.ic_check, Pal.fg, UI.ICON);
            c.setScaleType(android.widget.ImageView.ScaleType.CENTER);
            c.setBackground(UI.btnBg(false));
            return c;
        }
        TextView t = UI.tv(a, a.getString(label), UI.TS_ROW, Pal.bg);
        t.setGravity(android.view.Gravity.CENTER);
        t.setSingleLine();
        t.setBackground(UI.btnBg(true));
        return t;
    }
}
