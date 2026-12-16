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
import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Editable;
import android.text.TextWatcher;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

final class AppListView extends LinearLayout {
    final MainActivity a;
    final EditText q;
    final ListView lv;
    final TextView empty;
    final Index idx;
    List<App> all = new ArrayList<>();
    final List<App> shown = new ArrayList<>();
    boolean loaded;
    BaseAdapter ad;
    LinearLayout recentHead;

    AppListView(MainActivity a) {
        super(a);
        this.a = a;
        setOrientation(VERTICAL);
        setClickable(true);
        q = UI.search(a, R.string.search_hint);
        q.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
            public void onTextChanged(CharSequence s, int x, int y, int z) {
                filter();
                if (shown.size() == 1 && !q.getText().toString().trim().isEmpty() && Prefs.b(Prefs.AUTO, true)) {
                    final App only = shown.get(0);
                    q.post(() -> { if (shown.size() == 1 && shown.get(0) == only) a.launch(only); });
                }
            }
            public void afterTextChanged(Editable e) { }
        });
        q.setOnEditorActionListener((v, id, e) -> {
            if (!shown.isEmpty() && !q.getText().toString().trim().isEmpty()) a.launch(shown.get(0));
            return true;
        });
        addView(q, UI.lp(-1, -2));

        FrameLayout fl = new FrameLayout(a);
        lv = new ListView(a);
        lv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        lv.setDivider(null);
        lv.setScrollingCacheEnabled(false);
        lv.setVerticalScrollBarEnabled(false);
        // Room after the last app so it scrolls up into easy thumb reach.
        lv.setPadding(0, 0, 0, UI.dp(120));
        lv.setClipToPadding(false);
        ad = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View v, ViewGroup p) {
                Row t = (Row) v;
                if (t == null) t = newRow();
                bind(t, shown.get(i));
                return t;
            }
        };
        lv.setAdapter(ad);
        fl.addView(lv, -1, -1);
        idx = new Index(a);
        idx.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        fl.addView(idx, new FrameLayout.LayoutParams(UI.dp(UI.LIST_PAD), -1, Gravity.END));
        idxLp = (FrameLayout.LayoutParams) idx.getLayoutParams();
        flv = fl;
        empty = UI.tv(a, a.getString(R.string.nothing_found), UI.TS_OPTION, Pal.dim);
        empty.setVisibility(GONE);
        fl.addView(empty, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_HORIZONTAL | Gravity.TOP));
        addTopButton(fl);
        addView(fl, UI.lp(-1, 0));
        ((LinearLayout.LayoutParams) fl.getLayoutParams()).weight = 1;
        ins();
        place();
    }

    Row newRow() {
        Row t = new Row(a);
        t.setTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, UI.TS_ROW * UI.fs);
        t.setTextColor(Pal.fg);
        t.setSingleLine();
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.setMinHeight(UI.dp(47.6f));
        t.setCompoundDrawablePadding(UI.dp(16));
        t.setGravity(Gravity.CENTER_VERTICAL);
        UI.dimPress(t);
        // dimPress() makes the row focusable, and since Android 8 ListView then skips its item click: the row handles taps itself.
        t.setOnClickListener(v -> a.launch((App) v.getTag(), v));
        t.setOnLongClickListener(v -> { a.appMenu((App) v.getTag()); return true; });
        A11y.actions(a, t);
        return t;
    }

    void bind(Row t, App x) {
        boolean lh = Prefs.b(Prefs.LEFT, false);
        t.lh = lh;
        t.setUsage(Apps.usageText(a, x.cn.getPackageName()));
        t.setContentDescription(t.use.isEmpty() ? null : x.label + ", " + t.use);
        t.setTag(x);
        t.setText(x.label);
        t.setTextColor(x.dim ? Pal.dim : Pal.fg);
        if (Prefs.b(Prefs.ICONS, false)) {
            android.graphics.drawable.Drawable d = Apps.icon(a, x);
            int s = UI.dp(UI.ICON_APP);
            d.setBounds(0, 0, s, s);
            t.setCompoundDrawables(d, null, null, null);
        } else t.setCompoundDrawables(null, null, null, null);
    }

    /** Header with the most recently launched apps; null when the setting is off or none are known. */
    LinearLayout recentView() {
        List<App> r = Prefs.b(Prefs.RECENT, false) ? Prefs.recent(all, 4) : new ArrayList<App>();
        if (r.isEmpty()) return null;
        LinearLayout h = new LinearLayout(a);
        h.setOrientation(VERTICAL);
        TextView t = UI.tv(a, a.getString(R.string.recent_head), UI.TS_CAPTION, Pal.dim);
        boolean lh = Prefs.b(Prefs.LEFT, false);
        t.setPadding(UI.dp(lh ? 74 : 30), UI.dp(8), UI.dp(30), UI.dp(4));
        h.addView(t, UI.lp(-1, -2));
        for (App x : r) {
            Row row = newRow();
            bind(row, x);
            row.setOnClickListener(v -> a.launch(x, v));
            row.setOnLongClickListener(v -> { a.appMenu(x); return true; });
            h.addView(row, UI.lp(-1, -2));
        }
        return h;
    }

    /** App row: name on the left, today's usage label drawn 38 dp from the right edge. */
    final class Row extends TextView {
        final Paint up = new Paint(Paint.ANTI_ALIAS_FLAG);
        String use = "";
        boolean lh;
        int w;

        Row(Context c) { super(c); }

        void setUsage(String u) {
            if (u.equals(use)) return;
            use = u;
            requestLayout();
            invalidate();
        }

        boolean rtl() { return getLayoutDirection() == LAYOUT_DIRECTION_RTL; }

        /** Distance from the edge where the label ends; clears the A-Z strip. */
        int end() { return UI.dp(lh ? 16 : 74); }

        void paint() {
            up.setTextSize(android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, UI.TS_CAPTION * UI.fs, getResources().getDisplayMetrics()));
        }

        /** Badge width: text plus 8dp each side, measured with the paint that draws it. */
        int bw() { return Math.round(up.measureText(use)) + UI.dp(16); }

        /** Reserves the label's width beside the name so the name ellipsizes before it can overlap. */
        @Override protected void onMeasure(int wm, int hm) {
            paint();
            int lw = use.isEmpty() ? 0 : bw() + UI.dp(8);
            int base = UI.dp(lh ? 74 : 30), far = UI.dp(lh ? 30 : 62);
            int near = Math.max(far, lw == 0 ? 0 : end() + lw);
            if (rtl()) setPadding(near, 0, base, 0); else setPadding(base, 0, near, 0);
            super.onMeasure(wm, hm);
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            if (use.isEmpty()) return;
            paint();
            int bw = bw(), bh = Math.round(up.descent() - up.ascent()) + UI.dp(6);
            boolean r = rtl();
            float x0 = r ? end() : getWidth() - end() - bw, cy = getHeight() / 2f;
            up.setColor(Pal.field);
            c.drawRoundRect(x0, cy - bh / 2f, x0 + bw, cy + bh / 2f, bh / 2f * UI.R_SCALE, bh / 2f * UI.R_SCALE, up);
            up.setColor(Pal.fg);
            up.setTextAlign(Paint.Align.CENTER);
            c.drawText(use, x0 + bw / 2f, cy - (up.ascent() + up.descent()) / 2f, up);
        }
    }

    FrameLayout.LayoutParams idxLp;
    FrameLayout flv;
    FrameLayout top;

    /** Applies the search position and index side settings. */
    void place() {
        boolean bot = Prefs.b(Prefs.S_BOT, false), lh = Prefs.b(Prefs.LEFT, false);
        removeView(q);
        LinearLayout.LayoutParams qp = UI.lp(-1, -2);
        if (bot) {
            qp.setMargins(UI.dp(24), UI.dp(8), UI.dp(24), UI.dp(16));
            addView(q, qp);
        } else {
            qp.setMargins(UI.dp(24), UI.dp(24), UI.dp(24), UI.dp(16));
            addView(q, 0, qp);
        }
        lv.setStackFromBottom(bot);
        idxLp.gravity = lh ? Gravity.START : Gravity.END;
        idxLp.setMargins(lh ? UI.dp(10) : 0, 0, lh ? 0 : UI.dp(10), 0);
        idx.left = lh;
        idx.requestLayout();
        idx.invalidate();
        lv.setSelection(0);
        lv.invalidateViews();
    }

    /** Shows the keyboard on the search field when the opt-in is on. */
    void focusSearch() {
        if (!Prefs.b(Prefs.KB_OPEN, false)) return;
        q.requestFocus();
        android.view.inputmethod.InputMethodManager m =
                (android.view.inputmethod.InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
        m.showSoftInput(q, 0);
    }

    /** Scroll to top: an outlined disc (call-button size) with an up arrow, shown once the list is scrolled past the first screen. */
    void addTopButton(FrameLayout fl) {
        top = new FrameLayout(a);
        FrameLayout disc = new FrameLayout(a);
        GradientDrawable ring = UI.oval(Pal.bg);
        ring.setStroke(UI.dp(1), Pal.fg);
        disc.setBackground(ring);
        top.addView(disc, new FrameLayout.LayoutParams(UI.dp(UI.CALL_BTN), UI.dp(UI.CALL_BTN), Gravity.CENTER));
        ImageView up = UI.icon(a, R.drawable.ic_down, Pal.fg, UI.ICON);
        up.setRotation(180);
        top.addView(up, new FrameLayout.LayoutParams(UI.dp(UI.ICON), UI.dp(UI.ICON), Gravity.CENTER));
        UI.focusRing(top);
        UI.tap(top, top, 0.5f, 1f);
        top.setContentDescription(a.getString(R.string.cd_top));
        UI.clk(top, v -> {
            if (lv.getFirstVisiblePosition() > 20) lv.setSelection(10);
            lv.smoothScrollToPosition(0);
        });
        top.setVisibility(GONE);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(UI.dp(48), UI.dp(48), Gravity.END | Gravity.BOTTOM);
        tp.rightMargin = UI.dp(UI.LIST_PAD);
        tp.bottomMargin = UI.dp(24);
        fl.addView(top, tp);
        lv.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            public void onScrollStateChanged(android.widget.AbsListView v, int st) { }
            public void onScroll(android.widget.AbsListView v, int first, int count, int total) { showTop(first > count); }
        });
    }

    void showTop(boolean on) {
        if (on == (top.getVisibility() == VISIBLE)) return;
        top.animate().cancel();
        if (on) {
            top.setVisibility(VISIBLE);
            top.setAlpha(0);
            top.animate().alpha(1).setDuration(UI.dur(150));
        } else top.animate().alpha(0).setDuration(UI.dur(120)).withEndAction(() -> top.setVisibility(GONE));
    }

    void ins() { setPadding(Ins.l, Ins.t, Ins.r, Ins.b); }

    void onOpen() {
        if (!loaded) reload();
        a.home.hideHint();
        if (Prefs.b(Prefs.RECENT, false) || recentHead != null) filter();
        Apps.loadUsage(a, () -> { if (recentHead != null) filter(); else ad.notifyDataSetChanged(); });
    }

    /** Empties the list data and rows; reload() refills them when the list is shown again. */
    void release() {
        loaded = false;
        all = new ArrayList<>();
        shown.clear();
        if (recentHead != null) { lv.removeHeaderView(recentHead); recentHead = null; }
        ad.notifyDataSetChanged();
    }

    void clearSearch() {
        q.setText("");
        q.clearFocus();
    }

    void onClose() {
        q.setText("");
        q.clearFocus();
        lv.setSelection(0);
    }

    void reload() {
        loaded = true;
        all = Apps.visible(a);
        filter();
    }

    void filter() {
        shown.clear();
        String t = q.getText().toString().trim().toLowerCase();
        for (App x : all) if (t.isEmpty() || x.low.contains(t)) shown.add(x);
        if (recentHead != null) { lv.removeHeaderView(recentHead); recentHead = null; }
        if (t.isEmpty() && Prefs.b(Prefs.RECENT, false)) {
            recentHead = recentView();
            if (recentHead != null) { lv.setAdapter(null); lv.addHeaderView(recentHead, null, false); lv.setAdapter(ad); }
        }
        ad.notifyDataSetChanged();
        empty.setVisibility(shown.isEmpty() ? VISIBLE : GONE);
        idx.setVisibility(t.isEmpty() ? VISIBLE : GONE);
    }

    /** A to Z strip on the right edge. */
    final class Index extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        static final String L = "#ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        boolean left;
        final java.util.ArrayList<android.graphics.Rect> ex = new java.util.ArrayList<>();

        Index(Context c) { super(c); p.setTextAlign(Paint.Align.CENTER); }

        /** Letter step: 19.1 dp, squeezed only when the strip is shorter than 27 letters. */
        float step() { return Math.min(UI.dp(19.1f), getHeight() / (float) L.length()); }

        /** Keep the system back gesture off the strip (the system honours at most 200 dp per edge). */
        @Override protected void onLayout(boolean ch, int l, int t, int r, int b) {
            super.onLayout(ch, l, t, r, b);
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                int h = UI.dp(200), mid = Math.min((b - t) / 2, (int) (step() * L.length() / 2));
                ex.clear();
                ex.add(new android.graphics.Rect(0, Math.max(0, mid - h / 2), r - l, Math.min(b - t, mid + h / 2)));
                edges();
            }
        }

        /** Applies the strip's exclusion only while the list is on top; a page or sheet above it gets the full back edge. */
        void edges() {
            if (android.os.Build.VERSION.SDK_INT >= 29) setSystemGestureExclusionRects(a.covered() ? java.util.Collections.emptyList() : ex);
        }

        @Override protected void onDraw(Canvas c) {
            float h = step();
            p.setTextSize(UI.dp(UI.TS_INDEX) * UI.fs);
            p.setColor(Pal.fg);
            float top = 0;
            for (int i = 0; i < L.length(); i++)
                c.drawText(L, i, i + 1, left ? getWidth() - UI.dp(15.5f) : UI.dp(15.5f), top + h * i + h / 2 + p.getTextSize() / 3, p);
        }

        char lastCh;
        @Override public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) lastCh = 0;
            if (e.getAction() == MotionEvent.ACTION_DOWN) getParent().requestDisallowInterceptTouchEvent(true);
            float h = step();
            int i = (int) (e.getY() / h);
            i = Math.max(0, Math.min(L.length() - 1, i));
            char ch = L.charAt(i);
            if (ch != lastCh) { lastCh = ch; UI.tick(this); }
            for (int k = 0; k < shown.size(); k++) {
                char c = shown.get(k).letter();
                if (c >= ch) { lv.setSelection(k + lv.getHeaderViewsCount()); break; }
            }
            return true;
        }
    }
}
