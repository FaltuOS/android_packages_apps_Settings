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
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

/** A rounded, clickable card. Subclasses draw on it in the units of {@link FaltuGrid}. */
abstract class FaltuTile extends View {
    private static final float MAX_FONT_SCALE = 1.3f;
    private static final float MIN_TEXT_FIT = 0.72f;

    protected final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final TextPaint mText = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    protected final RectF mRect = new RectF();
    private final Path mClip = new Path();

    protected CharSequence mTitle = "";
    protected CharSequence mSummary = "";
    protected int mBackground;
    protected int mColor;
    protected int mColorDim;
    protected float mRadius = 60;
    private float mUnit = 1f;

    FaltuTile(Context context, int background, int color, int colorDim) {
        super(context);
        mBackground = background;
        mColor = color;
        mColorDim = colorDim;
        setFocusable(true);
    }

    void setUnit(float unit) {
        if (mUnit != unit) {
            mUnit = unit;
            invalidate();
        }
    }

    protected float unit() {
        return mUnit;
    }

    /** The size of the tile in units. */
    protected float w() {
        return getWidth() / mUnit;
    }

    protected float h() {
        return getHeight() / mUnit;
    }

    void setLabel(CharSequence title, CharSequence summary) {
        CharSequence newTitle = title == null ? "" : title;
        CharSequence newSummary = summary == null ? "" : summary;
        if (TextUtils.equals(mTitle, newTitle) && TextUtils.equals(mSummary, newSummary)) return;
        mTitle = newTitle;
        mSummary = newSummary;
        setContentDescription(mSummary.length() == 0 ? mTitle : mTitle + ", " + mSummary);
        invalidate();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        float scale = isPressed() ? 0.97f : 1f;
        animate().scaleX(scale).scaleY(scale).setDuration(120).start();
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (hasOnClickListeners()) info.setClassName("android.widget.Button");
    }

    /** The outline of the tile. */
    protected void buildShape(Path path) {
        mRect.set(0, 0, w(), h());
        path.addRoundRect(mRect, mRadius, mRadius, Path.Direction.CW);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.save();
        canvas.scale(mUnit, mUnit);
        mClip.reset();
        buildShape(mClip);
        fill(mBackground);
        canvas.drawPath(mClip, mPaint);
        canvas.save();
        canvas.clipPath(mClip);
        drawContent(canvas);
        canvas.restore();
        if (isFocused()) {
            stroke(mColor, 6);
            canvas.drawPath(mClip, mPaint);
        }
        canvas.restore();
    }

    protected abstract void drawContent(Canvas canvas);

    protected void fill(int color) {
        mPaint.setShader(null);
        mPaint.setStyle(Paint.Style.FILL);
        mPaint.setColor(color);
    }

    protected void stroke(int color, float width) {
        mPaint.setShader(null);
        mPaint.setStyle(Paint.Style.STROKE);
        mPaint.setStrokeWidth(width);
        mPaint.setStrokeCap(Paint.Cap.ROUND);
        mPaint.setColor(color);
    }

    protected boolean isRtl() {
        return getLayoutDirection() == LAYOUT_DIRECTION_RTL;
    }

    private float fontScale() {
        return Math.min(MAX_FONT_SCALE, Math.max(0.85f,
                getResources().getConfiguration().fontScale));
    }

    /**
     * Draws one line of text whose baseline is at {@code y}. It shrinks a little before it is cut
     * off. {@code align} is -1 for the start, 0 for the center and 1 for the end of the space.
     */
    protected void text(Canvas canvas, CharSequence text, Typeface typeface, float size, int color,
            float left, float right, float y, int align) {
        if (text == null || text.length() == 0) return;
        float space = right - left;
        mText.setTypeface(typeface);
        mText.setColor(color);
        // The big ones are pictures more than text, and fill their tile already.
        mText.setTextSize(size > 60 ? size : size * fontScale());
        String line = text.toString();
        float width = mText.measureText(line);
        if (width > space) {
            mText.setTextSize(mText.getTextSize() * Math.max(MIN_TEXT_FIT, space / width));
            line = TextUtils.ellipsize(line, mText, space, TextUtils.TruncateAt.END).toString();
            width = mText.measureText(line);
        }
        float x = left;
        if (align == 0) {
            x = left + (space - width) / 2;
        } else if ((align > 0) != isRtl()) {
            x = right - width;
        }
        canvas.drawText(line, x, y, mText);
    }

    /** Draws the title and the summary at the bottom of the tile. */
    protected void label(Canvas canvas, float titleSize, float left, float right) {
        float bottom = h() - 38;
        if (mSummary.length() > 0) {
            text(canvas, mSummary, FaltuFonts.regular(), 32, mColorDim, left, right, bottom, -1);
            bottom -= 32 * fontScale() + 14;
        }
        text(canvas, mTitle, FaltuFonts.bold(), titleSize, mColor, left, right, bottom, -1);
    }

    protected void icon(Canvas canvas, Drawable icon, int tint, float x, float y, float size) {
        if (icon == null) return;
        if (tint != 0) icon.setTint(tint);
        icon.setLayoutDirection(getLayoutDirection());
        int width = icon.getIntrinsicWidth();
        int height = icon.getIntrinsicHeight();
        if (width <= 0 || height <= 0) {
            width = Math.round(size);
            height = width;
        }
        // Some icons have parts with a fixed size, so they can only be drawn in their own size.
        float scale = size / Math.max(width, height);
        canvas.save();
        canvas.translate(x + (size - width * scale) / 2, y + (size - height * scale) / 2);
        canvas.scale(scale, scale);
        icon.setBounds(0, 0, width, height);
        icon.draw(canvas);
        canvas.restore();
    }

    protected Drawable drawable(int id) {
        Drawable drawable = getContext().getDrawable(id);
        return drawable == null ? null : drawable.mutate();
    }
}
