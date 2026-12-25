// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.provider.Settings;
import android.view.View;

/** One Runnable class for the many tiny actions (menus, settings rows): the int picks the case. */
final class Act implements Runnable, View.OnClickListener {
    final int k;
    final MainActivity a;
    final Object x;

    Act(int k, MainActivity a, Object x) {
        this.k = k;
        this.a = a;
        this.x = x;
    }

    Act(int k, MainActivity a) {
        this(k, a, null);
    }

    @Override public void onClick(View v) {
        run();
    }

    @Override public void run() {
        switch (k) {
            case 0: a.pager.set(true, true); break;
            case 1: Sys.shade(a, false); break;
            case 2: Sys.lock(a, false); break;
            case 3: a.push(new SettingsScreen(a)); break;
            case 4: a.push(new SetupScreen(a)); break;
            case 5: Lock.auth(a, new Act(6, a)); break;
            case 6: a.push(new ManageScreen(a, ManageScreen.HIDDEN)); break;
            case 7: a.push(new ThemeScreen(a)); break;
            case 8: a.push(new PackScreen(a)); break;
            case 9: a.push(new ManageScreen(a, ManageScreen.HOME)); break;
            case 10: a.push(new ManageScreen(a, ManageScreen.RENAMED)); break;
            case 11: Sys.open(a, Settings.ACTION_SETTINGS); break;
            case 12: Sys.askHome(a); break;
            case 13: a.appsPlace(); break;
            case 14: a.appsReload(); break;
            case 15: a.home.applyPrefs(); break;
            case 16: a.rename((App) x, null); break;
            case 17: a.hide((App) x); break;
            case 18: Sys.appInfo(a, (App) x); break;
            case 19: a.back(); break;
            case 20: a.home.openClock(); break;
            case 21: Sys.open(a, Settings.ACTION_USAGE_ACCESS_SETTINGS); break;
            case 22: Sys.needA11y(a, false); break;
            case 23: Sys.needAdmin(a, false); break;
            case 24: Prefs.put(Prefs.NO_LOCK, true); break;
            case 25: Sys.open(a, Settings.ACTION_ACCESSIBILITY_SETTINGS); break;
            case 26: Sys.askAdmin(a); break;
            case 27: a.home.menu(null); break;
            case 28: MainActivity.reopen = "settings"; a.recreate(); break;
            case 29: a.appsReload(); a.home.rebuildList(); break;
            case 30: a.root.removeView((View) x); break;
            case 31: ((View) x).setLayerType(View.LAYER_TYPE_NONE, null); break;
            case 32: Crash.clear(); break;
            case 33: Apps.resetIcons(); a.appsReload(); a.home.rebuildList(); break;
            case 34: a.paint(); break;
            default: break;
        }
    }
}
