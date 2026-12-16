// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.os.Build;
import android.view.WindowInsets;

final class Ins {
    static int l, t, r, b;

    @SuppressWarnings("deprecation")
    static void set(WindowInsets w, android.content.Context c) {
        if (Build.VERSION.SDK_INT >= 30) {
            android.graphics.Insets i = w.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
            l = i.left; t = i.top; r = i.right; b = i.bottom;
        } else {
            l = w.getSystemWindowInsetLeft(); t = w.getSystemWindowInsetTop();
            r = w.getSystemWindowInsetRight(); b = w.getSystemWindowInsetBottom();
        }
        // Wide windows (tablets, unfolded foldables): centre the content in a 480 dp column.
        int sw = c.getResources().getConfiguration().screenWidthDp;
        if (sw >= 600) {
            int ex = Math.round((sw - 480) / 2f * c.getResources().getDisplayMetrics().density);
            l += ex; r += ex;
        }
    }
}
