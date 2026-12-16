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
import android.content.res.ColorStateList;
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
    LinearLayout kids;

    SettingsScreen(MainActivity a) {
        super(a, S.menu_settings);
        direct(S.set_theme, () -> a.push(new ThemeScreen(a)));
        direct(S.set_iconpack, () -> a.push(new PackScreen(a)));

        group(S.grp_font);
        fontSlider();
        tog(S.set_status, S.set_status_d, Prefs.STATUS_BAR, () -> { MainActivity.reopen = "settings"; a.recreate(); });

        group(S.grp_home);
        Runnable ph = () -> a.home.applyPrefs();
        tog(S.h_time, S.h_time_d, Prefs.H_TIME, ph);
        tog(S.h_date, S.h_date_d, Prefs.H_DATE, ph);
        tog(S.h_day, S.h_day_d, Prefs.H_DAY, ph);
        tog(S.h_year, S.h_year_d, Prefs.H_YEAR, ph);
        tog(S.h_batt, S.h_batt_d, Prefs.H_BATT, ph);
        tog(S.h_call, S.h_call_d, Prefs.H_CALL, ph);

        group(S.grp_drawer);
        tog(S.set_auto, S.set_auto_d, Prefs.AUTO, null);
        tog(S.set_sbot, S.set_sbot_d, Prefs.S_BOT, () -> a.appsPlace());
        tog(S.set_kb, S.set_kb_d, Prefs.KB_OPEN, null);
        tog(S.set_left, S.set_left_d, Prefs.LEFT, () -> a.appsPlace());
        tog(S.set_bact, S.set_bact_d, Prefs.B_ACT, null);
        tog(S.set_usage, S.set_usage_d, Prefs.USAGE, () -> a.appsPlace());
        tog(S.set_recent, S.set_recent_d, Prefs.RECENT, () -> a.appsReload());
        tog(S.set_haptic, S.set_haptic_d, Prefs.HAPTIC, null);

        group(S.grp_gest);
        tog(S.set_shade, S.set_shade_d, Prefs.SHADE, null);
        tog(S.set_lock, S.set_lock_d, Prefs.LOCK, null);
        tog(S.set_pinch, S.set_pinch_d, Prefs.PINCH, null);
        tog(S.set_long, S.set_long_d, Prefs.LONG, null);

        group(S.act_more);
        sub(S.m_device, () -> Sys.open(a, Settings.ACTION_SETTINGS));
        sub(S.set_home, () -> a.push(new ManageScreen(a, ManageScreen.HOME)));
        sub(S.set_hidden, () -> Lock.auth(a, () -> a.push(new ManageScreen(a, ManageScreen.HIDDEN))));
        sub(S.set_renamed, () -> a.push(new ManageScreen(a, ManageScreen.RENAMED)));
        tog(S.set_icons, S.set_icons_d, Prefs.ICONS, () -> { a.appsReload(); a.home.rebuildList(); });
        tog(S.set_bio, S.set_bio_d, Prefs.BIO, null);
        if (!Sys.homeHeld(a)) sub(S.m_default, () -> Sys.askHome(a));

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

    /** Card holding the current group header and its children. */
    LinearLayout card;

    /** Gray surface card with side margins; rows inside have no divider lines. */
    LinearLayout newCard() {
        LinearLayout c = UI.col(a);
        c.setBackground(UI.round(Pal.surf, UI.R_CARD));
        LinearLayout.LayoutParams p = UI.lp(-1, -2);
        p.setMargins(UI.dp(UI.CARD_M), UI.dp(4), UI.dp(UI.CARD_M), UI.dp(4));
        body.addView(c, p);
        return c;
    }

    /** Row that opens another screen, in its own card. */
    void direct(int title, Runnable go) {
        card = newCard();
        LinearLayout r = typeRow(title, UI.TS_OPTION);
        UI.chev(r, false);
        UI.clk(r, v -> go.run());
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

    /** Child row with only a title and a chevron. */
    void sub(int title, Runnable go) {
        LinearLayout r = UI.item(a, S.g(title), null, UI.TS_ROW, UI.CARD_PAD);
        UI.chev(r, false);
        UI.press(r);
        UI.clk(r, v -> go.run());
        child(r);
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
        sb.setMinimumHeight(UI.dp(UI.ICON_TOUCH));
        sb.setPadding(0, 0, 0, 0);
        sb.setProgressTintList(ColorStateList.valueOf(Pal.fg));
        sb.setThumbTintList(ColorStateList.valueOf(Pal.fg));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(Pal.track));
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

    /** Child row with a name, a 12sp description and a switch. */
    void tog(int title, int desc, String key, Runnable after) {
        LinearLayout r = UI.item(a, S.g(title), S.g(desc), UI.TS_ROW, UI.CARD_PAD);
        Toggle sw = new Toggle(a, Prefs.b(key, !Prefs.off(key)));
        UI.put(r, sw, UI.SWITCH_W, UI.SWITCH_H);
        UI.press(r);
        state(r, sw.on);
        UI.clk(r, v -> {
            sw.on = !sw.on;
            state(r, sw.on);
            Prefs.put(key, sw.on);
            sw.invalidate();
            if (after != null) after.run();
        });
        child(r);
    }

    void child(View r) {
        kids.addView(r, UI.lp(-1, -2));
    }

    void bottom() {
        bottomBar(new int[] {S.back, S.menu_setup, S.bar_share, S.grp_about}, new Runnable[] {
            a::back,
            () -> a.push(new SetupScreen(a)),
            () -> {
                Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, a.getString(R.string.app_name));
                a.startActivity(Intent.createChooser(i, null));
            },
            this::aboutSheet});
    }
}
