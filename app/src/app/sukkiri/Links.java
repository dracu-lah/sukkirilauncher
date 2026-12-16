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
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.ImageView;
import android.widget.LinearLayout;

/** Support links in one place; each opens in the browser, nothing is loaded in the app. */
final class Links {
    static final String COFFEE = "https://buymeacoffee.com/nevil.dev";
    static final String SPONSORS = "https://github.com/sponsors/dracu-lah";
    static final String SITE = "https://sukkirilauncher.com";
    static final String REPO = "https://github.com/dracu-lah/sukkirilauncher";
    static final String ISSUES = REPO + "/issues";

    private Links() { }

    static void open(MainActivity a, String url) {
        try { a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)); }
        catch (Exception ignored) { }
    }

    /** Website, source and issue rows; coffee and sponsor rows except in the Play build. */
    static View[] rows(MainActivity a, Runnable before, int padX) {
        View web = row(a, R.drawable.ic_web, R.string.sup_website, SITE, before, padX);
        View src = row(a, R.drawable.ic_github, R.string.sup_source, REPO, before, padX);
        View bug = row(a, R.drawable.ic_bug, R.string.sup_issue, ISSUES, before, padX);
        if (a.getResources().getBoolean(R.bool.play_build)) return new View[] {web, src, bug};
        return new View[] {
            row(a, R.drawable.ic_cup, R.string.sup_coffee, COFFEE, before, padX),
            row(a, R.drawable.ic_heart, R.string.sup_sponsors, SPONSORS, before, padX), web, src, bug};
    }

    static LinearLayout row(MainActivity a, int icon, int label, String url, Runnable before, int padX) {
        LinearLayout r = UI.item(a, a.getString(label), null, UI.TS_ROW, padX);
        ImageView i = UI.icon(a, icon, Pal.fg, 24);
        i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        UI.put(r, i, 24, 24);
        String name = a.getString(label);
        r.setContentDescription(a.getString(R.string.sup_open, name));
        UI.press(r);
        r.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View v, AccessibilityNodeInfo n) {
                super.onInitializeAccessibilityNodeInfo(v, n);
                n.addAction(new AccessibilityNodeInfo.AccessibilityAction(
                        AccessibilityNodeInfo.ACTION_CLICK, a.getString(R.string.sup_act)));
            }
        });
        UI.clk(r, v -> { if (before != null) before.run(); open(a, url); });
        return r;
    }
}
