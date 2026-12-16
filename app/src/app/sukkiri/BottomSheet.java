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
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The one sheet used for every menu, picker, confirm and message. Sits on top of the root layout:
 * scrim tap, back, drag down and a button all dismiss it. Bottom padding follows the keyboard.
 * Look: 16dp top corners, 30% scrim, 250ms slide.
 */
final class BottomSheet extends FrameLayout {
    final MainActivity a;
    final LinearLayout panel, content;
    final View scrim;
    final int slop;
    boolean closing;
    float downY, startTy;
    boolean dragging;
    VelocityTracker vt;
    Runnable onClose;

    /** Panel that takes over a downward drag. */
    final class Panel extends LinearLayout {
        Panel(Context c) { super(c); }

        @Override public boolean onInterceptTouchEvent(MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downY = e.getRawY();
                    dragging = false;
                    if (vt != null) vt.recycle();
                    vt = VelocityTracker.obtain();
                    vt.addMovement(e);
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (vt != null) vt.addMovement(e);
                    if (e.getRawY() - downY > slop) { dragging = true; return true; }
                    break;
                default:
            }
            return false;
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (vt != null) vt.addMovement(e);
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_MOVE:
                    setTranslationY(Math.max(0, e.getRawY() - downY));
                    scrim.setAlpha(1 - Math.min(1, getTranslationY() / Math.max(1, getHeight())));
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    float v = 0;
                    if (vt != null) { vt.computeCurrentVelocity(1000); v = vt.getYVelocity(); vt.recycle(); vt = null; }
                    if (e.getActionMasked() == MotionEvent.ACTION_UP && (getTranslationY() > getHeight() / 3f || v > 1500)) dismiss();
                    else if (!closing) {
                        animate().translationY(0).setDuration(UI.dur(150)).start();
                        scrim.animate().alpha(1).setDuration(UI.dur(150)).start();
                    }
                    dragging = false;
                    break;
                default:
            }
            return true;
        }
    }

    BottomSheet(MainActivity a) {
        super(a);
        this.a = a;
        slop = ViewConfiguration.get(a).getScaledTouchSlop();
        scrim = new View(a) {
            @Override protected boolean onSetAlpha(int alpha) {
                getBackground().setAlpha(alpha);
                return true;
            }
        };
        scrim.setBackgroundColor(UI.SCRIM);
        scrim.setOnClickListener(go(null));
        addView(scrim, -1, -1);
        panel = new Panel(a);
        panel.setOrientation(LinearLayout.VERTICAL);
        float r = UI.dp(UI.R_SHEET);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Pal.surf);
        g.setCornerRadii(new float[] {r, r, r, r, 0, 0, 0, 0});
        panel.setBackground(g);
        panel.setClickable(true);
        panel.setPadding(0, UI.dp(16), 0, UI.dp(16));
        content = panel;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        addView(panel, lp);
        setOnApplyWindowInsetsListener((v, w) -> { ins(); return w; });
    }

    /** Keyboard and nav bar: keep the sheet above them. */
    void ins() {
        setPadding(Ins.l, 0, Ins.r, Ins.b);
    }

    BottomSheet title(int res) { return title(S.g(res)); }

    /** Click listener that closes the sheet, then runs r. */
    View.OnClickListener go(Runnable r) {
        return x -> { dismiss(); if (r != null) r.run(); };
    }

    /** Header row: back arrow (closes the sheet) and a 20sp bold title. */
    BottomSheet title(CharSequence t) {
        if (t == null) return this;
        LinearLayout h = UI.titleBar(a, t, go(null), 0);
        h.setPadding(h.getPaddingLeft(), 0, h.getPaddingRight(), UI.dp(8));
        if (android.os.Build.VERSION.SDK_INT >= 28) panel.setAccessibilityPaneTitle(t);
        panel.addView(h);
        lastItem = false;
        return this;
    }

    BottomSheet msg(CharSequence t) {
        TextView v = UI.tv(a, t, UI.TS_ROW, Pal.dim);
        v.setPadding(UI.dp(UI.EDGE), 0, UI.dp(UI.EDGE), UI.dp(12));
        panel.addView(v);
        lastItem = false;
        return this;
    }

    /** Tappable row; dismisses first, then runs. */
    boolean lastItem;

    /** Tappable row (16sp, 16dp above and below, 32dp sides) with a 1dp divider inset 32dp above all but the first. */
    BottomSheet item(CharSequence label, Runnable r) {
        if (lastItem) {
            View d = new View(a);
            d.setBackgroundColor(Pal.field);
            d.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams dp = UI.lp(-1, UI.dp(1));
            dp.setMargins(UI.dp(UI.EDGE), 0, UI.dp(UI.EDGE), 0);
            panel.addView(d, dp);
        }
        TextView v = UI.tv(a, label, UI.TS_OPTION, Pal.fg);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setMinHeight(UI.dp(48));
        v.setPadding(UI.dp(UI.EDGE), UI.dp(16), UI.dp(UI.EDGE), UI.dp(16));
        UI.press(v);
        UI.clk(v, go(r));
        panel.addView(v);
        lastItem = true;
        return this;
    }

    BottomSheet spacer(int dp) {
        panel.addView(new View(a), UI.lp(-1, UI.dp(dp)));
        return this;
    }

    BottomSheet view(View v) {
        panel.addView(v);
        return this;
    }

    /** Row of buttons at the end; the last one is the filled primary. Dismisses, then runs. */
    BottomSheet buttons(CharSequence[] labels, Runnable[] acts) {
        LinearLayout row = UI.row(a);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        row.setPadding(UI.dp(16), UI.dp(4), UI.dp(16), UI.dp(4)); // 48dp buttons draw 40dp, so the row looks as before
        for (int i = 0; i < labels.length; i++) {
            boolean last = i == labels.length - 1;
            TextView b = UI.btn(a, labels[i], last);
            final Runnable r = acts[i];
            UI.clk(b, go(r));
            LinearLayout.LayoutParams p = UI.lp(-2, -2);
            p.setMarginStart(UI.dp(8));
            row.addView(b, p);
        }
        panel.addView(row);
        return this;
    }

    BottomSheet onClose(Runnable r) {
        onClose = r;
        return this;
    }

    BottomSheet show() {
        if (a.sheet != null) a.sheet.close(false);
        a.sheet = this;
        a.edges();
        a.root.addView(this, -1, -1);
        trap(true);
        ins();
        scrim.setAlpha(0);
        scrim.animate().alpha(1).setDuration(UI.dur(220)).start();
        // Size the panel before its first draw so the slide starts on the first frame.
        panel.getViewTreeObserver().addOnPreDrawListener(new android.view.ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                panel.getViewTreeObserver().removeOnPreDrawListener(this);
                if (closing) return true; // closed before the first frame: the slide-out must not be replaced by the slide-in
                panel.setTranslationY(panel.getHeight());
                panel.animate().translationY(0).setDuration(UI.dur(220))
                        .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
                return true;
            }
        });
        return this;
    }

    void dismiss() { close(true); }

    /** Focus trap: screen readers and keyboard focus stay inside the sheet while it is open. */
    void trap(boolean on) {
        int m = on ? IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS : IMPORTANT_FOR_ACCESSIBILITY_AUTO;
        a.pager.setImportantForAccessibility(m);
        for (Screen s : a.stack) s.setImportantForAccessibility(m);
        if (on) panel.requestFocus();
    }

    void close(boolean anim) {
        if (closing) return;
        closing = true;
        InputMethodManager im = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
        im.hideSoftInputFromWindow(getWindowToken(), 0);
        if (a.sheet == this) { a.sheet = null; a.edges(); }
        trap(false);
        if (onClose != null) onClose.run();
        if (!anim || !isAttachedToWindow()) { a.root.removeView(this); return; }
        scrim.animate().alpha(0).setDuration(UI.dur(180)).start();
        panel.animate().translationY(panel.getHeight() + UI.dp(8)).setDuration(UI.dur(180))
                .setInterpolator(new android.view.animation.AccelerateInterpolator())
                .withEndAction(new Act(30, a, this)).start();
    }

    /** Pick-one list: title plus rows. */
    static void list(MainActivity a, CharSequence title, CharSequence[] labels, Runnable[] acts) {
        BottomSheet s = new BottomSheet(a).title(title);
        if (title != null) s.spacer(8);
        for (int i = 0; i < labels.length; i++) s.item(labels[i], acts[i]);
        s.show();
    }

    /** Message with one OK button. */
    static void info(MainActivity a, CharSequence title, CharSequence msg) {
        new BottomSheet(a).title(title).msg(msg)
                .buttons(new CharSequence[] {S.g(S.ok)}, new Runnable[] {null}).show();
    }
}
