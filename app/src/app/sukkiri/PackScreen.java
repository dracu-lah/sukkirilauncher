// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;

final class PackScreen extends Screen {
    PackScreen(MainActivity a) {
        super(a, S.set_iconpack);
        build();
    }

    void build() {
        body.removeAllViews();
        String cur = Prefs.s(Prefs.PACK);
        PackageManager pm = a.getPackageManager();
        List<ResolveInfo> l = Apps.packs(a);
        boolean found = false;
        for (ResolveInfo ri : l) found |= ri.activityInfo.packageName.equals(cur);
        row(S.g(S.pack_none), !found, null, null);
        if (l.isEmpty()) note(S.g(S.pack_empty));
        for (ResolveInfo ri : l) {
            String pk = ri.activityInfo.packageName;
            row(ri.loadLabel(pm).toString(), pk.equals(cur), pk, ri.loadIcon(pm));
        }
    }

    /** 56dp row: 40dp icon, 16sp name, radio dot, 16dp apart, 32dp sides. */
    void row(String name, boolean sel, String pk, android.graphics.drawable.Drawable ic) {
        LinearLayout r = UI.row(a);
        r.setPaddingRelative(UI.dp(UI.EDGE), 0, UI.dp(UI.EDGE), 0);
        ImageView v = new ImageView(a);
        if (ic != null) v.setImageDrawable(ic);
        r.addView(v, UI.lp(UI.dp(40), UI.dp(40)));
        TextView t = UI.tv(a, name, UI.TS_OPTION, Pal.fg);
        t.setSingleLine();
        t.setPaddingRelative(UI.dp(16), 0, 0, 0);
        r.addView(t, UI.lpw());
        android.graphics.drawable.GradientDrawable g = UI.round(0, 10);
        g.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        g.setStroke(UI.dp(2), Pal.fg);
        View rb = new View(a);
        rb.setBackground(sel ? UI.oval(Pal.fg) : g);
        r.addView(rb, UI.lp(UI.dp(20), UI.dp(20)));
        UI.press(r);
        UI.clk(r, x -> {
            Prefs.put(Prefs.PACK, pk);
            if (pk != null) Prefs.put(Prefs.ICONS, true);
            Apps.resetIcons();
            a.appsReload();
            a.home.rebuildList();
            build();
        });
        LinearLayout.LayoutParams p = UI.lp(-1, UI.dp(56));
        p.setMargins(0, 0, 0, UI.dp(UI.SP_2));
        body.addView(r, p);
    }
}
