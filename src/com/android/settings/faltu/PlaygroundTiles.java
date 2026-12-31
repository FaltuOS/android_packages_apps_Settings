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
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.accessibility.AccessibilityNodeInfo;

import com.android.settings.R;

/** The tiles of the Playground and of the pages behind it. */
final class PlaygroundTiles {
    private PlaygroundTiles() {}

    static final class PageTitle extends FaltuTile {
        PageTitle(Context context, FaltuPalette palette, CharSequence title) {
            super(context, 0, palette.text, palette.textDim);
            setFocusable(false);
            mRadius = 0;
            setLabel(title, "");
            setAccessibilityHeading(true);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            text(canvas, mTitle, FaltuFonts.bold(), 60, mColor, 0, w(), h() / 2 + 21, -1);
        }
    }

    static final class Spoofing extends FaltuTile {
        private final Drawable mIcon;

        Spoofing(Context context) {
            super(context, FaltuPalette.ORANGE, FaltuPalette.ON_ORANGE, FaltuPalette.ON_ORANGE_DIM);
            mIcon = drawable(R.drawable.ic_settings_spoofing);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            boolean rtl = isRtl();
            FaltuShapes.fingerprint(canvas, mPaint, mRect, rtl ? 160 : w() - 160, 130, mColor);
            icon(canvas, mIcon, mColor, rtl ? w() - 110 : 38, 36, 72);
            label(canvas, 48, rtl ? 380 : 40, rtl ? w() - 40 : w() - 380);
        }
    }

    /** Half of one wallpaper next to half of the other. */
    static final class Wallpapers extends FaltuTile {
        private final Bitmap mOrange;
        private final Bitmap mPurple;
        private final Rect mSource = new Rect();

        Wallpapers(Context context) {
            super(context, FaltuPalette.ORANGE, FaltuPalette.WHITE, FaltuPalette.ON_PURPLE_DIM);
            mOrange = WallpapersActivity.load(context, R.raw.faltu_wallpaper_orange, 2);
            mPurple = WallpapersActivity.load(context, R.raw.faltu_wallpaper_purple, 2);
        }

        private void half(Canvas canvas, Bitmap bitmap, float left, float right) {
            if (bitmap == null) return;
            // The part of the picture with the bill on it.
            float scale = bitmap.getWidth() / 1278f;
            float x = 480 * scale;
            float y = 60 * scale;
            float size = 790 * scale / w();
            mSource.set(Math.round(x + left * size), Math.round(y),
                    Math.round(x + right * size), Math.round(y + h() * size));
            mRect.set(left, 0, right, h());
            fill(FaltuPalette.WHITE);
            canvas.drawBitmap(bitmap, mSource, mRect, mPaint);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            half(canvas, mOrange, 0, w() / 2);
            half(canvas, mPurple, w() / 2, w());
            mPaint.setStyle(Paint.Style.FILL);
            mPaint.setShader(new LinearGradient(0, h() * .55f, 0, h() * .85f, 0x000E0920,
                    0xEE0E0920, Shader.TileMode.CLAMP));
            canvas.drawRect(0, h() * .55f, w(), h(), mPaint);
            mPaint.setShader(null);
            label(canvas, 46, 38, w() - 30);
        }
    }

    static final class Look extends FaltuTile {
        Look(Context context) {
            super(context, FaltuPalette.PURPLE, FaltuPalette.WHITE, FaltuPalette.ON_PURPLE_DIM);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float size = Math.min(1.6f, h() / 308);
            canvas.save();
            canvas.translate(44, 26);
            canvas.scale(size, size);
            LookPreview.draw(canvas, mPaint, mRect, FaltuLook.ZINDA, 98, 132, 20);
            canvas.translate(116, 0);
            LookPreview.draw(canvas, mPaint, mRect, FaltuLook.CLASSIC, 98, 132, 20);
            canvas.restore();
            label(canvas, 46, 38, w() - 30);
        }
    }

    static final class AppLock extends FaltuTile {
        private final Drawable mIcon;

        AppLock(Context context) {
            super(context, FaltuPalette.CREAM, FaltuPalette.INK, FaltuPalette.INK_DIM);
            mIcon = drawable(R.drawable.ic_lock);
        }

        @Override
        protected void drawContent(Canvas canvas) {
            icon(canvas, mIcon, mColor, isRtl() ? w() - 108 : 36, 36, 72);
            fill(mColor);
            for (int i = 0; i < 4; i++) {
                float x = 60 + i * 44;
                canvas.drawCircle(isRtl() ? x : w() - x, 74, 12, mPaint);
            }
            label(canvas, 46, 38, w() - 30);
        }
    }

    /** A picture with a name below it, one of which is selected. */
    abstract static class Choice extends FaltuTile {
        private static final float NAME_HEIGHT = 90;
        private final FaltuPalette mPalette;

        Choice(Context context, FaltuPalette palette, CharSequence name) {
            super(context, 0, palette.text, palette.textDim);
            mPalette = palette;
            mRadius = 52;
            setLabel(name, "");
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.RadioButton");
            info.setCheckable(true);
            info.setChecked(isSelected());
        }

