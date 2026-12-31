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
import android.graphics.Path;
import android.graphics.Typeface;

import com.android.settings.R;

/** The tiles of the page about the phone. */
final class AboutTiles {
    static final float TILT = -1.6f;
    static final int BILL_WIDTH = 1000;
    static final int BILL_HEIGHT = 1230;
    /** The part of the bill with the barcode, which can be tapped. */
    static final int BARCODE_TOP = 900;
    static final int BARCODE_HEIGHT = 260;

    private AboutTiles() {}

    /** The phone as a bill, lying in the light of the wallpaper. */
    static final class Bill extends FaltuTile {
        private static final float LEFT = 70;
        private static final float RIGHT = 930;
        private static final float PAPER_TOP = 72;
        private static final float PAPER_BOTTOM = 1146;
        private static final float TEXT_LEFT = LEFT + 40;
        private static final float TEXT_RIGHT = RIGHT - 40;
        private static final int TEETH = 30;

        private final int mDark;
        private final int mMiddle;
        private final int mShadow;
        private final Path mPaper = new Path();
        private String[] mLines = {};
        private String mBuild = "";

        Bill(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.ORANGE, 0xFF4A1BB8), FaltuPalette.INK,
                    FaltuPalette.INK_DIM);
            mDark = palette.pick(FaltuPalette.ORANGE_DEEP, 0xFF1D0F86);
            mMiddle = palette.pick(0xFFE2561F, 0xFF33149C);
            mShadow = palette.pick(0x558A2804, 0x880C063C);
            setFocusable(false);
        }

        /** Each line is a name followed by its value. */
        void setLines(String build, String... lines) {
            mLines = lines;
            mBuild = build;
            StringBuilder description = new StringBuilder("FALTU OS");
            for (int i = 0; i + 1 < lines.length; i += 2) {
                description.append(", ").append(lines[i]).append(' ').append(lines[i + 1]);
            }
            setLabel(description, "");
            invalidate();
        }

        private void stripe(Canvas canvas, float x, float width, int color) {
            fill((color & 0x00FFFFFF) | 0x30000000);
            canvas.drawRect(x - 6, 0, x + width + 6, h(), mPaint);
            fill(color);
            canvas.drawRect(x, 0, x + width, h(), mPaint);
        }

        private void buildPaper() {
            float tooth = (RIGHT - LEFT) / TEETH;
            mPaper.reset();
            mPaper.moveTo(LEFT, PAPER_TOP);
            for (int i = 0; i < TEETH; i++) {
                mPaper.lineTo(LEFT + (i + .5f) * tooth, PAPER_TOP - 26);
                mPaper.lineTo(LEFT + (i + 1) * tooth, PAPER_TOP);
            }
            mPaper.lineTo(RIGHT, PAPER_BOTTOM);
            for (int i = TEETH - 1; i >= 0; i--) {
                mPaper.lineTo(LEFT + (i + .5f) * tooth, PAPER_BOTTOM + 26);
                mPaper.lineTo(LEFT + i * tooth, PAPER_BOTTOM);
            }
            mPaper.close();
        }

        private void dashes(Canvas canvas, float y) {
            fill(0x55221E20);
            for (float x = TEXT_LEFT; x < TEXT_RIGHT; x += 17) {
                canvas.drawRect(x, y, Math.min(x + 10, TEXT_RIGHT), y + 5, mPaint);
            }
        }

        /** Doesn't mean anything, but every build gets its own. */
        private void barcode(Canvas canvas, float top, float bottom) {
            fill(mColor);
            long seed = mBuild.hashCode() & 0xFFFFFFFFL;
            float x = TEXT_LEFT;
            while (true) {
                seed = (seed * 1103515245L + 12345) & 0x7FFFFFFFL;
                float width = 4 + (seed >> 16) % 3 * 3;
                if (x + width > TEXT_RIGHT) break;
                canvas.drawRect(x, top, x + width, bottom, mPaint);
                x += width + 5 + (seed >> 20) % 3 * 3;
            }
        }

        /** The names stay at the start, also where the page is mirrored. */
        private void line(Canvas canvas, String name, String value, float size, int nameColor,
                float y) {
            Typeface mono = FaltuFonts.mono(getContext());
            int start = isRtl() ? 1 : -1;
            text(canvas, name, mono, size, nameColor, TEXT_LEFT, TEXT_LEFT + 330, y, start);
            text(canvas, value, mono, size, mColor, TEXT_LEFT + 340, TEXT_RIGHT, y, -start);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            stripe(canvas, 80, 34, mMiddle);
            stripe(canvas, 455, 110, mDark);
            stripe(canvas, 655, 56, mMiddle);

            canvas.save();
            canvas.rotate(TILT, w() / 2, h() / 2);
            buildPaper();
            canvas.save();
            canvas.translate(18, 24);
            fill(mShadow);
            canvas.drawPath(mPaper, mPaint);
            canvas.restore();
            fill(FaltuPalette.CREAM);
            canvas.drawPath(mPaper, mPaint);

            Typeface mono = FaltuFonts.mono(getContext());
            text(canvas, "FALTU OS", FaltuFonts.display(getContext()), 84, mColor, TEXT_LEFT,
                    TEXT_RIGHT, 178, 0);
            text(canvas, "Naam Faltu, kaam nahi.", mono, 32, mColor, TEXT_LEFT, TEXT_RIGHT, 238,
                    0);
            dashes(canvas, 274);
            float y = 344;
            for (int i = 0; i + 1 < mLines.length; i += 2) {
                line(canvas, mLines[i], mLines[i + 1], 36, mColorDim, y);
                y += 67;
            }
            dashes(canvas, 780);
            line(canvas, "TOTAL", "CHALU HAI", 46, mColor, 854);
            barcode(canvas, 906, 1020);
            text(canvas, mBuild, mono, 27, mColorDim, TEXT_LEFT, TEXT_RIGHT, 1064, 0);
            text(canvas, getContext().getString(R.string.faltu_about_tap), mono, 27, mColorDim,
                    TEXT_LEFT, TEXT_RIGHT, 1104, 0);
            canvas.restore();
        }
    }

    /** Makes the barcode below it work like the build number. */
    static final class Barcode extends FaltuTile {
        Barcode(Context context) {
            super(context, 0, FaltuPalette.INK, FaltuPalette.INK_DIM);
            mRadius = 20;
        }

        @Override
        protected void drawableStateChanged() {
            super.drawableStateChanged();
            invalidate();
        }

        @Override
        protected void drawContent(Canvas canvas) {
            if (isPressed()) canvas.drawColor(0x18221E20);
        }
    }

    /** The name of the ROM on top of the classic list. */
    static final class Card extends FaltuTile {
        private final Path mPath = new Path();

        Card(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.ORANGE, FaltuPalette.PURPLE),
                    palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE),
                    palette.pick(FaltuPalette.ON_ORANGE_DIM, FaltuPalette.ON_PURPLE_DIM));
            setFocusable(false);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float x = isRtl() ? 170 : w() - 170;
            fill(FaltuPalette.CREAM);
            canvas.drawCircle(x, 145, 122, mPaint);
            FaltuShapes.wheel(canvas, mPaint, mPath, x, 132, 76, .2f, FaltuPalette.INK);
            float left = isRtl() ? 330 : 48;
            float right = isRtl() ? w() - 48 : w() - 330;
            text(canvas, mTitle, FaltuFonts.display(getContext()), 80, mColor, left, right, 132,
                    -1);
            text(canvas, mSummary, FaltuFonts.regular(), 38, mColorDim, left, right, h() - 56, -1);
        }
    }
}
