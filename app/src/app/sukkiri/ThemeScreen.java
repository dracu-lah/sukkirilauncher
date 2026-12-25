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
import android.content.Intent;
import android.graphics.Color;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

final class ThemeScreen extends Screen {

    static final int[] NAMES = {S.theme_0, S.theme_1, S.theme_2, S.theme_3, S.theme_4, S.theme_5};

    ThemeScreen(MainActivity a) {
        super(a, S.set_theme);
        int cur = Prefs.i(Prefs.THEME, Prefs.i(Prefs.MODE, 0) == 1 ? 1 : 0);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = UI.row(a);
            row.setPadding(UI.dp(8), UI.dp(8), UI.dp(8), UI.dp(8));
            for (int k = 0; k < 2; k++) {
                final int m = r * 2 + k;
                LinearLayout.LayoutParams p = UI.lp(0, -2);
                p.weight = 1;
                p.setMargins(UI.dp(8), 0, UI.dp(8), 0);
                row.addView(card(m, S.g(NAMES[m]), cur == m, () -> change(() -> Prefs.put(Prefs.THEME, m))), p);
            }
            body.addView(row);
        }
        kids = newCard();
        sub(S.color_bg, () -> pick(false));
        sub(S.color_fg, () -> pick(true));
        kids = newCard();
        tog(S.set_wall, S.set_wall_d, Prefs.WALL, new Act(34, a));
        sub(S.choose_wall, () -> {
            try {
                a.startActivity(Intent.createChooser(new Intent(Intent.ACTION_SET_WALLPAPER), S.g(S.choose_wall)));
            } catch (Exception ignored) { }
        });
    }

    /**
     * Colour sheet for the text or background colour: preview, hex field and HSV sliders, kept in step.
     * If the pair would be hard to read, the other colour becomes black or white.
     */
    void pick(boolean text) {
        final int other = text ? Pal.bg : Pal.fg;
        final int[] c = {text ? Pal.fg : Pal.bg, other}; // picked, other
        final boolean[] busy = {false};

        LinearLayout col = UI.col(a);
        col.setPadding(UI.dp(UI.EDGE), 0, UI.dp(UI.EDGE), UI.dp(8));
        TextView demo = UI.tv(a, S.g(S.color_demo), UI.TS_OPTION, 0);
        demo.setGravity(Gravity.CENTER);
        demo.setPadding(0, UI.dp(16), 0, UI.dp(16));
        col.addView(demo, UI.lp(-1, -2));
        EditText hex = new EditText(a);
        hex.setSingleLine();
        hex.setHint(S.g(S.color_hex));
        hex.setContentDescription(S.g(S.color_hex));
        hex.setTextColor(Pal.fg);
        hex.setHintTextColor(Pal.dim);
        hex.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD); // no autocorrect
        hex.setImeOptions(EditorInfo.IME_ACTION_DONE | EditorInfo.IME_FLAG_NO_EXTRACT_UI);
        col.addView(hex, UI.lp(-1, -2));
        SeekBar[] bars = new SeekBar[3];
        int[] names = {S.color_hue, S.color_sat, S.color_val};

        Runnable preview = () -> {
            c[1] = Pal.ratio(c[0], other) >= 3 ? other
                    : Pal.ratio(c[0], 0xFF000000) >= Pal.ratio(c[0], 0xFFFFFFFF) ? 0xFF000000 : 0xFFFFFFFF;
            demo.setTextColor(c[text ? 0 : 1]);
            demo.setBackground(UI.box(c[text ? 1 : 0], Pal.track, 1, UI.R_CARD));
        };
        Runnable slide = () -> {
            float[] v = new float[3];
            Color.colorToHSV(c[0], v);
            bars[0].setProgress(Math.round(v[0]));
            bars[1].setProgress(Math.round(v[1] * 100));
            bars[2].setProgress(Math.round(v[2] * 100));
        };
        SeekBar.OnSeekBarChangeListener drag = new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) {
                if (!user) return;
                // A hue has no effect on black or grey, so moving it brings some colour in.
                if (s == bars[0] && bars[1].getProgress() == 0) bars[1].setProgress(100);
                if (s == bars[0] && bars[2].getProgress() == 0) bars[2].setProgress(40);
                c[0] = Color.HSVToColor(new float[] {bars[0].getProgress(), bars[1].getProgress() / 100f, bars[2].getProgress() / 100f});
                busy[0] = true;
                hex.setText(hex(c[0]));
                busy[0] = false;
                preview.run();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        };
        for (int i = 0; i < 3; i++) {
            col.addView(UI.tv(a, S.g(names[i]), UI.TS_ROW, Pal.dim));
            SeekBar sb = bars[i] = new SeekBar(a);
            sb.setMax(i == 0 ? 360 : 100);
            tint(sb);
            if (i == 0) {
                android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable(
                        android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
                        new int[] {0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000});
                g.setCornerRadius(UI.dp(2));
                sb.setProgressTintList(android.content.res.ColorStateList.valueOf(0));
                sb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0));
                sb.setBackground(new android.graphics.drawable.InsetDrawable(g, 0, UI.dp(18), 0, UI.dp(18)));
                sb.setPadding(0, 0, 0, 0); // the background inset became padding, which pushed the thumb down
                if (UI.rtl()) g.setOrientation(android.graphics.drawable.GradientDrawable.Orientation.RIGHT_LEFT);
            }
            sb.setContentDescription(S.g(names[i]));
            sb.setOnSeekBarChangeListener(drag);
            col.addView(sb, UI.lp(-1, UI.dp(40)));
        }
        hex.setText(hex(c[0]));
        hex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int n, int after) { }
            @Override public void onTextChanged(CharSequence s, int st, int before, int n) { }
            @Override public void afterTextChanged(Editable e) {
                int v = busy[0] ? 0 : parse(e.toString());
                if (v == 0) return;
                c[0] = v;
                slide.run();
                preview.run();
            }
        });
        slide.run();
        preview.run();

        ScrollView scroll = new ScrollView(a); // shrinks when the keyboard takes the room
        fade(scroll);
        scroll.addView(col);
        LinearLayout.LayoutParams p = UI.lp(-1, -2);
        p.weight = 1;
        scroll.setLayoutParams(p);
        BottomSheet b = new BottomSheet(a).title(text ? S.color_fg : S.color_bg).view(scroll)
                .buttons(new CharSequence[] {S.g(S.cancel), S.g(S.ok)}, new Runnable[] {null, () -> change(() -> {
                    Prefs.put(Prefs.C_BG, c[text ? 1 : 0]);
                    Prefs.put(Prefs.C_FG, c[text ? 0 : 1]);
                    Prefs.put(Prefs.THEME, Pal.CUSTOM);
                })});
        hex.setOnEditorActionListener((v, id, ev) -> {
            ((InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(), 0);
            return true;
        });
        b.show();
    }

    static String hex(int c) { return String.format("#%06X", c & 0xFFFFFF); }

    /** RRGGBB or RGB, with or without #; 0 when it is not a colour (yet). */
    static int parse(String s) {
        s = s.trim();
        if (s.startsWith("#")) s = s.substring(1);
        if (!s.matches("[0-9a-fA-F]{3}|[0-9a-fA-F]{6}")) return 0;
        if (s.length() == 3) s = s.replaceAll("(.)", "$1$1");
        return 0xFF000000 | Integer.parseInt(s, 16);
    }

    static final int[] DEMO = {S.demo_app1, S.demo_app2, S.demo_app3, S.demo_app4, S.cd_phone};

    /** Mini app list in the theme's palette; thick border when selected. */
    View card(int m, String label, boolean sel, Runnable go) {
        int bg = Pal.ALL[m * Pal.W], fg = Pal.ALL[m * Pal.W + 4];
        LinearLayout c = UI.col(a);
        c.setBackground(UI.box(bg, sel ? Pal.fg : Pal.track, sel ? 2 : 1, UI.R_CARD));
        c.setPaddingRelative(UI.dp(UI.SP_4), UI.dp(UI.SP_2), UI.dp(UI.SP_1), UI.dp(UI.SP_2));
        for (int i = 0; i < DEMO.length; i++) {
            TextView t = UI.tv(a, S.g(DEMO[i]), UI.TS_OPTION, fg);
            t.setPadding(0, UI.dp(10), 0, UI.dp(10));
            c.addView(t);
        }
        c.setMinimumHeight(UI.dp(260));
        c.setContentDescription(label);
        c.setSelected(sel);
        c.setFocusable(true);
        android.graphics.drawable.StateListDrawable fs = new android.graphics.drawable.StateListDrawable();
        fs.addState(new int[] {android.R.attr.state_focused}, new android.graphics.drawable.ColorDrawable(UI.overlay()));
        if (android.os.Build.VERSION.SDK_INT >= 23) c.setForeground(fs); // D-pad focus only, same overlay as UI.focusRing
        UI.clk(c, go);
        return c;
    }

    void change(Runnable r) { r.run(); a.themeChanged(); }
}
