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
import android.content.SharedPreferences;

/** Remembers which look the Settings home page uses, and falls back if a look keeps crashing. */
public final class FaltuLook {
    public static final int ZINDA = 0;
    public static final int CLASSIC = 1;

    private static final String FILE = "faltu";
    private static final String KEY_LOOK = "settings_look";
    private static final String KEY_COLORS = "settings_colors";
    private static final String KEY_OPENING = "settings_look_opening";
    private static final int MAX_FAILED_OPENINGS = 2;

    private FaltuLook() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static int get(Context context) {
        // Two-pane and tablet layouts are only supported by the classic list.
        if (context.getResources().getConfiguration().smallestScreenWidthDp >= 600) return CLASSIC;
        return prefs(context).getInt(KEY_LOOK, ZINDA) == CLASSIC ? CLASSIC : ZINDA;
    }

    public static void set(Context context, int look) {
        prefs(context).edit().putInt(KEY_LOOK, look).putInt(KEY_OPENING, 0).apply();
    }

    /** Whether all pages have the colors of the home page, instead of those of the wallpaper. */
    static boolean hasColors(Context context) {
        return prefs(context).getBoolean(KEY_COLORS, true);
    }

    static void setColors(Context context, boolean colors) {
        prefs(context).edit().putBoolean(KEY_COLORS, colors).apply();
    }

    /** Changes whenever a page has to be opened again to look right. */
    static int getStyle(Context context) {
        return get(context) * 2 + (hasColors(context) ? 1 : 0);
    }

    /** Returns false, and switches to the classic list, if the look didn't survive before. */
    static boolean beginOpening(Context context) {
        int failed = prefs(context).getInt(KEY_OPENING, 0);
        if (failed >= MAX_FAILED_OPENINGS) {
            set(context, CLASSIC);
            return false;
        }
        // Has to be on disk before anything is drawn, because a crash can't save it anymore.
        prefs(context).edit().putInt(KEY_OPENING, failed + 1).commit();
        return true;
    }

    static void finishOpening(Context context) {
        prefs(context).edit().putInt(KEY_OPENING, 0).apply();
    }
}
