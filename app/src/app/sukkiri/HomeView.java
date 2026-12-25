// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.SystemClock;
import android.provider.AlarmClock;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextClock;
import android.widget.TextView;
import java.util.Calendar;
import java.util.Locale;

final class HomeView extends FrameLayout {
    final MainActivity a;
    final TextView yearT, dayT, pct, num, chgLine, homeAsk;
    final Bar yearB, dayB;
    final Batt batt;
    final LinearLayout list;
    final View hint;
    Cue cue;
    View clockV, dateV, battV, callV, brv, topV;
    ScrollView sv;
    LayoutParams svLp, bp, mp;
    /** Call sits CALL_UP above the bottom edge while the charging line shows, CALL_DROP lower when unplugged (the line's height plus a 20dp gap); More never moves. */
    static final int CALL_UP = 64, CALL_DROP = 36, MORE_UP = 16;
    final java.util.ArrayList<android.graphics.Rect> ex = new java.util.ArrayList<>();
    boolean on;

    final BroadcastReceiver tick = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { progress(); }
    };
    final BroadcastReceiver bat = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { battery(i); }
    };

    HomeView(MainActivity a) {
        super(a);
        this.a = a;
        setLayoutDirection(LAYOUT_DIRECTION_LTR); // swipes are physical: the home page keeps one geometry in RTL
        setTextDirection(TEXT_DIRECTION_LTR);
        int side = UI.dp(32);
        setOnLongClickListener(v -> {
            if (!Prefs.b(Prefs.LONG, true)) return false;
            a.push(new SettingsScreen(a));
            return true;
        });

        LinearLayout top = UI.col(a);
        LinearLayout head = UI.row(a);
        head.setGravity(Gravity.BOTTOM); // clock/date column and pill/% column share the bottom baseline
        LinearLayout ct = UI.col(a);
        TextClock clock = new TextClock(a);
        clock.setTextSize(UI.TS_CLOCK * UI.fs * Math.min(1f, 1.3f / Math.max(1f, a.getResources().getConfiguration().fontScale)));
        clock.setTextColor(Pal.fg);
        clock.setMinHeight(UI.dp(28));
        clock.setAllCaps(true);
        clock.setGravity(Gravity.CENTER_VERTICAL);
        clock.setFocusable(true);
        UI.clk(clock, (Runnable) new Act(20, a));
        TextClock date = new TextClock(a);
        clock.setAccessibilityDelegate(new AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View v, android.view.accessibility.AccessibilityNodeInfo n) {
                super.onInitializeAccessibilityNodeInfo(v, n);
                n.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(
                        android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK, S.g(S.cd_clock)));
            }
        });
        String pat = DateFormat.getBestDateTimePattern(Locale.getDefault(), "EEEEdMMMM");
        date.setFormat12Hour(pat);
        date.setFormat24Hour(pat);
        date.setTextSize(UI.TS_DATE * UI.fs);
        date.setTextColor(Pal.dim);
        clockV = clock;
        dateV = date;
        ct.addView(clock);
        ct.addView(date);
        head.addView(ct, UI.lpw());
        LinearLayout bc = UI.col(a);
        bc.setGravity(Gravity.END);
        batt = new Batt(a);
        pct = UI.tv(a, "", UI.TS_DATE, Pal.dim);
        num = UI.tv(a, "", UI.TS_DATE, Pal.dim);
        // Icon and number share their own column so the number centres under the icon.
        LinearLayout bn = UI.col(a);
        bn.setGravity(Gravity.CENTER_HORIZONTAL);
        bn.addView(batt);
        bn.addView(num);
        bc.addView(bn);
        num.setGravity(Gravity.CENTER_HORIZONTAL);
        pct.setGravity(Gravity.END);
        pct.setVisibility(GONE);
        bc.addView(pct);
        chgLine = UI.tv(a, "", UI.TS_CAPTION, Pal.dim);
        chgLine.setSingleLine();
        chgLine.setEllipsize(android.text.TextUtils.TruncateAt.START);
        chgLine.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        chgLine.setVisibility(GONE);
        homeAsk = UI.tv(a, S.g(S.m_default), UI.TS_CAPTION, Pal.dim);
        homeAsk.setSingleLine();
        homeAsk.setGravity(Gravity.CENTER_VERTICAL);
        homeAsk.setContentDescription(S.g(S.m_default));
        homeAsk.setVisibility(GONE);
        UI.focusRing(homeAsk);
        UI.clk(homeAsk, (Runnable) new Act(12, a));
        chgLine.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        battV = bc;
        head.addView(bc);
        top.addView(head);

        yearT = UI.tv(a, "", UI.TS_CAPTION, Pal.fg);
        yearB = new Bar(a);
        dayT = UI.tv(a, "", UI.TS_CAPTION, Pal.fg);
        dayB = new Bar(a);
        yearT.setPadding(0, UI.dp(16), 0, UI.dp(6));
        dayT.setPadding(0, UI.dp(16), 0, UI.dp(6));
        top.addView(yearT);
        top.addView(yearB, UI.lp(a.getResources().getDimensionPixelSize(R.dimen.bar_w), a.getResources().getDimensionPixelSize(R.dimen.bar_h)));
        top.addView(dayT);
        top.addView(dayB, UI.lp(a.getResources().getDimensionPixelSize(R.dimen.bar_w), a.getResources().getDimensionPixelSize(R.dimen.bar_h)));
        addView(top, new LayoutParams(-1, -2, Gravity.TOP));

        list = UI.col(a);
        LayoutParams lp = new LayoutParams(-2, -2, Gravity.CENTER_VERTICAL | Gravity.START);
        svLp = lp;
        sv = new ScrollView(a);
        sv.setVerticalScrollBarEnabled(false);
        sv.addView(list);
        addView(sv, lp);

        LinearLayout h = UI.col(a);
        h.setGravity(Gravity.END);
        cue = new Cue(a, Ic.SWIPE);
        cue.setContentDescription(S.g(S.hint_title));
        h.addView(cue);
        TextView ht = UI.tv(a, S.g(S.hint_title), UI.TS_HINT, Pal.fg);
        ht.setPadding(0, UI.dp(24), 0, UI.dp(4));
        ht.setTypeface(null, android.graphics.Typeface.BOLD);
        h.addView(ht);
        TextView hs = UI.tv(a, S.g(S.hint_sub), UI.TS_CAPTION, Pal.dim);
        hs.setGravity(Gravity.END);
        ht.setGravity(Gravity.END);
        h.addView(hs);
        hint = h;
        LayoutParams hp = new LayoutParams(UI.dp(190), -2, Gravity.END | Gravity.BOTTOM);
        hp.bottomMargin = UI.dp(342);
        addView(h, hp);
        if (Prefs.b(Prefs.HINT, false)) h.setVisibility(GONE);

        FrameLayout fab = new FrameLayout(a);
        // A solid disc with the handset cut out of it, so whatever is behind shows through the glyph.
        fab.addView(UI.icon(a, Ic.PHONE, Pal.fg, UI.CALL_BTN), new FrameLayout.LayoutParams(UI.dp(UI.CALL_BTN), UI.dp(UI.CALL_BTN), Gravity.CENTER));
        UI.focusRing(fab);
        UI.tap(fab, fab, 0.5f, 1f);
        fab.setContentDescription(S.g(S.cd_phone));
        UI.clk(fab, v -> {
            try { a.startActivity(new Intent(Intent.ACTION_DIAL)); } catch (Exception ignored) { }
        });
        callV = fab;
        // Call disc (40dp) above, More on the lower line, both at the side padding.
        bp = new LayoutParams(UI.dp(48), UI.dp(48), Gravity.END | Gravity.BOTTOM);
        bp.bottomMargin = UI.dp(CALL_UP);
        bp.rightMargin = -UI.dp((UI.ROW_MIN - UI.CALL_BTN) / 2); // disc edge on the 32dp margin
        addView(fab, bp);
        brv = fab;
        topV = top;
        FrameLayout more = new FrameLayout(a);
        more.addView(UI.icon(a, R.drawable.ic_more, Pal.fg, UI.ICON), new FrameLayout.LayoutParams(UI.dp(UI.ICON), UI.dp(UI.ICON), Gravity.CENTER));
        UI.iconPress(more);
        more.setContentDescription(S.g(S.act_more));
        UI.clk(more, (Runnable) new Act(27, a));
        mp = new LayoutParams(UI.dp(48), UI.dp(48), Gravity.START | Gravity.BOTTOM);
        mp.bottomMargin = UI.dp(MORE_UP);
        mp.leftMargin = -UI.dp((UI.ROW_MIN - UI.ICON) / 2); // dots edge on the 32dp margin
        addView(more, mp);
        // Charging line: right edge, on More's row; an overlay, so it never moves More or Call.
        LayoutParams cl = new LayoutParams(-2, UI.dp(UI.ROW_MIN), Gravity.BOTTOM | Gravity.END);
        cl.bottomMargin = UI.dp(MORE_UP);
        cl.leftMargin = UI.dp(UI.ROW_MIN + UI.SP_2);
        addView(chgLine, cl);
        LayoutParams hl = new LayoutParams(-2, UI.dp(UI.ROW_MIN), Gravity.BOTTOM | Gravity.START);
        hl.bottomMargin = cl.bottomMargin;
        hl.leftMargin = cl.leftMargin;
        addView(homeAsk, hl);

        setPadding(side, 0, side, 0);
        setAccessibilityDelegate(new AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View v, android.view.accessibility.AccessibilityNodeInfo i) {
                super.onInitializeAccessibilityNodeInfo(v, i);
                int[] n = {S.menu_apps, S.menu_shade, S.menu_lock, S.set_hidden, S.menu_settings};
                for (int k = 0; k < n.length; k++)
                    i.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(0x7f0000 + k, S.g(n[k])));
            }
            @Override public boolean performAccessibilityAction(View v, int act, android.os.Bundle b) {
                switch (act - 0x7f0000) {
                    case 0: a.pager.set(true, true); return true;
                    case 1: Sys.shade(a, false); return true;
                    case 2: Sys.lock(a, false); return true;
                    case 3: new Act(5, a).run(); return true;
                    case 4: a.push(new SettingsScreen(a)); return true;
                }
                return super.performAccessibilityAction(v, act, b);
            }
        });
        ins();
        applyPrefs();
    }

    /** Shows or hides the home widgets according to the settings toggles. */
    void applyPrefs() {
        clockV.setVisibility(Prefs.b(Prefs.H_TIME, true) ? VISIBLE : GONE);
        dateV.setVisibility(Prefs.b(Prefs.H_DATE, true) ? VISIBLE : GONE);
        battV.setVisibility(Prefs.b(Prefs.H_BATT, true) ? VISIBLE : GONE);
        if (!Prefs.b(Prefs.H_BATT, true)) chgLine.setVisibility(GONE);
        callV.setVisibility(Prefs.b(Prefs.H_CALL, true) && Sys.dials(a) ? VISIBLE : GONE);
        boolean y = Prefs.b(Prefs.H_YEAR, true), d = Prefs.b(Prefs.H_DAY, true);
        yearT.setVisibility(y ? VISIBLE : GONE);
        yearB.setVisibility(y ? VISIBLE : GONE);
        dayT.setVisibility(d ? VISIBLE : GONE);
        dayB.setVisibility(d ? VISIBLE : GONE);
    }

    /** Keeps the home list between the top block and the bottom row when the window is short or the font large. */
    @Override protected void onMeasure(int wm, int hm) {
        super.onMeasure(wm, hm);
        int top = 0, bot = 0;
        if (list.getChildCount() > 0) {
            int h = getMeasuredHeight(), nat = list.getMeasuredHeight(), gap = UI.dp(8);
            int pt = getPaddingTop(), pb = getPaddingBottom();
            int topB = pt + topV.getMeasuredHeight(), botT = h - pb - bp.bottomMargin + brv.getMeasuredHeight();
            int y0 = pt + (h - pt - pb - nat) / 2;
            if (y0 < topB + gap || y0 + nat > botT - gap) {
                top = topB - pt + gap;
                bot = h - pb - botT + gap;
            }
        }
        if (svLp.topMargin != top || svLp.bottomMargin != bot) {
            svLp.topMargin = top;
            svLp.bottomMargin = bot;
            super.onMeasure(wm, hm);
        }
        fitHomeAsk();
    }

    /** Moves "Use Sukkiri as home" one row up when a large font leaves no room for it beside the charging line. */
    private void fitHomeAsk() {
        LayoutParams p = (LayoutParams) homeAsk.getLayoutParams();
        int free = getMeasuredWidth() - getPaddingLeft() - getPaddingRight() - p.leftMargin - UI.dp(UI.SP_1);
        boolean tight = chgLine.getVisibility() == VISIBLE && homeAsk.getMeasuredWidth() + chgLine.getMeasuredWidth() > free;
        p.bottomMargin = UI.dp(tight ? MORE_UP + UI.ROW_MIN : MORE_UP);
    }

    @Override protected void onLayout(boolean c, int l, int t, int r, int b) {
        super.onLayout(c, l, t, r, b);
        android.graphics.Rect s = new android.graphics.Rect(sv.getLeft(), sv.getTop(), sv.getRight(), sv.getBottom());
        if (hint.getVisibility() != GONE) {
            boolean hide = list.getChildCount() > 0 && s.intersect(hint.getLeft(), hint.getTop(), hint.getRight(), hint.getBottom());
            if (hide != (hint.getVisibility() == INVISIBLE)) {
                hint.setVisibility(hide ? INVISIBLE : VISIBLE);
                if (hide) cue.halt();
                else if (on && !Prefs.b(Prefs.HINT, false)) cue.go();
            }
        }
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            // Swipe-left-for-apps starts at the right edge: keep the back gesture off a 200 dp band there.
            int y = Math.round((b - t) * 0.55f);
            ex.clear();
            ex.add(new android.graphics.Rect(r - l - UI.dp(48), y, r - l, Math.min(b - t, y + UI.dp(200))));
            edges();
        }
    }

    /** Applies the exclusion band only while Home is on top; the app list, a page or a sheet gets the full back edge. */
    void edges() {
        if (android.os.Build.VERSION.SDK_INT >= 29) setSystemGestureExclusionRects(a.covered() || (a.pager != null && a.pager.open) ? java.util.Collections.emptyList() : ex);
    }

    void ins() {
        int side = UI.dp(32);
        setPadding(Ins.l + side, Ins.t + UI.dp(32), Ins.r + side, Ins.b);
    }

    void menu(View anchor) {
        BottomSheet.list(a, null, new CharSequence[] {S.g(S.menu_apps), S.g(S.menu_shade),
                S.g(S.menu_lock), S.g(S.menu_settings), S.g(S.menu_setup), S.g(S.set_hidden)},
                new Runnable[] {
            new Act(0, a), new Act(1, a), new Act(2, a), new Act(3, a), new Act(4, a), new Act(5, a)});
    }

    void rebuildList() {
        list.removeAllViews();
        java.util.Set<String> keys = Prefs.set(Prefs.HOME);
        if (keys.isEmpty()) return;
        for (App x : Apps.visible(a)) {
            if (!keys.contains(x.key)) continue;
            TextView t = UI.tv(a, x.label, UI.TS_TITLE, Pal.fg);
            t.setPadding(0, UI.dp(10), UI.dp(24), UI.dp(10));
            Tap tp = new Tap(a, x);
            t.setOnClickListener(tp);
            t.setOnLongClickListener(tp);
            t.setTag(x);
            t.setMinHeight(UI.dp(48));
            UI.dimPress(t);
            A11y.actions(a, t);
            list.addView(t);
        }
    }

    void hideHint() {
        cue.halt();
        hint.setVisibility(GONE);
        Prefs.put(Prefs.HINT, true);
    }

    /** Shows the make-home hint while Sukkiri is not the default home app. */
    void checkHome() {
        homeAsk.setVisibility(Sys.homeHeld(a) ? GONE : VISIBLE);
    }

    void start() {
        on = true;
        applyPrefs(); // a dialer can be disabled while the launcher runs
        registerRx();
        progress();
        if (!Prefs.b(Prefs.HINT, false) && hint.getVisibility() == VISIBLE) cue.go();
    }

    void stop() {
        on = false;
        cue.halt();
        try { a.unregisterReceiver(tick); } catch (Exception ignored) { }
        try { a.unregisterReceiver(bat); } catch (Exception ignored) { }
    }

    /** Opens the system clock: alarms list, else the clock app's launcher entry; never throws. */
    void openClock() {
        try { a.startActivity(new Intent(AlarmClock.ACTION_SHOW_ALARMS)); return; } catch (Exception ignored) { }
        try {
            Intent i = a.getPackageManager().getLaunchIntentForPackage("com.google.android.deskclock");
            if (i != null) a.startActivity(i);
        } catch (Exception ignored) { }
    }

    void registerRx() {
        a.registerReceiver(tick, new IntentFilter(Intent.ACTION_TIME_TICK));
        Intent i = a.registerReceiver(bat, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i != null) battery(i);
    }

    void progress() {
        Calendar c = Calendar.getInstance();
        float day = (c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)) / 1440f;
        float year = (c.get(Calendar.DAY_OF_YEAR) - 1 + day) / c.getActualMaximum(Calendar.DAY_OF_YEAR);
        String ys = S.g(S.year_label, (int) (year * 100)), ds = S.g(S.day_label, (int) (day * 100));
        if (!ys.contentEquals(yearT.getText())) yearT.setText(ys);
        if (!ds.contentEquals(dayT.getText())) dayT.setText(ds);
        yearB.set(year);
        dayB.set(day);
    }

    void battery(Intent i) {
        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100 / Math.max(1, i.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
        int st = i.getIntExtra(BatteryManager.EXTRA_STATUS, 0);
        int plug = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0);
        boolean chg = plug != 0;
        if (!chg) speedRes = 0;
        batt.set(level, chg);
        String ns = level + "%";
        if (!ns.contentEquals(num.getText())) num.setText(ns);
        boolean full = st == BatteryManager.BATTERY_STATUS_FULL;
        int w = chg ? (full ? 0 : plug == BatteryManager.BATTERY_PLUGGED_WIRELESS ? S.chg_wireless : speed())
                : level <= 15 ? S.batt_low : 0;
        String ws = !chg && w != 0 ? S.g(w) : "";
        if (!ws.contentEquals(pct.getText())) pct.setText(ws);
        pct.setVisibility(ws.isEmpty() ? GONE : VISIBLE);
        String line = "";
        if (chg) line = ns + " \u2022 " + S.g(full ? S.chg_full : w);
        if (!line.contentEquals(chgLine.getText())) chgLine.setText(line);
        boolean show = chg && Prefs.b(Prefs.H_BATT, true);
        chgLine.setVisibility(show ? VISIBLE : GONE);
        int cm = UI.dp(show ? CALL_UP : CALL_UP - CALL_DROP);
        if (bp.bottomMargin != cm) { bp.bottomMargin = cm; callV.setLayoutParams(bp); }
    }

    /** Charging speed word from the battery current: under 0.5 A slow, to 1.5 A normal, to 3 A fast, above rapid. */
    int speed() {
        long now = SystemClock.elapsedRealtime();
        if (now - speedAt < 60000 && speedRes != 0) return speedRes;
        speedAt = now;
        long ma = 0;
        try {
            ma = Math.abs(((BatteryManager) a.getSystemService(Context.BATTERY_SERVICE))
                    .getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)) / 1000;
        } catch (Exception ignored) { }
        return speedRes = ma < 500 ? S.chg_slow : ma < 1500 ? S.chg_norm : ma < 3000 ? S.chg_fast : S.chg_rapid;
    }

    private long speedAt;
    private int speedRes;
}
