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
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.view.accessibility.AccessibilityNodeInfo;

import com.android.settings.R;

import java.text.NumberFormat;

/** The tiles of the Zinda home page. Each one draws the state of what it opens. */
final class ZindaTiles {
    private ZindaTiles() {}

    static String percent(float value) {
        return NumberFormat.getPercentInstance().format(value);
    }

    /** The name of the ROM at the top of the page. */
    static final class Name extends FaltuTile {
        Name(Context context, FaltuPalette palette) {
            super(context, 0, palette.text, palette.textDim);
            setFocusable(false);
            mRadius = 0;
            setLabel("FALTU", "");
            setAccessibilityHeading(true);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            text(canvas, mTitle, FaltuFonts.display(getContext()), 92, mColor, 0, w(), 88, -1);
        }
    }

    /** A square button with only an icon. */
    static final class IconButton extends FaltuTile {
        private final Drawable mIcon;

        IconButton(Context context, FaltuPalette palette, int icon, CharSequence label) {
            super(context, palette.card, palette.text, palette.textDim);
            mIcon = drawable(icon);
            mRadius = 40;
            setLabel(label, "");
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float size = 56;
            icon(canvas, mIcon, mColor, (w() - size) / 2, (h() - size) / 2, size);
        }
    }

    /** Filled with water up to the battery level. */
    static final class Battery extends FaltuTile {
        private final Path mWave = new Path();
        private int mLevel = -1;
        private boolean mCharging;
        private final int mWaveBack;
        private final int mWaveFront;

        Battery(Context context, FaltuPalette palette) {
            super(context, palette.pick(0xFFFFB98A, 0xFF2B1566),
                    palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE),
                    palette.pick(FaltuPalette.ON_ORANGE_DIM, FaltuPalette.LILAC));
            mWaveBack = palette.pick(0xFFFF9A5C, 0xFF7A45F5);
            mWaveFront = palette.pick(FaltuPalette.ORANGE, FaltuPalette.PURPLE);
        }

        void setBattery(int level, boolean charging) {
            if (mLevel == level && mCharging == charging) return;
            mLevel = level;
            mCharging = charging;
            invalidate();
        }

