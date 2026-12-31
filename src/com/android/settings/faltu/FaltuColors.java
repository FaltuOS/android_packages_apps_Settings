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
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.UserManager;
import android.util.Log;
import android.util.SparseIntArray;
import android.widget.RemoteViews;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.setupcompat.util.WizardManagerHelper;

/**
 * Gives all pages of Settings the colors of the home page.
 *
 * <p>They take all of their colors from the ones that Android makes from the wallpaper, so those
 * are replaced, but only inside of this app. Widgets get their own colors the same way.
 */
public final class FaltuColors implements Application.ActivityLifecycleCallbacks {
    private static final String TAG = "FaltuColors";

    /** The first color of each palette, which is followed by the darker ones. */
    private static final int[] PALETTES = {
            android.R.color.system_neutral1_0,
            android.R.color.system_neutral2_0,
            android.R.color.system_accent1_0,
            android.R.color.system_accent2_0,
            android.R.color.system_accent3_0};
    private static final int[][] DAY = {
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFFFEEDD, 0xFFF6DFC6, 0xFFD9C3AB, 0xFFBCA891,
                    0xFFA18E78, 0xFF83725D, 0xFF6C5C48, 0xFF534432, 0xFF3B2E1D, 0xFF25190A,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFFFEEE1, 0xFFFFDCBF, 0xFFE7BF9B, 0xFFCAA482,
                    0xFFAE8A69, 0xFF8F6E4F, 0xFF77583B, 0xFF5D4126, 0xFF442B11, 0xFF2C1702,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFFFEDE7, 0xFFFFDBCF, 0xFFFFB59A, 0xFFFF8C5F,
                    0xFFEA6A37, 0xFFC5501D, 0xFFA73A05, 0xFF802900, 0xFF5B1B00, 0xFF380D00,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFF5EEFF, 0xFFE7DEFF, 0xFFCDBDFF, 0xFFB39DFF,
                    0xFF997EF5, 0xFF7C61D6, 0xFF6549BE, 0xFF4D2EA4, 0xFF360C8E, 0xFF1F005F,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFFFEEDC, 0xFFFFDDB2, 0xFFF7BC65, 0xFFD9A14D,
                    0xFFBB8735, 0xFF9B6B1B, 0xFF815500, 0xFF624000, 0xFF442B00, 0xFF291800,
                    0xFF000000}};
    private static final int[][] NIGHT = {
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFF5EEFF, 0xFFE8DEFB, 0xFFCCC2DF, 0xFFB0A7C3,
                    0xFF958DA7, 0xFF78718A, 0xFF625B73, 0xFF4A435B, 0xFF332D43, 0xFF1E182D,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFF5EEFF, 0xFFE8DDFF, 0xFFCDBFF4, 0xFFB1A4D7,
                    0xFF968ABB, 0xFF796E9D, 0xFF635885, 0xFF4B406C, 0xFF342A54, 0xFF1E143E,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFFFEDE7, 0xFFFFDBCF, 0xFFFFB59A, 0xFFFF8C5F,
                    0xFFEA6A37, 0xFFC5501D, 0xFFA73A05, 0xFF802900, 0xFF5B1B00, 0xFF380D00,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFF5EEFF, 0xFFE8DDFF, 0xFFCFBDFF, 0xFFB59CFF,
                    0xFF9C7DF4, 0xFF7F60D5, 0xFF6848BC, 0xFF502DA3, 0xFF390B8C, 0xFF21005D,
                    0xFF000000},
            {
                    0xFFFFFFFF, 0xFFFFFBFF, 0xFFFFEEDC, 0xFFFFDDB2, 0xFFF7BC65, 0xFFD9A14D,
                    0xFFBB8735, 0xFF9B6B1B, 0xFF815500, 0xFF624000, 0xFF442B00, 0xFF291800,
                    0xFF000000}};

    /** The colors with a role, which have a name of their own for the day and for the night. */
    private static final int[] ROLES = {
            android.R.color.system_primary_light, 0xFFC23A07,
            android.R.color.system_primary_dark, 0xFFFF7A45,
            android.R.color.system_on_primary_light, 0xFFFFFFFF,
            android.R.color.system_on_primary_dark, 0xFF2A0F04,
            android.R.color.system_primary_container_light, 0xFFFFB98A,
            android.R.color.system_primary_container_dark, 0xFF5A2BD0,
            android.R.color.system_on_primary_container_light, 0xFF2A0F04,
            android.R.color.system_on_primary_container_dark, 0xFFF1ECFF,
            android.R.color.system_secondary_light, 0xFF5A2BD0,
            android.R.color.system_secondary_dark, 0xFFC9B6FF,
            android.R.color.system_on_secondary_light, 0xFFFFFFFF,
            android.R.color.system_on_secondary_dark, 0xFF2B1566,
            android.R.color.system_secondary_container_light, 0xFFE3D6FF,
            android.R.color.system_secondary_container_dark, 0xFF3A2A6B,
            android.R.color.system_on_secondary_container_light, 0xFF1C0D49,
            android.R.color.system_on_secondary_container_dark, 0xFFE6DCFF,
            android.R.color.system_tertiary_light, 0xFF7A4B00,
            android.R.color.system_tertiary_dark, 0xFFFFC36B,
            android.R.color.system_on_tertiary_light, 0xFFFFFFFF,
            android.R.color.system_on_tertiary_dark, 0xFF3D2600,
            android.R.color.system_tertiary_container_light, 0xFFFFDFA6,
            android.R.color.system_tertiary_container_dark, 0xFF5C3D00,
            android.R.color.system_on_tertiary_container_light, 0xFF2A1800,
            android.R.color.system_on_tertiary_container_dark, 0xFFFFE2B5,
            android.R.color.system_background_light, 0xFFFFE3C4,
            android.R.color.system_background_dark, 0xFF0E0920,
            android.R.color.system_on_background_light, 0xFF2A0F04,
            android.R.color.system_on_background_dark, 0xFFF1ECFF,
            android.R.color.system_surface_light, 0xFFFFE3C4,
            android.R.color.system_surface_dark, 0xFF0E0920,
            android.R.color.system_on_surface_light, 0xFF2A0F04,
            android.R.color.system_on_surface_dark, 0xFFF1ECFF,
            android.R.color.system_surface_container_lowest_light, 0xFFFFFFFF,
            android.R.color.system_surface_container_lowest_dark, 0xFF080512,
            android.R.color.system_surface_container_low_light, 0xFFFFE3C4,
            android.R.color.system_surface_container_low_dark, 0xFF0E0920,
            android.R.color.system_surface_container_light, 0xFFFFE3C4,
            android.R.color.system_surface_container_dark, 0xFF0E0920,
            android.R.color.system_surface_container_high_light, 0xFFFFEBD6,
            android.R.color.system_surface_container_high_dark, 0xFF261B45,
            android.R.color.system_surface_container_highest_light, 0xFFFFD0A6,
            android.R.color.system_surface_container_highest_dark, 0xFF382A63,
            android.R.color.system_surface_bright_light, 0xFFFFF8EC,
            android.R.color.system_surface_bright_dark, 0xFF1D1436,
            android.R.color.system_surface_dim_light, 0xFFF3CFA8,
            android.R.color.system_surface_dim_dark, 0xFF0A0618,
            android.R.color.system_surface_variant_light, 0xFFFFD9B5,
            android.R.color.system_surface_variant_dark, 0xFF382A63,
            android.R.color.system_on_surface_variant_light, 0xFF74472C,
            android.R.color.system_on_surface_variant_dark, 0xFFB7A5EE,
            android.R.color.system_outline_light, 0xFF946445,
            android.R.color.system_outline_dark, 0xFF8A78C6,
            android.R.color.system_outline_variant_light, 0xFFE8BE97,
            android.R.color.system_outline_variant_dark, 0xFF3D3063,
            android.R.color.system_control_activated_light, 0xFFC23A07,
            android.R.color.system_control_activated_dark, 0xFFFF7A45,
            android.R.color.system_control_normal_light, 0xFF74472C,
            android.R.color.system_control_normal_dark, 0xFFB7A5EE,
            android.R.color.system_text_primary_inverse_light, 0xFFF1ECFF,
            android.R.color.system_text_primary_inverse_dark, 0xFF2A0F04,
            android.R.color.system_text_secondary_and_tertiary_inverse_light, 0xFFB7A5EE,
            android.R.color.system_text_secondary_and_tertiary_inverse_dark, 0xFF74472C,
            android.R.color.system_text_primary_inverse_disable_only_light, 0xFFF1ECFF,
            android.R.color.system_text_primary_inverse_disable_only_dark, 0xFF2A0F04,
            android.R.color.system_text_secondary_and_tertiary_inverse_disabled_light, 0xFFB7A5EE,
            android.R.color.system_text_secondary_and_tertiary_inverse_disabled_dark, 0xFF74472C,
            android.R.color.system_text_hint_inverse_light, 0xFFB7A5EE,
            android.R.color.system_text_hint_inverse_dark, 0xFF74472C,
            android.R.color.system_primary_fixed, 0xFFFFDBC8,
            android.R.color.system_primary_fixed_dim, 0xFFFFB68F,
            android.R.color.system_on_primary_fixed, 0xFF2A0F04,
            android.R.color.system_on_primary_fixed_variant, 0xFF8C2E08,
            android.R.color.system_secondary_fixed, 0xFFE3D6FF,
            android.R.color.system_secondary_fixed_dim, 0xFFC9B6FF,
            android.R.color.system_on_secondary_fixed, 0xFF1C0D49,
            android.R.color.system_on_secondary_fixed_variant, 0xFF4A1BB8,
            android.R.color.system_tertiary_fixed, 0xFFFFDFA6,
            android.R.color.system_tertiary_fixed_dim, 0xFFFFC36B,
            android.R.color.system_on_tertiary_fixed, 0xFF2A1800,
            android.R.color.system_on_tertiary_fixed_variant, 0xFF5C3D00};

    // One for the day and one for the night, they are the same for all pages.
    private static final RemoteViews.ColorResources[] sColors = new RemoteViews.ColorResources[2];

    @Override
    public void onActivityPreCreated(@NonNull Activity activity, @Nullable Bundle state) {
        try {
            // The first screen after a restart comes from this app too, nothing can be read yet.
            if (!activity.getSystemService(UserManager.class).isUserUnlocked()
                    || !FaltuLook.hasColors(activity)
                    || WizardManagerHelper.isAnySetupWizard(activity.getIntent())) {
                return;
            }
            RemoteViews.ColorResources colors = get(activity);
            if (colors != null) colors.apply(activity);
        } catch (RuntimeException e) {
            Log.e(TAG, "Can't change the colors", e);
        }
    }

    @SuppressLint("ResourceType") // The palettes are in order, the framework relies on it as well.
    private static RemoteViews.ColorResources get(Context context) {
        boolean night = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        int index = night ? 1 : 0;
        if (sColors[index] != null) return sColors[index];
        SparseIntArray colors = new SparseIntArray();
        int[][] palettes = night ? NIGHT : DAY;
        for (int i = 0; i < PALETTES.length; i++) {
            for (int step = 0; step < palettes[i].length; step++) {
                colors.put(PALETTES[i] + step, palettes[i][step]);
            }
        }
        for (int i = 0; i < ROLES.length; i += 2) colors.put(ROLES[i], ROLES[i + 1]);
        // The other colors are read from the context, which must not be the one that is changed.
        sColors[index] = RemoteViews.ColorResources.create(context.getApplicationContext(), colors);
        return sColors[index];
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {}

    @Override
    public void onActivityStarted(@NonNull Activity activity) {}

    @Override
    public void onActivityResumed(@NonNull Activity activity) {}

    @Override
    public void onActivityPaused(@NonNull Activity activity) {}

    @Override
    public void onActivityStopped(@NonNull Activity activity) {}

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle state) {}

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {}
}
