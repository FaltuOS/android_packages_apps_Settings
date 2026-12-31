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
import android.graphics.Path;
import android.graphics.RectF;

/** Drawings used by more than one tile. */
final class FaltuShapes {
    private static final int[] CABINS = {
            FaltuPalette.ORANGE, FaltuPalette.PURPLE, 0xFFFF9A5C, 0xFF8E63FF};
    private static final int CABIN_COUNT = 8;

    private FaltuShapes() {}

    /** Draws a ferris wheel that is turned by {@code turn} radians. */
    static void wheel(Canvas canvas, Paint paint, Path path, float x, float y, float radius,
            float turn, int color) {
        float scale = radius / 142f;
        paint.setShader(null);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(12 * scale);
        canvas.drawLine(x, y, x - radius * .62f, y + radius * 1.42f, paint);
        canvas.drawLine(x, y, x + radius * .62f, y + radius * 1.42f, paint);
        paint.setStrokeWidth(9 * scale);
        canvas.drawCircle(x, y, radius, paint);
        paint.setStrokeWidth(5 * scale);
        canvas.drawCircle(x, y, radius * .62f, paint);
        for (int i = 0; i < CABIN_COUNT; i++) {
            double angle = turn + i * 2 * Math.PI / CABIN_COUNT;
            canvas.drawLine(x, y, x + radius * (float) Math.cos(angle),
                    y + radius * (float) Math.sin(angle), paint);
        }
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < CABIN_COUNT; i++) {
            double angle = turn + i * 2 * Math.PI / CABIN_COUNT;
            float cx = x + radius * (float) Math.cos(angle);
            float cy = y + radius * (float) Math.sin(angle);
            path.reset();
            path.addRoundRect(new RectF(cx - 28 * scale, cy + 8 * scale, cx + 28 * scale,
                    cy + 50 * scale), new float[] {0, 0, 0, 0, 28 * scale, 28 * scale,
                    28 * scale, 28 * scale}, Path.Direction.CW);
            paint.setColor(CABINS[i % CABINS.length]);
            canvas.drawPath(path, paint);
            paint.setColor(color);
            canvas.drawCircle(cx, cy, 9 * scale, paint);
        }
        paint.setColor(CABINS[0]);
        canvas.drawCircle(x, y, 20 * scale, paint);
    }

    /** Draws broken rings around a point, like a fingerprint. */
    static void fingerprint(Canvas canvas, Paint paint, RectF rect, float x, float y, int color) {
        paint.setShader(null);
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setStrokeWidth(13);
        for (int radius = 26; radius <= 194; radius += 28) {
            rect.set(x - radius, y - radius, x + radius, y + radius);
            float start = radius * 3;
            for (float at = 0; at < 330; at += 155) {
                canvas.drawArc(rect, start + at, 126, false, paint);
            }
        }
    }

    /** Adds a circle with a wavy edge to the path. */
    static void scallop(Path path, float x, float y, float radius, int waves, float depth) {
        int steps = 180;
        for (int i = 0; i < steps; i++) {
            double angle = i * 2 * Math.PI / steps;
            double r = radius - depth + depth * Math.cos(waves * angle);
            float px = x + (float) (r * Math.cos(angle));
            float py = y + (float) (r * Math.sin(angle));
            if (i == 0) {
                path.moveTo(px, py);
            } else {
                path.lineTo(px, py);
            }
        }
        path.close();
    }
}
