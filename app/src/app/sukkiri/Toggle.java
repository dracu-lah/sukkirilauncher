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
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

final class Toggle extends View {
    boolean on;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF r = new RectF();

    Toggle(Context c, boolean on) { super(c); this.on = on; }

    @Override protected void onMeasure(int w, int h) { setMeasuredDimension(UI.dp(UI.SWITCH_W), UI.dp(UI.SWITCH_H)); }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        r.set(0, 0, w, h);
        p.setColor(on ? Pal.fg : Pal.track);
        c.drawRoundRect(r, h / 2, h / 2, p);
        p.setColor(on ? Pal.bg : Pal.dim);
        float rad = h / 2 - UI.dp(3);
        c.drawCircle(on ? w - h / 2 : h / 2, h / 2, rad, p);
    }
}
