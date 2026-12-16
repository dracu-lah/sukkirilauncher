// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.os.Bundle;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction;

/** TalkBack custom actions for app rows. Long press is invisible to TalkBack users, so offer the same choices. */
final class A11y {
    static final int HIDE = 0x7F0A0001, RENAME = 0x7F0A0002, MENU = 0x7F0A0003;

    /** The row's tag must hold its App. */
    static void actions(MainActivity a, View v) {
        v.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View h, AccessibilityNodeInfo i) {
                super.onInitializeAccessibilityNodeInfo(h, i);
                i.addAction(new AccessibilityAction(HIDE, a.getString(R.string.act_hide)));
                i.addAction(new AccessibilityAction(RENAME, a.getString(R.string.act_rename)));
                i.addAction(new AccessibilityAction(MENU, a.getString(R.string.act_more)));
            }

            @Override public boolean performAccessibilityAction(View h, int act, Bundle args) {
                if (!(h.getTag() instanceof App)) return super.performAccessibilityAction(h, act, args);
                App x = (App) h.getTag();
                if (act == HIDE) a.hide(x);
                else if (act == RENAME) a.rename(x, null);
                else if (act == MENU) a.appMenu(x);
                else return super.performAccessibilityAction(h, act, args);
                return true;
            }
        });
    }
}
