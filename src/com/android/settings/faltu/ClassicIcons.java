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
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.util.Log;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;

import com.android.settings.R;

/** Gives the icons of the classic home page the colors of FALTU OS. */
final class ClassicIcons {
    private static final String TAG = "ClassicIcons";

    /** The circle and the icon on it, one after the other. */
    private static final int[] COLORS = {
            FaltuPalette.ORANGE, FaltuPalette.ON_ORANGE,
            FaltuPalette.PURPLE, FaltuPalette.WHITE,
            0xFFFFC36B, FaltuPalette.ON_ORANGE,
            FaltuPalette.LILAC, 0xFF2B1566};

    private ClassicIcons() {}

    static void apply(PreferenceGroup group) {
        if (group == null) return;
        try {
            apply(group, 0);
        } catch (RuntimeException e) {
            Log.w(TAG, "Can't change the icons", e);
        }
    }

    private static int apply(PreferenceGroup group, int count) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (preference instanceof PreferenceGroup) {
                count = apply((PreferenceGroup) preference, count);
                continue;
            }
            Integer icon = FaltuHome.plainIcon(preference.getKey());
            if (icon == null) continue;
            preference.setIcon(create(group.getContext(), icon, count));
            // The ones that aren't shown must not leave two of the same color together.
            if (preference.isVisible()) count++;
        }
        return count;
    }

    private static Drawable create(Context context, int icon, int count) {
        int index = count * 2 % COLORS.length;
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(COLORS[index]);
        Drawable plain = context.getDrawable(icon).mutate();
        plain.setTintList(ColorStateList.valueOf(COLORS[index + 1]));
        int size = context.getResources().getDimensionPixelSize(R.dimen.dashboard_tile_image_size);
        int inner = context.getResources().getDimensionPixelSize(
                R.dimen.dashboard_tile_foreground_image_size);
        LayerDrawable layers = new LayerDrawable(new Drawable[] {circle, plain});
        layers.setLayerSize(0, size, size);
        layers.setLayerSize(1, inner, inner);
        layers.setLayerInset(1, (size - inner) / 2, (size - inner) / 2, (size - inner) / 2,
                (size - inner) / 2);
        return layers;
    }
}
