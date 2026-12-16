// Sukkiri
// Copyright (C) 2026 Nevil Krishna K
// SPDX-License-Identifier: GPL-3.0-or-later
//
// This file is part of Sukkiri. Sukkiri is free software: you can redistribute it and/or modify
// it under the terms of the GNU General Public License as published by the Free Software
// Foundation, either version 3 of the License, or (at your option) any later version. It is
// distributed WITHOUT ANY WARRANTY. See the LICENSE file or <https://www.gnu.org/licenses/>.
package app.sukkiri;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.CancellationSignal;

final class Lock {
    static boolean secure(Context c) {
        KeyguardManager km = (KeyguardManager) c.getSystemService(Context.KEYGUARD_SERVICE);
        return Build.VERSION.SDK_INT >= 23 ? km.isDeviceSecure() : km.isKeyguardSecure();
    }

    /** Runs ok after the user unlocks, or at once when no lock is set or the option is off. */
    static void auth(MainActivity a, Runnable ok) {
        KeyguardManager km = (KeyguardManager) a.getSystemService(Context.KEYGUARD_SERVICE);
        if (!Prefs.b(Prefs.BIO, true) || !secure(a)) { ok.run(); return; }
        if (Build.VERSION.SDK_INT >= 29) {
            BiometricPrompt.Builder b = new BiometricPrompt.Builder(a).setTitle(a.getString(R.string.unlock_title));
            if (Build.VERSION.SDK_INT >= 30) b.setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK | BiometricManager.Authenticators.DEVICE_CREDENTIAL);
            else b.setDeviceCredentialAllowed(true);
            BiometricPrompt bp = b.build();
            bp.authenticate(new CancellationSignal(), a.getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
                @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { ok.run(); }
            });
        } else {
            Intent i = km.createConfirmDeviceCredentialIntent(a.getString(R.string.unlock_title), null);
            if (i == null) { ok.run(); return; }
            a.authOk = ok;
            a.startActivityForResult(i, 8);
        }
    }
}
