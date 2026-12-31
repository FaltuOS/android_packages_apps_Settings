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
import android.content.res.Configuration;

/** The colors shared by the FALTU pages. */
final class FaltuPalette {
    static final int ORANGE = 0xFFFF7A45;
    static final int ORANGE_DEEP = 0xFFC93B06;
    static final int ON_ORANGE = 0xFF2A0F04;
    static final int ON_ORANGE_DIM = 0xFF5B2208;
    static final int PURPLE = 0xFF5A2BD0;
    static final int ON_PURPLE_DIM = 0xFFD9CCFF;
    static final int LILAC = 0xFFC9B6FF;
    static final int CREAM = 0xFFFBF6EA;
    static final int INK = 0xFF221E20;
    static final int INK_DIM = 0xFF6E665F;
    static final int WHITE = 0xFFFFFFFF;

    final int page;
    final int card;
    final int text;
    final int textDim;
    final int track;
    final int icon;
    private final boolean mNight;

    /** The day is orange with a bit of purple, the night is the other way around. */
    private FaltuPalette(boolean night) {
        mNight = night;
        page = pick(0xFFFFE3C4, 0xFF0E0920);
        card = pick(0xFFFFF8EC, 0xFF1D1436);
        text = pick(ON_ORANGE, 0xFFF1ECFF);
        textDim = pick(0xFF85563A, 0xFFB7A5EE);
        track = pick(0xFFFFD0A6, 0xFF382A63);
        icon = pick(PURPLE, ORANGE);
    }

    static FaltuPalette of(Context context) {
        int mode = context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK;
        return new FaltuPalette(mode == Configuration.UI_MODE_NIGHT_YES);
    }

    boolean isNight() {
        return mNight;
    }

    int pick(int day, int night) {
        return mNight ? night : day;
    }
}
