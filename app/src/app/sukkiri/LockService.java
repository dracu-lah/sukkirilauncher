// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

/** Optional. Only performs the lock-screen global action (keeps fingerprint unlock); it reads no events and no window content. */
public class LockService extends AccessibilityService {
    static LockService live;

    @Override protected void onServiceConnected() { live = this; }
    @Override public boolean onUnbind(android.content.Intent i) { live = null; return super.onUnbind(i); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) { }
    @Override public void onInterrupt() { }

    /** True when the service is connected and the lock action was sent. */
    static boolean lock() {
        return live != null && android.os.Build.VERSION.SDK_INT >= 28 && live.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
    }
}
