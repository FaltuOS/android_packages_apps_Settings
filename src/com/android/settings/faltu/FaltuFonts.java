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
import android.graphics.Typeface;
import android.util.Log;

import com.android.settings.R;

/** The typefaces used on the FALTU pages. */
final class FaltuFonts {
    private static final String TAG = "FaltuFonts";

    private static Typeface sRegular;
    private static Typeface sBold;
    private static Typeface sDisplay;
    private static Typeface sMono;

    private FaltuFonts() {}

    static Typeface regular() {
        if (sRegular == null) {
            sRegular = Typeface.create(Typeface.create("google-sans-text", Typeface.NORMAL), 450,
                    false);
        }
        return sRegular;
    }

    static Typeface bold() {
        if (sBold == null) {
            sBold = Typeface.create(Typeface.create("google-sans", Typeface.NORMAL), 650, false);
        }
        return sBold;
    }

    /** The wide typeface of the name and the big numbers. Only has Latin characters. */
    static Typeface display(Context context) {
        if (sDisplay == null) sDisplay = load(context, R.font.faltu_display);
        return sDisplay;
    }

    /** The typeface of the bill. Only has Latin characters. */
    static Typeface mono(Context context) {
        if (sMono == null) sMono = load(context, R.font.faltu_mono);
        return sMono;
    }

    private static Typeface load(Context context, int font) {
        try {
            return context.getResources().getFont(font);
        } catch (RuntimeException e) {
            Log.w(TAG, "Can't load a font", e);
            return bold();
        }
    }
}
