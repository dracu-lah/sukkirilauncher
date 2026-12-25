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
import android.content.pm.PackageInfo;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Grouped settings: two direct rows, then expandable groups, and a three-part bottom bar. */
final class SettingsScreen extends Screen {
    SettingsScreen(MainActivity a) {
        super(a, S.menu_settings);
        direct(S.set_theme, new Act(7, a));
        direct(S.set_iconpack, new Act(8, a));

        group(S.grp_font);
        fontSlider();
        tog(S.set_status, S.set_status_d, Prefs.STATUS_BAR, new Act(28, a));

        group(S.grp_home);
        Runnable ph = new Act(15, a);
        tog(S.h_time, S.h_time_d, Prefs.H_TIME, ph);
        tog(S.h_date, S.h_date_d, Prefs.H_DATE, ph);
        tog(S.h_day, S.h_day_d, Prefs.H_DAY, ph);
        tog(S.h_year, S.h_year_d, Prefs.H_YEAR, ph);
        tog(S.h_batt, S.h_batt_d, Prefs.H_BATT, ph);
        tog(S.h_call, S.h_call_d, Prefs.H_CALL, ph);

        group(S.grp_drawer);
        tog(S.set_auto, S.set_auto_d, Prefs.AUTO, null);
        tog(S.set_sbot, S.set_sbot_d, Prefs.S_BOT, new Act(13, a));
        tog(S.set_kb, S.set_kb_d, Prefs.KB_OPEN, null);
        tog(S.set_left, S.set_left_d, Prefs.LEFT, new Act(13, a));
        tog(S.set_bact, S.set_bact_d, Prefs.B_ACT, null);
        tog(S.set_usage, S.set_usage_d, Prefs.USAGE, new Act(13, a));
        tog(S.set_recent, S.set_recent_d, Prefs.RECENT, new Act(14, a));
        tog(S.set_haptic, S.set_haptic_d, Prefs.HAPTIC, null);

        group(S.grp_gest);
        tog(S.set_shade, S.set_shade_d, Prefs.SHADE, null);
        tog(S.set_lock, S.set_lock_d, Prefs.LOCK, null);
        tog(S.set_pinch, S.set_pinch_d, Prefs.PINCH, null);
        tog(S.set_long, S.set_long_d, Prefs.LONG, null);

        group(S.act_more);
        sub(S.m_device, new Act(11, a));
        sub(S.set_home, new Act(9, a));
        sub(S.set_hidden, new Act(5, a));
        sub(S.set_renamed, new Act(10, a));
        tog(S.set_icons, S.set_icons_d, Prefs.ICONS, new Act(29, a));
        tog(S.set_themed, S.set_themed_d, Prefs.THEMED, new Act(33, a));
        sub(S.set_default, new Act(12, a));

        group(S.grp_support);
        for (View v : Links.rows(a, null, UI.CARD_PAD)) child(v);

        group(S.grp_about);
        brand();
        sub(S.ab_privacy, () -> info(S.ab_privacy, S.g(S.ab_privacy_text)));
        sub(S.ab_version, () -> info(S.ab_version, S.g(S.about_text) + version()));

        bottom();
    }

    /** App icon and version at the top of About. */
    void brand() {
        LinearLayout r = UI.item(a, a.getString(R.string.app_name) + version(), null, UI.TS_ROW, UI.CARD_PAD);
        ImageView i = new ImageView(a);
        i.setImageResource(R.mipmap.ic_launcher);
        UI.put(r, i, UI.TRAIL, UI.TRAIL);
        child(r);
    }

    /** About bottom sheet: version text, then the support links. */
    void aboutSheet() {
        BottomSheet s = new BottomSheet(a).title(S.grp_about).msg(S.g(S.about_text) + version());
        for (View v : Links.rows(a, s::dismiss, UI.EDGE)) s.view(v);
        s.show();
    }

    String version() {
        try {
            PackageInfo pi = a.getPackageManager().getPackageInfo(a.getPackageName(), 0);
            return " (" + pi.versionName + ")";
        } catch (Exception e) { return ""; }
    }

    void info(int title, String msg) {
        BottomSheet.info(a, S.g(title), msg);
    }

    /** Row that opens another screen, in its own card. */
    void direct(int title, Runnable go) {
        card = newCard();
        LinearLayout r = typeRow(title, UI.TS_OPTION);
        UI.chev(r, false);
        UI.clk(r, go);
    }

    void group(int title) {
        card = newCard();
        LinearLayout r = typeRow(title, UI.TS_OPTION);
        ImageView arrow = UI.chev(r, true);
        LinearLayout k = UI.col(a);
        k.setVisibility(View.GONE);
        kids = k;
        card.addView(k, UI.lp(-1, -2));
        UI.clk(r, v -> {
            boolean open = k.getVisibility() != View.VISIBLE;
            k.setVisibility(open ? View.VISIBLE : View.GONE);
            arrow.setRotation(open ? 180 : 0);
        });
    }

    LinearLayout typeRow(int title, float sp) {
        LinearLayout r = UI.item(a, S.g(title), null, sp, UI.CARD_PAD);
        UI.press(r);
        card.addView(r);
        return r;
    }

    /** Text size slider, 75 to 150 percent in steps of 5; applies on release. */
    void fontSlider() {
        int cur = Prefs.fontPct();
        LinearLayout r = UI.col(a);
        r.setPaddingRelative(UI.dp(UI.CARD_PAD), UI.dp(UI.ROW_PY), UI.dp(UI.CARD_PAD), UI.dp(UI.SP_1));
        LinearLayout h = UI.row(a);
        h.addView(UI.tv(a, S.g(S.set_font), UI.TS_ROW, Pal.fg), UI.lpw());
        TextView val = UI.tv(a, cur + "%", UI.TS_ROW, Pal.dim);
        h.addView(val);
        r.addView(h);
        SeekBar sb = new SeekBar(a);
        sb.setMax(15);
        sb.setProgress((cur - 75) / 5);
        tint(sb);
        sb.setContentDescription(S.g(S.set_font));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) { val.setText((75 + p * 5) + "%"); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) {
                int v = 75 + s.getProgress() * 5;
                if (v == Prefs.fontPct()) return;
                Prefs.put(Prefs.FONT_PCT, v);
                MainActivity.reopen = "settings";
                a.recreate();
            }
        });
        r.addView(sb, UI.lp(-1, -2));
        child(r);
    }

    void bottom() {
        bottomBar(new int[] {S.back, S.menu_setup, S.bar_share, S.grp_about}, new Runnable[] {
            new Act(19, a),
            new Act(4, a),
            () -> {
                Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, a.getString(R.string.app_name));
                a.startActivity(Intent.createChooser(i, null));
            },
            this::aboutSheet});
    }
}