        @Override
        protected void drawContent(Canvas canvas) {
            float height = h() - NAME_HEIGHT;
            canvas.save();
            android.graphics.Path clip = new android.graphics.Path();
            mRect.set(12, 12, w() - 12, height - 12);
            clip.addRoundRect(mRect, 44, 44, android.graphics.Path.Direction.CW);
            canvas.clipPath(clip);
            canvas.translate(12, 12);
            drawPicture(canvas, w() - 24, height - 24);
            canvas.restore();
            stroke(isSelected() ? FaltuPalette.ORANGE : mPalette.card, 10);
            mRect.set(6, 6, w() - 6, height - 6);
            canvas.drawRoundRect(mRect, 50, 50, mPaint);
            text(canvas, mTitle, FaltuFonts.bold(), 42,
                    isSelected() ? FaltuPalette.ORANGE : mColor, 20, w() - 20, h() - 26, 0);
        }

        protected abstract void drawPicture(Canvas canvas, float width, float height);
    }

    /** A switch with a name and an explanation. */
    static final class Toggle extends FaltuTile {
        private final FaltuPalette mPalette;

        Toggle(Context context, FaltuPalette palette) {
            super(context, palette.card, palette.text, palette.textDim);
            mPalette = palette;
        }

        @Override
        public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
            super.onInitializeAccessibilityNodeInfo(info);
            info.setClassName("android.widget.Switch");
            info.setCheckable(true);
            info.setChecked(isSelected());
        }

        @Override
        protected void drawContent(Canvas canvas) {
            boolean rtl = isRtl();
            float left = rtl ? 44 : w() - 184;
            fill(isSelected() ? FaltuPalette.ORANGE : mPalette.track);
            mRect.set(left, h() / 2 - 40, left + 140, h() / 2 + 40);
            canvas.drawRoundRect(mRect, 40, 40, mPaint);
            fill(isSelected() ? FaltuPalette.ON_ORANGE : mPalette.textDim);
            canvas.drawCircle(isSelected() == rtl ? left + 40 : left + 100, h() / 2, 28, mPaint);
            float start = rtl ? 230 : 44;
            float end = rtl ? w() - 44 : w() - 230;
            text(canvas, mTitle, FaltuFonts.bold(), 44, mColor, start, end, h() / 2 - 8, -1);
            text(canvas, mSummary, FaltuFonts.regular(), 33, mColorDim, start, end, h() / 2 + 44,
                    -1);
        }
    }

    static final class LookChoice extends Choice {
        private final int mLook;

        LookChoice(Context context, FaltuPalette palette, CharSequence name, int look) {
            super(context, palette, name);
            mLook = look;
        }

        @Override
        protected void drawPicture(Canvas canvas, float width, float height) {
            LookPreview.draw(canvas, mPaint, mRect, mLook, width, height, 0);
        }
    }

    static final class WallpaperChoice extends Choice {
        private final Bitmap mBitmap;
        private final Rect mSource = new Rect();

        WallpaperChoice(Context context, FaltuPalette palette, CharSequence name, Bitmap bitmap) {
            super(context, palette, name);
            mBitmap = bitmap;
        }

        @Override
        protected void drawPicture(Canvas canvas, float width, float height) {
            if (mBitmap == null) return;
            float scale = Math.max(width / mBitmap.getWidth(), height / mBitmap.getHeight());
            int w = Math.round(width / scale);
            int h = Math.round(height / scale);
            int left = (mBitmap.getWidth() - w) / 2;
            mSource.set(left, 0, left + w, h);
            mRect.set(0, 0, width, height);
            fill(FaltuPalette.WHITE);
            canvas.drawBitmap(mBitmap, mSource, mRect, mPaint);
        }
    }

    /** The fingerprint that is in use, at the top of the spoofing page. */
    static final class Fingerprint extends FaltuTile {
        private FingerprintInfo mInfo;

        Fingerprint(Context context) {
            super(context, FaltuPalette.ORANGE, FaltuPalette.ON_ORANGE, FaltuPalette.ON_ORANGE_DIM);
            setFocusable(false);
        }

        void setInfo(FingerprintInfo info) {
            mInfo = info;
            Context context = getContext();
            String details = info.released.isEmpty() ? "" : context.getString(
                    R.string.faltu_fingerprint_released, info.released);
            String time = info.describeTime(context);
            if (!time.isEmpty()) details = details.isEmpty() ? time : details + " \u00b7 " + time;
            setLabel(info.model.isEmpty() ? context.getString(R.string.pif_no_config) : info.model,
                    info.model.isEmpty() ? context.getString(R.string.faltu_fingerprint_get)
                            : details);
            invalidate();
        }

        @Override
        protected void drawContent(Canvas canvas) {
            boolean rtl = isRtl();
            FaltuShapes.fingerprint(canvas, mPaint, mRect, rtl ? 130 : w() - 130, h() - 90,
                    0x332A0F04);
            text(canvas, getContext().getString(R.string.faltu_fingerprint_title),
                    FaltuFonts.bold(), 36, mColor, rtl ? 260 : 44, rtl ? w() - 44 : w() - 260, 76,
                    -1);
            if (mInfo != null && mInfo.beta) {
                float left = rtl ? 44 : w() - 184;
                stroke(mColor, 4);
                mRect.set(left, 36, left + 140, 96);
                canvas.drawRoundRect(mRect, 30, 30, mPaint);
                text(canvas, getContext().getString(R.string.faltu_fingerprint_beta),
                        FaltuFonts.bold(), 30, mColor, left + 10, left + 130, 77, 0);
            }
            label(canvas, 66, 44, w() - 44);
        }
    }
}
