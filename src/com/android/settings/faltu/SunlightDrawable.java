/*
 * Copyright (C) 2026 FALTU OS
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.faltu;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/** The light that falls on the page through a window, like on the wallpaper. */
final class SunlightDrawable extends Drawable {
    /** The start and the width of each stripe, on a page that is 1080 wide. */
    private static final int[] STRIPES = {60, 50, 430, 210, 700, 70, 930, 150};
    private static final int SOFTNESS = 14;

    private final Paint mPaint = new Paint(Paint.DITHER_FLAG);
    private final int mPage;
    private final int mLight;

    SunlightDrawable(Context context) {
        FaltuPalette palette = FaltuPalette.of(context);
        mPage = palette.page;
        mLight = palette.pick(0x8CFF9A4A, 0x62432AC8);
    }

    @Override
    public void draw(Canvas canvas) {
        canvas.drawColor(mPage);
        float unit = Math.min(getBounds().width(), getBounds().height()) / 1080f;
        if (unit <= 0) return;
        float bottom = 1000 * unit;
        mPaint.setColor(0xFF000000);
        Shader light = new LinearGradient(0, 200 * unit, 0, bottom, mLight, mLight & 0x00FFFFFF,
                Shader.TileMode.CLAMP);
        for (int i = 0; i < STRIPES.length; i += 2) {
            float start = (STRIPES[i] - SOFTNESS) * unit;
            float end = (STRIPES[i] + STRIPES[i + 1] + SOFTNESS) * unit;
            float edge = 2 * SOFTNESS * unit / (end - start);
            Shader edges = new LinearGradient(start, 0, end, 0,
                    new int[] {0, 0xFF000000, 0xFF000000, 0}, new float[] {0, edge, 1 - edge, 1},
                    Shader.TileMode.CLAMP);
            mPaint.setShader(new ComposeShader(edges, light, PorterDuff.Mode.SRC_IN));
            canvas.drawRect(start, 0, end, bottom, mPaint);
        }
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(ColorFilter colorFilter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
