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
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;

/** Home page with the app list sliding in from the right; swipe down opens notifications. */
final class Pager extends FrameLayout {
    final MainActivity a;
    HomeView home;
    AppListView apps;
    boolean open, drag, fired;
    float x0, y0;
    VelocityTracker vt;
    final int slop;
    final GestureDetector gd;
    final android.view.ScaleGestureDetector sd;
    float pinch = 1;
    android.animation.ValueAnimator anim0;

    Pager(MainActivity a) {
        super(a);
        this.a = a;
        slop = ViewConfiguration.get(a).getScaledTouchSlop();
        gd = new GestureDetector(a, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDoubleTap(MotionEvent e) {
                if (!open && Prefs.b(Prefs.LOCK, true)) Sys.lock(a, true);
                return true;
            }
        });
        sd = new android.view.ScaleGestureDetector(a, new android.view.ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(android.view.ScaleGestureDetector d) { pinch *= d.getScaleFactor(); return true; }
            @Override public void onScaleEnd(android.view.ScaleGestureDetector d) { pinchDone(); }
        });
    }

    void pinchDone() {
        if (pinch > 1.25f && !open && Prefs.b(Prefs.PINCH, true) && a.stack.isEmpty()) {
            Lock.auth(a, () -> a.push(new ManageScreen(a, ManageScreen.HIDDEN)));
        }
        pinch = 1;
    }

    void init(HomeView h) {
        home = h;
        addView(h, -1, -1);
    }

    /** One continuous surface: Apps at x, Home exactly one width to its left, both moving 1:1. */
    void slide(float x) {
        if (apps != null) apps.setTranslationX(x);
        if (home != null) home.setTranslationX(x - getWidth());
    }

    /** The app list is built on the first swipe, not at launch. */
    AppListView ensure() {
        if (apps == null) {
            apps = new AppListView(a);
            a.apps = apps;
            addView(apps, -1, -1);
            apps.setVisibility(GONE);
            apps.setTranslationX(getWidth());
        }
        return apps;
    }

    /** Frees the closed app list entirely; ensure() builds it again on the next swipe. */
    void drop() {
        if (apps == null || open) return;
        if (anim0 != null) anim0.cancel();
        removeView(apps);
        apps = null;
        a.apps = null;
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        slide(open ? 0 : w);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e) {
        gd.onTouchEvent(e);
        sd.onTouchEvent(e);
        if (e.getPointerCount() > 1) { if (!drag) fired = true; return true; }
        int w = getWidth();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                x0 = e.getX(); y0 = e.getY(); drag = false; fired = false;
                if (vt != null) vt.recycle();
                vt = VelocityTracker.obtain();
                super.dispatchTouchEvent(e);
                return true;
            case MotionEvent.ACTION_MOVE:
                if (vt != null) vt.addMovement(e);
                float dx = e.getX() - x0, dy = e.getY() - y0;
                if (!drag && !fired) {
                    if (Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy) * 1.5f && (open ? dx > 0 : dx < 0)) {
                        drag = true;
                        MotionEvent c = MotionEvent.obtain(e);
                        c.setAction(MotionEvent.ACTION_CANCEL);
                        super.dispatchTouchEvent(c);
                        c.recycle();
                        ensure().onOpen();
                        apps.setVisibility(VISIBLE);
                        a.edges();
                    } else if (!open && dy > slop * 4 && dy > Math.abs(dx) * 2) {
                        fired = true;
                        if (Prefs.b(Prefs.SHADE, true)) Sys.shade(a, true);
                    }
                }
                if (drag) {
                    float t = open ? Math.max(0, dx) : Math.max(0, w + dx);
                    slide(Math.min(w, t));
                    return true;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (drag) {
                    vt.addMovement(e);
                    vt.computeCurrentVelocity(1000);
                    float vx = vt.getXVelocity();
                    boolean o = vx < -800 ? true : vx > 800 ? false : apps.getTranslationX() < w / 2f;
                    drag = false;
                    set(o, true);
                    return true;
                }
                break;
        }
        return super.dispatchTouchEvent(e);
    }

    void set(boolean o, boolean anim) {
        open = o;
        a.edges();
        int w = getWidth();
        if (o) { ensure().onOpen(); apps.setVisibility(VISIBLE); }
        else hideKeys();
        if (apps == null) return;
        float to = o ? 0 : w;
        if (!anim) {
            if (anim0 != null) anim0.cancel();
            slide(to);
            if (!o) { apps.setVisibility(GONE); apps.onClose(); } else apps.focusSearch();
            return;
        }
        if (anim0 != null) anim0.cancel();
        android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(apps.getTranslationX(), to);
        anim0 = va;
        va.setDuration(UI.dur(250));
        va.setInterpolator(new DecelerateInterpolator());
        va.addUpdateListener(v -> slide((Float) v.getAnimatedValue()));
        va.addListener(new android.animation.AnimatorListenerAdapter() {
            boolean x;
            @Override public void onAnimationCancel(android.animation.Animator an) { x = true; }
            @Override public void onAnimationEnd(android.animation.Animator an) {
                if (x) return;
                slide(to);
                if (!open) { apps.setVisibility(GONE); apps.onClose(); } else apps.focusSearch();
            }
        });
        va.start();
    }

    void hideKeys() {
        InputMethodManager m = (InputMethodManager) a.getSystemService(Context.INPUT_METHOD_SERVICE);
        m.hideSoftInputFromWindow(getWindowToken(), 0);
    }
}
