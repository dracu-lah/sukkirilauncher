// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.view.View;

/** Tap and long-press on an app row: launch or open its menu. x is the app, or null to read it from the view tag. */
final class Tap implements View.OnClickListener, View.OnLongClickListener {
    final MainActivity a;
    final App x;

    Tap(MainActivity a, App x) {
        this.a = a;
        this.x = x;
    }

    @Override public void onClick(View v) {
        a.launch(x != null ? x : (App) v.getTag(), v);
    }

    @Override public boolean onLongClick(View v) {
        a.appMenu(x != null ? x : (App) v.getTag());
        return true;
    }
}