        private void wave(Canvas canvas, float top, float height, float phase, int color) {
            mWave.reset();
            mWave.moveTo(0, h());
            for (float x = 0; x <= w() + 8; x += 8) {
                mWave.lineTo(x, top + height * (float) Math.sin(x / 78 + phase));
            }
            mWave.lineTo(w() + 8, h());
            mWave.close();
            fill(color);
            canvas.drawPath(mWave, mPaint);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            if (mLevel >= 0) {
                float top = 60 + (h() - 60) * (100 - mLevel) / 100f;
                wave(canvas, top, 20, 0, mWaveBack);
                wave(canvas, top + 24, 24, 1.9f, mWaveFront);
                String number = NumberFormat.getIntegerInstance().format(mLevel);
                text(canvas, number, FaltuFonts.display(getContext()), mLevel == 100 ? 158 : 230,
                        mColor, 36, w() - 30, 410, -1);
            }
            if (mCharging) {
                float x = isRtl() ? 40 : w() - 120;
                float y = 48;
                mWave.reset();
                mWave.moveTo(x + 48, y);
                mWave.lineTo(x + 6, y + 50);
                mWave.lineTo(x + 34, y + 50);
                mWave.lineTo(x + 24, y + 92);
                mWave.lineTo(x + 70, y + 36);
                mWave.lineTo(x + 40, y + 36);
                mWave.close();
                fill(mColor);
                canvas.drawPath(mWave, mPaint);
            }
            label(canvas, 48, 44, w() - 40);
        }
    }

    /** Radio waves around an antenna. */
    static final class Network extends FaltuTile {
        private final int mWave;
        private final int mFarWave;

        Network(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.PURPLE, FaltuPalette.ORANGE),
                    palette.pick(FaltuPalette.WHITE, FaltuPalette.ON_ORANGE),
                    palette.pick(FaltuPalette.ON_PURPLE_DIM, FaltuPalette.ON_ORANGE_DIM));
            mWave = palette.pick(FaltuPalette.LILAC, FaltuPalette.ON_ORANGE);
            mFarWave = palette.pick(0xFF7A45F5, 0xFFD9531F);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float x = isRtl() ? 70 : w() - 70;
            for (int i = 1; i <= 6; i++) {
                stroke(i < 5 ? mWave : mFarWave, 26);
                canvas.drawCircle(x, 76, 70 * i, mPaint);
            }
            fill(mWave);
            canvas.drawCircle(x, 76, 26, mPaint);
            mPaint.setShader(new LinearGradient(0, 140, 0, 190, mBackground & 0x00FFFFFF,
                    mBackground, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 140, w(), h(), mPaint);
            mPaint.setShader(null);
            label(canvas, 46, 40, w() - 30);
        }
    }

    /** A sound wave that is inked up to the volume. */
    static final class Sound extends FaltuTile {
        private static final int[] BARS = {48, 88, 136, 77, 160, 112, 181, 96, 144, 67, 120, 51};
        private final int mLoud;
        private final int mQuiet;
        private float mVolume;

        Sound(Context context, FaltuPalette palette) {
            super(context, palette.pick(palette.card, 0xFF241848), palette.text, palette.textDim);
            mLoud = palette.pick(FaltuPalette.ORANGE_DEEP, FaltuPalette.LILAC);
            mQuiet = palette.pick(0xFFF3D9BC, 0xFF43327A);
        }

        void setVolume(float volume) {
            if (mVolume == volume) return;
            mVolume = volume;
            invalidate();
        }

        @Override
        protected void drawContent(Canvas canvas) {
            for (int i = 0; i < BARS.length; i++) {
                int bar = isRtl() ? BARS.length - 1 - i : i;
                fill(bar < Math.round(mVolume * BARS.length) ? mLoud : mQuiet);
                float x = (w() - 405) / 2 + i * 35;
                mRect.set(x, 122 - BARS[bar] / 2f, x + 20, 122 + BARS[bar] / 2f);
                canvas.drawRoundRect(mRect, 10, 10, mPaint);
            }
            String value = percent(mVolume);
            text(canvas, value, FaltuFonts.regular(), 33, mColorDim, isRtl() ? 40 : w() - 160,
                    isRtl() ? 160 : w() - 40, h() - 36, 1);
            text(canvas, mTitle, FaltuFonts.bold(), 46, mColor, isRtl() ? 170 : 40,
                    w() - (isRtl() ? 40 : 170), h() - 36, -1);
        }
    }

    /** Drag to change the brightness, tap to open the display page. */
    static final class Display extends FaltuTile {
        interface Listener {
            void onBrightness(float value);
        }

        private final Listener mListener;
        private final Drawable mIcon;
        private final int mTouchSlop;
        private final int[] mColors;
        private float mValue = 0.5f;
        private float mDownX;
        private float mDownY;
        private float mDownValue;
        private boolean mDragging;
        private boolean mAdjustable = true;

        Display(Context context, FaltuPalette palette, Listener listener) {
            super(context, palette.card, palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE),
                    palette.textDim);
            mColors = new int[] {palette.pick(FaltuPalette.ORANGE, 0xFF2B1566),
                    palette.pick(0xFFFFA04F, FaltuPalette.PURPLE),
                    palette.pick(0xFFFFD27A, 0xFF9B72FF)};
            mListener = listener;
            mIcon = drawable(R.drawable.ic_settings_display_filled);
            mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
            mRadius = 85;
        }

        /** Without this, the tile only shows the brightness. */
        void setAdjustable(boolean adjustable) {
            mAdjustable = adjustable;
        }

        boolean isDragging() {
            return mDragging;
        }

        void setBrightness(float value) {
            float clamped = Math.max(0f, Math.min(1f, value));
            if (mValue == clamped) return;
            mValue = clamped;
            invalidate();
        }

        @Override
        protected void drawContent(Canvas canvas) {
            boolean rtl = isRtl();
            // The title stays on the colored part, so that part never gets shorter than it.
            float end = 470 + (w() - 470 - 30) * mValue;
            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setShader(new LinearGradient(rtl ? w() : 0, 0, rtl ? w() - end : end, 0,
                    mColors, new float[] {0, .6f, 1}, Shader.TileMode.CLAMP));
            canvas.drawRect(rtl ? w() - end : 0, 0, rtl ? w() : end, h(), mPaint);
            fill(FaltuPalette.WHITE);
            float handle = rtl ? w() - end : end;
            mRect.set(handle - 20, 40, handle - 6, h() - 40);
            canvas.drawRoundRect(mRect, 7, 7, mPaint);
            icon(canvas, mIcon, mColor, rtl ? w() - 112 : 44, (h() - 68) / 2, 68);
            text(canvas, mTitle, FaltuFonts.bold(), 48, mColor, rtl ? w() - 440 : 136,
                    rtl ? w() - 136 : 440, h() / 2 + 17, -1);
            if (mValue < .75f) {
                text(canvas, percent(mValue), FaltuFonts.regular(), 38, mColorDim,
                        rtl ? 40 : w() - 160, rtl ? 160 : w() - 40, h() / 2 + 14, 1);
            }
        }

        @SuppressLint("ClickableViewAccessibility") // Taps are still handled by View.
        @Override
        public boolean onTouchEvent(MotionEvent event) {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    mDownX = event.getX();
                    mDownY = event.getY();
                    mDownValue = mValue;
                    mDragging = false;
                    break;
                case MotionEvent.ACTION_MOVE:
                    float dx = Math.abs(event.getX() - mDownX);
                    float dy = Math.abs(event.getY() - mDownY);
                    if (!mDragging && mAdjustable && dx > mTouchSlop && dx > dy) {
                        mDragging = true;
                        getParent().requestDisallowInterceptTouchEvent(true);
                        // The page must not open once the finger is lifted.
                        MotionEvent cancel = MotionEvent.obtain(event);
                        cancel.setAction(MotionEvent.ACTION_CANCEL);
                        super.onTouchEvent(cancel);
                        cancel.recycle();
                    }
                    if (mDragging) {
                        drag(event.getX());
                        return true;
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (mDragging) {
                        mDragging = false;
                        mListener.onBrightness(mValue);
                        return true;
                    }
                    break;
            }
            return super.onTouchEvent(event);
        }

        private void drag(float touchX) {
            // Moves along with the finger, wherever it was put down.
            float moved = (touchX - mDownX) / unit() / (w() - 470 - 30);
            int before = Math.round(mValue * 100);
            setBrightness(mDownValue + (isRtl() ? -moved : moved));
            if (Math.round(mValue * 100) != before) mListener.onBrightness(mValue);
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            if (!mAdjustable) return;
            info.setClassName("android.widget.SeekBar");
            info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                    AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_PERCENT, 0, 100, mValue * 100));
            if (mValue < 1) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_FORWARD);
            }
            if (mValue > 0) {
                info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_SCROLL_BACKWARD);
            }
        }

        @Override
        public boolean performAccessibilityAction(int action, Bundle arguments) {
            float step = 0;
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_FORWARD) step = .1f;
            if (action == AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD) step = -.1f;
            if (step == 0 || !mAdjustable) {
                return super.performAccessibilityAction(action, arguments);
            }
            setBrightness(mValue + step);
            mListener.onBrightness(mValue);
            return true;
        }
    }

    /** Shows the current wallpaper in an arch. */
    static final class Wallpaper extends FaltuTile {
        private final Rect mSource = new Rect();
        private Bitmap mBitmap;

        Wallpaper(Context context) {
            super(context, FaltuPalette.ORANGE, FaltuPalette.WHITE, FaltuPalette.WHITE);
        }

        void setBitmap(Bitmap bitmap) {
            mBitmap = bitmap;
            // Would shine through at the rounded edge.
            mBackground = 0xFF1D1436;
            invalidate();
        }

        @Override
        protected void buildShape(Path path) {
            float round = w() / 2;
            mRect.set(0, 0, w(), h());
            path.addRoundRect(mRect, new float[] {round, round, round, round, 60, 60, 60, 60},
                    Path.Direction.CW);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            if (mBitmap != null) {
                float scale = Math.max(w() / mBitmap.getWidth(), h() / mBitmap.getHeight());
                int width = Math.round(w() / scale);
                int height = Math.round(h() / scale);
                int left = (mBitmap.getWidth() - width) / 2;
                // The upper part of a wallpaper is what stays visible behind the icons.
                int top = Math.round((mBitmap.getHeight() - height) * .1f);
                mSource.set(left, top, left + width, top + height);
                mRect.set(0, 0, w(), h());
                fill(FaltuPalette.WHITE);
                canvas.drawBitmap(mBitmap, mSource, mRect, mPaint);
            }
            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setShader(new LinearGradient(0, h() - 170, 0, h(), 0x00000000, 0xB0000000,
                    Shader.TileMode.CLAMP));
            canvas.drawRect(0, h() - 170, w(), h(), mPaint);
            mPaint.setShader(null);
            text(canvas, mTitle, FaltuFonts.bold(), 40, mColor, 24, w() - 24, h() - 34, 0);
        }
    }

    /** A ferris wheel. */
    static final class Playground extends FaltuTile {
        // Where the stars are, and how big.
        private static final float[] STARS = {190, 170, 4, 250, 230, 3, 150, 290, 3, 40, 320, 4,
                280, 330, 4, 600, 60, 4, 330, 60, 3, 210, 250, 2, 610, 380, 3, 110, 370, 2};
        private static final float TURN = .2f;

        private final Path mPath = new Path();
        private final FaltuPalette mPalette;

        Playground(Context context, FaltuPalette palette) {
            super(context, palette.pick(0xFFFFC36B, 0xFF1A1140),
                    palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.CREAM),
                    palette.pick(FaltuPalette.ON_ORANGE_DIM, FaltuPalette.LILAC));
            mPalette = palette;
        }

        private void drawSun(Canvas canvas, float x) {
            fill(0xFFFFD893);
            canvas.drawCircle(x, 206, 230, mPaint);
            fill(0xFFFFE9BD);
            canvas.drawCircle(x, 206, 170, mPaint);
        }

        private void drawNight(Canvas canvas, float x) {
            float moon = isRtl() ? w() - 80 : 80;
            fill(FaltuPalette.CREAM);
            canvas.drawCircle(moon, 200, 42, mPaint);
            fill(mBackground);
            canvas.drawCircle(moon + 18, 188, 38, mPaint);
            fill(FaltuPalette.LILAC);
            for (int i = 0; i < STARS.length; i += 3) {
                canvas.drawCircle(isRtl() ? w() - STARS[i] : STARS[i], STARS[i + 1], STARS[i + 2],
                        mPaint);
            }
            // The light around the cabins.
            fill(0x10FFC36B);
            for (int i = 0; i < 8; i++) {
                double angle = TURN + i * Math.PI / 4;
                for (int size = 14; size <= 70; size += 14) {
                    canvas.drawCircle(x + 142 * (float) Math.cos(angle),
                            234 + 142 * (float) Math.sin(angle), size, mPaint);
                }
            }
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float x = isRtl() ? 190 : w() - 190;
            if (mPalette.isNight()) {
                drawNight(canvas, x);
            } else {
                drawSun(canvas, x);
            }
            FaltuShapes.wheel(canvas, mPaint, mPath, x, 206, 142, TURN,
                    mPalette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.LILAC));
            float left = isRtl() ? 330 : 44;
            float right = isRtl() ? w() - 44 : w() - 330;
            text(canvas, mSummary, FaltuFonts.regular(), 32, mColorDim, left, right, h() - 38, -1);
            text(canvas, mTitle, FaltuFonts.bold(), 47, mColor, left, right, 92, -1);
        }
    }

    /** A ring that shows how full the storage is. */
    static final class Storage extends FaltuTile {
        private final int mTrack;
        private final int mFill;
        private float mUsed;
        private String mFree = "";

        Storage(Context context, FaltuPalette palette) {
            super(context, palette.card, palette.text, palette.textDim);
            mTrack = palette.track;
            mFill = palette.icon;
        }

        void setStorage(float used, String free) {
            mUsed = used;
            mFree = free;
            invalidate();
        }

        @Override
        protected void buildShape(Path path) {
            path.addCircle(w() / 2, h() / 2, w() / 2, Path.Direction.CW);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float radius = w() / 2 - 39;
            stroke(mTrack, 28);
            canvas.drawCircle(w() / 2, h() / 2, radius, mPaint);
            stroke(mFill, 28);
            mRect.set(w() / 2 - radius, h() / 2 - radius, w() / 2 + radius, h() / 2 + radius);
            canvas.drawArc(mRect, -90, 360 * mUsed, false, mPaint);
            text(canvas, mFree, FaltuFonts.bold(), 50, mColor, 66, w() - 66, h() / 2 + 6, 0);
            text(canvas, mTitle, FaltuFonts.regular(), 30, mColorDim, 74, w() - 74, h() / 2 + 52,
                    0);
        }
    }

    /** A launcher full of apps. */
    static final class Apps extends FaltuTile {
        private static final int[] DAY = {
                FaltuPalette.ON_ORANGE, 0xFFFFE3C4, FaltuPalette.PURPLE, 0xFFFFE3C4,
                FaltuPalette.PURPLE, 0xFFFFC36B, 0xFFFFC36B, FaltuPalette.ON_ORANGE,
                0xFFFFE3C4};
        private static final int[] NIGHT = {
                FaltuPalette.ORANGE, FaltuPalette.LILAC, FaltuPalette.CREAM, FaltuPalette.CREAM,
                0xFF8E63FF, FaltuPalette.ORANGE, FaltuPalette.LILAC, 0xFFFFC36B,
                FaltuPalette.CREAM};

        private final int[] mColors;

        Apps(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.ORANGE, FaltuPalette.PURPLE),
                    palette.pick(FaltuPalette.ON_ORANGE, FaltuPalette.WHITE), palette.textDim);
            mColors = palette.isNight() ? NIGHT : DAY;
            mRadius = 84;
        }

        @Override
        protected void drawContent(Canvas canvas) {
            for (int i = 0; i < mColors.length; i++) {
                fill(mColors[i]);
                float x = (w() - 194) / 2 + i % 3 * 72;
                float y = 44 + i / 3 * 66;
                float round = i % 4 == 0 ? 25 : 16;
                mRect.set(x, y, x + 50, y + 50);
                canvas.drawRoundRect(mRect, round, round, mPaint);
            }
            text(canvas, mTitle, FaltuFonts.bold(), 38, mColor, 40, w() - 40, h() - 30, 0);
        }
    }

    /** A bell on a flower. */
    static final class Alerts extends FaltuTile {
        private final Drawable mIcon;

        Alerts(Context context, FaltuPalette palette) {
            super(context, palette.pick(FaltuPalette.PURPLE, FaltuPalette.ORANGE),
                    palette.pick(FaltuPalette.WHITE, FaltuPalette.ON_ORANGE), palette.textDim);
            mIcon = drawable(R.drawable.ic_notifications_filled);
        }

        @Override
        protected void buildShape(Path path) {
            FaltuShapes.scallop(path, w() / 2, h() / 2, w() / 2, 10, 13);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            icon(canvas, mIcon, mColor, (w() - 100) / 2, 62, 100);
            text(canvas, mTitle, FaltuFonts.bold(), 38, mColor, 48, w() - 48, 220, 0);
        }
    }

    /** Everything that has no tile of its own. */
    static final class Row extends FaltuTile {
        private final Drawable mIcon;
        private final int mTint;
        private final float mTopRadius;
        private final float mBottomRadius;

        Row(Context context, FaltuPalette palette, Drawable icon, int tint, boolean first,
                boolean last) {
            super(context, palette.card, palette.text, palette.textDim);
            mIcon = icon;
            mTint = tint;
            mTopRadius = first ? 44 : 10;
            mBottomRadius = last ? 44 : 10;
        }

        @Override
        protected void buildShape(Path path) {
            float t = mTopRadius;
            float b = mBottomRadius;
            mRect.set(0, 0, w(), h());
            path.addRoundRect(mRect, new float[] {t, t, t, t, b, b, b, b}, Path.Direction.CW);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            boolean rtl = isRtl();
            // The icons without a tint are colored circles, which need more space.
            float size = mTint == 0 ? 90 : 60;
            icon(canvas, mIcon, mTint, (rtl ? w() - 74 : 74) - size / 2, (h() - size) / 2, size);
            float left = rtl ? 44 : 138;
            float right = rtl ? w() - 138 : w() - 44;
            if (mSummary.length() == 0) {
                text(canvas, mTitle, FaltuFonts.bold(), 42, mColor, left, right, h() / 2 + 15, -1);
            } else {
                text(canvas, mTitle, FaltuFonts.bold(), 42, mColor, left, right, h() / 2 - 8, -1);
                text(canvas, mSummary, FaltuFonts.regular(), 33, mColorDim, left, right,
                        h() / 2 + 42, -1);
            }
        }
    }
}
