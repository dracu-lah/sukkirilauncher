// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Full-screen page with a back bar and a scrolling body. */
abstract class Screen extends LinearLayout {
    final MainActivity a;
    final LinearLayout body;
    final ScrollView sv;
    final LinearLayout bar;

    Screen(MainActivity a, int title) {
        super(a);
        this.a = a;
        setOrientation(VERTICAL);
        setBackgroundColor(Pal.bg);
        setClickable(true);
        bar = UI.titleBar(a, S.g(title), new Act(19, a), 0);
        addView(bar, UI.lp(-1, -2));
        sv = new ScrollView(a);
        fade(sv);
        body = UI.col(a);
        body.setPadding(0, 0, 0, UI.dp(UI.BODY_BOTTOM));
        sv.setClipToPadding(false);
        sv.addView(body);
        addView(sv, UI.lp(-1, 0));
        ((LinearLayout.LayoutParams) sv.getLayoutParams()).weight = 1;
        ((LinearLayout.LayoutParams) sv.getLayoutParams()).topMargin = UI.dp(UI.BODY_TOP);
        ins();
    }

    private float dx0, dy0;
    private boolean swiping, seek;

    private static boolean onSeek(View v, float x, float y) {
        if (v instanceof android.widget.SeekBar) return true;
        if (!(v instanceof android.view.ViewGroup)) return false;
        android.view.ViewGroup g = (android.view.ViewGroup) v;
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            float cx = x + g.getScrollX() - c.getLeft(), cy = y + g.getScrollY() - c.getTop();
            if (c.getVisibility() == VISIBLE && cx >= 0 && cy >= 0 && cx < c.getWidth() && cy < c.getHeight() && onSeek(c, cx, cy)) return true;
        }
        return false;
    }

    /** Right swipe anywhere on a page goes back; the page follows the finger. Watched before children, so rows and toggles cannot block it. */
    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                dx0 = e.getRawX(); dy0 = e.getRawY(); swiping = false;
                seek = onSeek(this, e.getX(), e.getY());
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = e.getRawX() - dx0, dy = Math.abs(e.getRawY() - dy0);
                if (!swiping && !seek && dx > ViewConfiguration.get(a).getScaledTouchSlop() * 2 && dx > dy * 2) {
                    swiping = true;
                    MotionEvent c = MotionEvent.obtain(e);
                    c.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(c);
                    c.recycle();
                }
                break;
        }
        return swiping ? onTouchEvent(e) : super.dispatchTouchEvent(e);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        float dx = Math.max(0, e.getRawX() - dx0);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_MOVE:
                if (swiping) setTranslationX(dx);
                return true;
            case MotionEvent.ACTION_UP:
                if (swiping && dx > getWidth() * 0.3f) { UI.tick(this); a.back(); }
                else animate().translationX(0).setDuration(UI.dur(120));
                swiping = false;
                return true;
            case MotionEvent.ACTION_CANCEL:
                animate().translationX(0).setDuration(UI.dur(120));
                swiping = false;
                return true;
        }
        return true;
    }

    /** Flat scrolling lists: no edge fade, no overscroll glow. */
    static void fade(View v) {
        v.setVerticalFadingEdgeEnabled(false);
        v.setOverScrollMode(View.OVER_SCROLL_NEVER);
    }

    private boolean hasBar;

    /** Opt-in: a Back button at the bottom, reachable with a thumb. */
    void addBottomBack() {
        if (hasBar || !Prefs.b(Prefs.B_ACT, false)) return;
        bottomBar(new int[] {S.back}, new Runnable[] {new Act(19, a)});
    }

    /** One bar of equal-width, equal-height cells (48dp min) with a 1dp top border and 1dp dividers. */
    void bottomBar(int[] labels, Runnable[] acts) {
        hasBar = true;
        LinearLayout b = UI.row(a);
        b.setGravity(Gravity.CENTER);
        b.setPadding(UI.dp(14), 0, UI.dp(14), 0);
        for (int i = 0; i < labels.length; i++) {
            TextView t = UI.tv(a, S.g(labels[i]), UI.TS_LABEL, Pal.fg);
            t.setGravity(Gravity.CENTER);
            t.setSingleLine();
            t.setMinHeight(UI.dp(48));
            t.setPadding(UI.dp(2), UI.dp(8), UI.dp(2), UI.dp(8));
            t.setBackground(UI.round(Pal.surf, UI.R_CELL));
            final Runnable r = acts[i];
            UI.tap(t, t, 0.85f, 0.97f);
            UI.clk(t, r);
            b.addView(t, UI.lp(0, -2));
            ((LinearLayout.LayoutParams) t.getLayoutParams()).weight = 1;
            ((LinearLayout.LayoutParams) t.getLayoutParams()).setMargins(UI.dp(2), UI.dp(4), UI.dp(2), UI.dp(4));
        }
        addView(b, UI.lp(-1, -2));
    }

    void ins() {
        setPadding(Ins.l, Ins.t, Ins.r, Ins.b);
        // The bar's top edge sits BAR_TOP dp from the screen top, whatever the status bar takes.
        bar.setPaddingRelative(bar.getPaddingStart(), Math.max(0, UI.dp(UI.BAR_TOP) - Ins.t), bar.getPaddingEnd(), 0);
    }
    void refresh() { }
    void closed() { }

    @android.annotation.SuppressLint("NewApi")
    void state(View row, boolean on) {
        if (android.os.Build.VERSION.SDK_INT >= 30) row.setStateDescription(S.g(on ? S.on : S.off));
        // Announce the row as a switch (role + checked) on every API level.
        row.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View v, android.view.accessibility.AccessibilityNodeInfo n) {
                super.onInitializeAccessibilityNodeInfo(v, n);
                n.setClassName("android.widget.Switch");
                n.setCheckable(true);
                n.setChecked(on);
            }
        });
    }

    /** Card holding the current group header and its children. */
    LinearLayout card, kids;

    /** Gray surface card with side margins; rows inside have no divider lines. */
    LinearLayout newCard() {
        LinearLayout c = UI.col(a);
        c.setBackground(UI.round(Pal.surf, UI.R_CARD));
        LinearLayout.LayoutParams p = UI.lp(-1, -2);
        p.setMargins(UI.dp(UI.CARD_M), UI.dp(4), UI.dp(UI.CARD_M), UI.dp(4));
        body.addView(c, p);
        return c;
    }

    /** Child row with only a title and a chevron. */
    void sub(int title, Runnable go) {
        LinearLayout r = UI.item(a, S.g(title), null, UI.TS_ROW, UI.CARD_PAD);
        UI.chev(r, false);
        UI.press(r);
        UI.clk(r, go);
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

    static void tint(android.widget.SeekBar sb) {
        sb.setMinimumHeight(UI.dp(UI.ICON_TOUCH));
        sb.setPadding(0, 0, 0, 0);
        sb.setThumbOffset(0); // thumb stays whole at both ends
        sb.setProgressTintList(android.content.res.ColorStateList.valueOf(Pal.fg));
        sb.setThumbTintList(android.content.res.ColorStateList.valueOf(Pal.fg));
        sb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Pal.track));
    }

    void note(String s) {
        TextView t = UI.tv(a, s, UI.TS_ROW, Pal.dim);
        t.setPadding(UI.dp(UI.EDGE), UI.dp(8), UI.dp(UI.EDGE), UI.dp(8));
        body.addView(t);
    }
}
