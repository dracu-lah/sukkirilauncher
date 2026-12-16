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

final class Bar extends View {
    float v;
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final RectF r = new RectF();

    final int fill;

    @SuppressWarnings("deprecation")
    Bar(Context c) { super(c); fill = c.getResources().getColor(R.color.bar_fill); }

    void set(float f) {
        boolean same = Math.round(getWidth() * f) == Math.round(getWidth() * v) && getWidth() > 0;
        v = f;
        if (!same) invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), rad = UI.dp(UI.R_BAR);
        r.set(0, 0, w, h);
        p.setColor(Pal.track);
        c.drawRoundRect(r, rad, rad, p);
        r.set(0, 0, w * v, h);
        p.setColor((fill >>> 24) == 0 ? Pal.fg : fill);
        c.drawRoundRect(r, rad, rad, p);
    }
}
