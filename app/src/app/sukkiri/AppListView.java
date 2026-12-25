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
    static final int FADE = 50;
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
        q = UI.search(a, S.search_hint);
        q.setMinHeight(UI.dp(44));
        q.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
            public void onTextChanged(CharSequence s, int x, int y, int z) {
                filter();
                if (shown.size() == 1 && !q.getText().toString().trim().isEmpty() && Prefs.b(Prefs.AUTO, false)) {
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
        // Rows dissolve over FADE dp at both ends of the list; the padding keeps the first and last row clear of it at rest.
        lv = new ListView(a) {
            @Override protected float getTopFadingEdgeStrength() { return 1; }
            @Override protected float getBottomFadingEdgeStrength() { return 1; }
        };
        lv.setVerticalFadingEdgeEnabled(true);
        lv.setFadingEdgeLength(UI.dp(FADE));
        lv.setOverScrollMode(View.OVER_SCROLL_NEVER);
        lv.setDivider(null);
        lv.setScrollingCacheEnabled(false);
        lv.setVerticalScrollBarEnabled(false);
        lv.setPadding(0, UI.dp(FADE), 0, UI.dp(FADE));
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
        fl.addView(idx, new FrameLayout.LayoutParams(UI.dp(Index.BUB_X + Index.X + Index.BUB_R), -1, Gravity.END));
        idxLp = (FrameLayout.LayoutParams) idx.getLayoutParams();
        flv = fl;
        empty = UI.tv(a, S.g(S.nothing_found), UI.TS_OPTION, Pal.dim);
        empty.setVisibility(GONE);
        FrameLayout.LayoutParams ep = new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_HORIZONTAL | Gravity.TOP);
        ep.topMargin = UI.dp(16);
        fl.addView(empty, ep);
        addTopButton(fl);
        addView(fl, UI.lp(-1, 0));
        LinearLayout.LayoutParams flp = (LinearLayout.LayoutParams) fl.getLayoutParams();
        flp.weight = 1;
        flp.topMargin = flp.bottomMargin = UI.dp(8);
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
        Tap tp = new Tap(a, null);
        t.setOnClickListener(tp);
        t.setOnLongClickListener(tp);
        A11y.actions(a, t);
        return t;
    }

    void bind(Row t, App x) {
        boolean lh = Prefs.b(Prefs.LEFT, false);
        t.lh = lh;
        t.setUsage(x.user == null ? Apps.usageText(a, x.cn.getPackageName()) : "");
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
        TextView t = UI.tv(a, S.g(S.recent_head), UI.TS_CAPTION, Pal.dim);
        boolean lh = Prefs.b(Prefs.LEFT, false);
        t.setPadding(UI.dp(lh ? 74 : 30), UI.dp(8), UI.dp(30), UI.dp(4));
        h.addView(t, UI.lp(-1, -2));
        for (App x : r) {
            Row row = newRow();
            bind(row, x);
            Tap tp = new Tap(a, x);
            row.setOnClickListener(tp);
            row.setOnLongClickListener(tp);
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
    boolean topOn;

    /** Applies the search position and index side settings. */
    void place() {
        boolean bot = Prefs.b(Prefs.S_BOT, false), lh = Prefs.b(Prefs.LEFT, false);
        removeView(q);
        LinearLayout.LayoutParams qp = UI.lp(-1, -2);
        if (bot) {
            qp.setMargins(UI.dp(16), 0, UI.dp(16), UI.dp(16));
            addView(q, qp);
        } else {
            qp.setMargins(UI.dp(16), UI.dp(32), UI.dp(16), 0);
            addView(q, 0, qp);
        }
        lv.setStackFromBottom(bot);
        idxLp.gravity = lh ? Gravity.START : Gravity.END;
        idx.left = lh;
        idx.requestLayout();
        idx.invalidate();
        lv.setSelectionFromTop(0, lv.getWidth() > 0 ? 0 : UI.dp(FADE)); // before the first measure ListView reads its top padding as 0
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

    /** Scroll to top: an outlined disc with an up arrow, shown as soon as the list is scrolled by half a row, however short it is. */
    void addTopButton(FrameLayout fl) {
        top = new FrameLayout(a);
        FrameLayout disc = new FrameLayout(a);
        GradientDrawable ring = UI.oval(Pal.bg);
        ring.setStroke(UI.dp(1), Pal.fg);
        disc.setBackground(ring);
        top.addView(disc, new FrameLayout.LayoutParams(-1, -1));
        ImageView up = UI.icon(a, Ic.BACK, Pal.fg, UI.ICON);
        up.setRotation(UI.rtl() ? -90 : 90); // the back arrow is mirrored in RTL
        top.addView(up, new FrameLayout.LayoutParams(UI.dp(UI.ICON), UI.dp(UI.ICON), Gravity.CENTER));
        UI.focusRing(top);
        UI.tap(top, top, 0.5f, 1f);
        top.setContentDescription(S.g(S.cd_top));
        UI.clk(top, v -> toTop());
        top.setVisibility(GONE);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(UI.dp(50), UI.dp(50), Gravity.END | Gravity.BOTTOM);
        tp.setMarginEnd(UI.dp(30));
        tp.bottomMargin = UI.dp(22);
        fl.addView(top, tp);
        lv.setOnScrollListener(new android.widget.AbsListView.OnScrollListener() {
            public void onScrollStateChanged(android.widget.AbsListView v, int st) { }
            public void onScroll(android.widget.AbsListView v, int first, int count, int total) {
                showTop(first > 0 || count > 0 && v.getChildAt(0).getTop() < UI.dp(FADE - 24));
            }
        });
    }

    /** Glides to the first row in one eased move, however far down the list is; jumps when animations are off. */
    void toTop() {
        int n = lv.getChildCount(), ms = UI.dur(450);
        if (n == 0 || ms == 0) { lv.setSelection(0); return; }
        int far = lv.getFirstVisiblePosition() * lv.getChildAt(n - 1).getHeight() + lv.getPaddingTop() - lv.getChildAt(0).getTop();
        if (recentHead != null) far += recentHead.getHeight(); // taller than a row; the list stops at its top edge
        lv.smoothScrollBy(-far, ms);
    }

    void showTop(boolean on) {
        if (on == topOn) return;
        topOn = on;
        top.animate().cancel();
        if (on) {
            if (top.getVisibility() != VISIBLE) top.setAlpha(0);
            top.setVisibility(VISIBLE);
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
        String t = App.fold(q.getText().toString().trim());
        for (int r = 0; r < 3; r++) for (App x : all) if (x.rank(t) == r) shown.add(x);
        if (recentHead != null) { lv.removeHeaderView(recentHead); recentHead = null; }
        if (t.isEmpty() && Prefs.b(Prefs.RECENT, false)) {
            recentHead = recentView();
            if (recentHead != null) { lv.setAdapter(null); lv.addHeaderView(recentHead, null, false); lv.setAdapter(ad); }
        }
        ad.notifyDataSetChanged();
        empty.setVisibility(shown.isEmpty() ? VISIBLE : GONE);
        idx.setVisibility(t.isEmpty() ? VISIBLE : GONE);
    }

    /**
     * A to Z strip on the list's end edge, centred on the page. While touched, the letters near the finger swell and
     * bow into the list, with the current letter in a bubble beside them. The view is wider than the strip so the wave has room;
     * touches outside the strip fall through to the rows.
     */
    final class Index extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        static final String L = "#ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        /** Letter centre from the edge, touch width, wave height, bubble distance from the letters' rest line, bubble radius (dp). */
        static final int X = 35, HIT = 60, WAVE = 70, BUB_X = 138, BUB_R = 23;
        /** Letters each side of the finger that the wave reaches. */
        static final float REACH = 5.3f;
        boolean left;
        float wave, fy;
        char lastCh;
        android.animation.ValueAnimator an;
        final java.util.ArrayList<android.graphics.Rect> ex = new java.util.ArrayList<>();

        Index(Context c) { super(c); p.setTextAlign(Paint.Align.CENTER); }

        /** Height of the page inside the system bars. */
        int page() { return AppListView.this.getHeight() - Ins.t - Ins.b; }

        /** Letter step: 19 dp, squeezed when the strip would come closer than 130 dp to either end of the page. */
        float step() { return Math.min(19 * UI.dens, Math.max(UI.dp(6), (page() - UI.dp(260)) / (float) L.length())); }

        /** Top of the first letter's cell. */
        float y0() { return Ins.t + page() / 2f - step() * L.length() / 2 - flv.getTop(); }

        boolean onLeft() { return left != (getLayoutDirection() == LAYOUT_DIRECTION_RTL); }

        /** Keep the system back gesture off the strip (the system honours at most 200 dp per edge). */
        @Override protected void onLayout(boolean ch, int l, int t, int r, int b) {
            super.onLayout(ch, l, t, r, b);
            if (android.os.Build.VERSION.SDK_INT >= 29) {
                int h = UI.dp(100), mid = (int) (y0() + step() * L.length() / 2), w = UI.dp(HIT), x = onLeft() ? 0 : r - l - w;
                ex.clear();
                ex.add(new android.graphics.Rect(x, Math.max(0, mid - h), x + w, Math.min(b - t, mid + h)));
                edges();
            }
        }

        /** Applies the strip's exclusion only while the list is on top; a page or sheet above it gets the full back edge. */
        void edges() {
            if (android.os.Build.VERSION.SDK_INT >= 29) setSystemGestureExclusionRects(a.covered() ? java.util.Collections.emptyList() : ex);
        }

        void letter(Canvas c, int i, float x, float y, float size) {
            p.setTextSize(size);
            c.drawText(L, i, i + 1, x, y + size * 0.36f, p);
        }

        @Override protected void onDraw(Canvas c) {
            float h = step(), y0 = y0(), size = UI.dp(UI.TS_INDEX) * UI.fs, in = onLeft() ? 1 : -1;
            float x = onLeft() ? UI.dp(X) : getWidth() - UI.dp(X);
            p.setColor(Pal.fg);
            for (int i = 0; i < L.length(); i++) {
                float y = y0 + h * i + h / 2, d = Math.abs(y - fy) / h;
                float k = d < REACH ? wave * (float) Math.cos(d / REACH * Math.PI / 2) : 0;
                letter(c, i, x + in * k * UI.dp(WAVE), y, size * (1 + 0.9f * k));
            }
            if (wave == 0) return;
            int i = L.indexOf(lastCh);
            float bx = x + in * UI.dp(BUB_X), by = y0 + h * i + h / 2;
            p.setColor(Pal.track);
            c.drawCircle(bx, by, UI.dp(BUB_R) * wave, p);
            p.setColor(Pal.fg);
            letter(c, i, bx, by, UI.dp(26) * wave);
        }

        void wave(float to) {
            if (an != null) an.cancel();
            an = android.animation.ValueAnimator.ofFloat(wave, to).setDuration(UI.dur(120));
            an.addUpdateListener(v -> {
                wave = (float) v.getAnimatedValue();
                if (onLeft()) lv.setAlpha(1 - 0.75f * wave); // on this side the wave runs over the names
                invalidate();
            });
            an.start();
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float h = step(), y = e.getY() - y0(), end = h * L.length();
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                if ((onLeft() ? e.getX() : getWidth() - e.getX()) > UI.dp(HIT) || y < -h || y > end + h) return false;
                lastCh = 0;
                getParent().requestDisallowInterceptTouchEvent(true);
                wave(1);
            }
            if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) { wave(0); return true; }
            fy = y0() + Math.max(0, Math.min(end, y));
            invalidate();
            char ch = L.charAt(Math.max(0, Math.min(L.length() - 1, (int) (y / h))));
            if (ch == lastCh || shown.isEmpty()) return true;
            lastCh = ch;
            UI.tick(this);
            int k = 0;
            while (k < shown.size() - 1 && shown.get(k).letter() < ch) k++;
            lv.setSelection(k + lv.getHeaderViewsCount());
            return true;
        }
    }
}
