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
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

/** Small drawings of the looks. */
final class LookPreview {
    private static final int NIGHT = 0xFF0E0920;
    private static final int CARD = 0xFF33265C;

    private LookPreview() {}

    static void draw(Canvas canvas, Paint paint, RectF rect, int look, float width, float height,
            float radius) {
        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);
        box(canvas, paint, rect, 0, 0, width, height, radius, NIGHT);
        float unit = width / 100;
        canvas.save();
        canvas.scale(unit, unit);
        float bottom = height / unit;
        if (look == FaltuLook.CLASSIC) {
            box(canvas, paint, rect, 9, 9, 62, 17, 4, CARD);
            float y = 25;
            for (int i = 0; y + 14 <= bottom - 4; i++) {
                box(canvas, paint, rect, 9, y, 91, y + 14, 4, CARD);
                paint.setColor(FaltuPalette.ORANGE);
                canvas.drawCircle(18, y + 7, 3.4f, paint);
                box(canvas, paint, rect, 27, y + 5.2f, i % 2 == 0 ? 66 : 56, y + 8.8f, 1.8f,
                        FaltuPalette.LILAC);
                y += i % 3 == 1 ? 20 : 16;
            }
        } else {
            box(canvas, paint, rect, 9, 9, 48, 17, 4, 0xFFFFFFFF);
            box(canvas, paint, rect, 9, 25, 48, 74, 6, FaltuPalette.PURPLE);
            box(canvas, paint, rect, 51, 25, 91, 48, 6, FaltuPalette.ORANGE);
            box(canvas, paint, rect, 51, 51, 91, 74, 6, FaltuPalette.CREAM);
            if (bottom > 98) {
                box(canvas, paint, rect, 9, 78, 91, 90, 6, CARD);
                box(canvas, paint, rect, 9, 78, 62, 90, 6, FaltuPalette.ORANGE);
                box(canvas, paint, rect, 9, 94, 34, 130, 12, FaltuPalette.ORANGE_DEEP);
                box(canvas, paint, rect, 38, 94, 91, 130, 6, FaltuPalette.CREAM);
            }
            if (bottom > 140) {
                paint.setColor(CARD);
                canvas.drawCircle(21.5f, 146, 12.5f, paint);
                box(canvas, paint, rect, 38, 134, 62, 158, 7, FaltuPalette.PURPLE);
                paint.setColor(FaltuPalette.ORANGE);
                canvas.drawCircle(78.5f, 146, 12.5f, paint);
            }
        }
        canvas.restore();
    }

    private static void box(Canvas canvas, Paint paint, RectF rect, float left, float top,
            float right, float bottom, float radius, int color) {
        paint.setColor(color);
        rect.set(left, top, right, bottom);
        canvas.drawRoundRect(rect, radius, radius, paint);
    }
}
