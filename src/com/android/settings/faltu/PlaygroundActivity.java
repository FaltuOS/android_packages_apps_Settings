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
import android.app.settings.SettingsEnums;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.provider.Settings;
import android.util.Log;

import com.android.settings.R;
import com.android.settings.core.SubSettingLauncher;
import com.android.settings.safetycenter.ui.applock.AppLockPreferenceController;
import com.android.settings.system.spoof.SpoofingSettings;

/**
 * The home of everything that only exists in FALTU OS.
 *
 * <p>A new feature gets one tile here, and keeps all of its options behind it.
 */
public class PlaygroundActivity extends FaltuActivity {
    private static final String TAG = "PlaygroundActivity";

    private PlaygroundTiles.Spoofing mSpoofing;
    private PlaygroundTiles.Look mLook;

    @Override
    protected void buildPage() {
        mSpoofing = new PlaygroundTiles.Spoofing(this);
        addTile(mSpoofing, v -> new SubSettingLauncher(this)
                .setDestination(SpoofingSettings.class.getName())
                .setTitleRes(R.string.spoofing_title)
                .setSourceMetricsCategory(SettingsEnums.SETTINGS_SYSTEM_CATEGORY)
                .launch(), 40, TOP, 1000, 330);

        int y = TOP + 354;
        PlaygroundTiles.Wallpapers wallpapers = new PlaygroundTiles.Wallpapers(this);
        wallpapers.setLabel(getString(R.string.faltu_wallpapers_title),
                getString(R.string.faltu_wallpapers_summary));
        addTile(wallpapers, v -> startActivity(new Intent(this, WallpapersActivity.class)),
                40, y, 488, 640);

        boolean appLock = AppLockPreferenceController.isAvailable(this);
        mLook = new PlaygroundTiles.Look(this);
        addTile(mLook, v -> startActivity(new Intent(this, LookActivity.class)),
                552, y, 488, appLock ? 308 : 640);
        if (appLock) {
            PlaygroundTiles.AppLock lock = new PlaygroundTiles.AppLock(this);
            lock.setLabel(getString(R.string.app_lock_page_title),
                    getString(R.string.faltu_app_lock_summary));
            addTile(lock, v -> openAppLock(), 552, y + 332, 488, 308);
        }
        mGrid.add(new PlaygroundTiles.Note(this, mPalette, getString(R.string.faltu_more_soon)),
                40, y + 680, 1000, 80);
    }

    private void openAppLock() {
        try {
            startActivity(new Intent(Settings.ACTION_APP_LOCK_SETTINGS).setPackage(
                    getPackageName()));
        } catch (ActivityNotFoundException e) {
            Log.w(TAG, "No app lock page", e);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mSpoofing.setLabel(getString(R.string.spoofing_title),
                FingerprintInfo.read(this).describe(this));
        mLook.setLabel(getString(R.string.faltu_look_title), getString(
                FaltuLook.get(this) == FaltuLook.CLASSIC
                        ? R.string.faltu_look_classic : R.string.faltu_look_zinda));
    }
}
