// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.content.ComponentName;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.ResolveInfo;
import android.os.UserHandle;

final class App {
    final String key, orig;
    final ComponentName cn;
    final UserHandle user;
    String label, low;
    /** Paused by Digital Wellbeing or an admin: shown dim, still launchable. */
    final boolean dim;

    /** An app of the main profile, from PackageManager. */
    App(ResolveInfo ri, String orig) {
        this.orig = orig;
        user = null;
        dim = (ri.activityInfo.applicationInfo.flags & android.content.pm.ApplicationInfo.FLAG_SUSPENDED) != 0;
        cn = new ComponentName(ri.activityInfo.packageName, ri.activityInfo.name);
        key = cn.getPackageName() + "/" + cn.getClassName();
    }

    /** An app of a work profile, from LauncherApps. */
    App(LauncherActivityInfo i, UserHandle u, long serial, String orig) {
        user = u;
        dim = (i.getApplicationInfo().flags & android.content.pm.ApplicationInfo.FLAG_SUSPENDED) != 0;
        this.orig = orig;
        cn = i.getComponentName();
        key = cn.getPackageName() + "/" + cn.getClassName() + "@" + serial;
    }

    /** Component key as icon packs write it. */
    String comp() { return cn.getPackageName() + "/" + cn.getClassName(); }

    char letter() {
        char c = label.isEmpty() ? '#' : Character.toUpperCase(label.charAt(0));
        return c >= 'A' && c <= 'Z' ? c : '#';
    }
}
