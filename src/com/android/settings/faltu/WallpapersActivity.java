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
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.UserManager;
import android.util.Log;
import android.widget.Toast;

import com.android.settings.R;

import java.io.IOException;
import java.io.InputStream;

/** Sets one of the wallpapers that come with the ROM. */
public class WallpapersActivity extends FaltuActivity {
    private static final String TAG = "WallpapersActivity";
    private static final int[] FILES = {
            R.raw.faltu_wallpaper_orange, R.raw.faltu_wallpaper_purple};
    private static final int[] NAMES = {
            R.string.faltu_wallpaper_orange, R.string.faltu_wallpaper_purple};

    private boolean mBusy;

    static Bitmap load(Context context, int file, int sampleSize) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sampleSize;
        options.inScaled = false;
        return BitmapFactory.decodeResource(context.getResources(), file, options);
    }

    @Override
    protected void buildPage() {
        for (int i = 0; i < FILES.length; i++) {
            int file = FILES[i];
            addTile(new PlaygroundTiles.WallpaperChoice(this, mPalette, getString(NAMES[i]),
                    load(this, file, 2)), v -> choose(file), 40 + i * 512, TOP + 10, 488, 1140);
        }
    }

    private void choose(int file) {
        if (mBusy) return;
        UserManager users = getSystemService(UserManager.class);
        if (users.hasUserRestriction(UserManager.DISALLOW_SET_WALLPAPER)) {
            toast(R.string.faltu_wallpaper_failed);
            return;
        }
        int[] where = {
                WallpaperManager.FLAG_SYSTEM | WallpaperManager.FLAG_LOCK,
                WallpaperManager.FLAG_SYSTEM,
                WallpaperManager.FLAG_LOCK};
        CharSequence[] labels = {
                getString(R.string.faltu_wallpaper_both),
                getString(R.string.faltu_wallpaper_home),
                getString(R.string.faltu_wallpaper_lock)};
        new AlertDialog.Builder(this)
                .setTitle(R.string.faltu_wallpaper_set)
                .setItems(labels, (dialog, which) -> apply(file, where[which]))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void apply(int file, int where) {
        mBusy = true;
        Context app = getApplicationContext();
        new Thread(() -> {
            boolean done = false;
            try (InputStream stream = app.getResources().openRawResource(file)) {
                WallpaperManager.getInstance(app).setStream(stream, null, true /* allowBackup */,
                        where);
                done = true;
            } catch (IOException | RuntimeException e) {
                Log.e(TAG, "Can't set the wallpaper", e);
            }
            boolean success = done;
            runOnUiThread(() -> {
                mBusy = false;
                if (!isDestroyed()) {
                    toast(success ? R.string.faltu_wallpaper_done
                            : R.string.faltu_wallpaper_failed);
                }
            });
        }, "faltu-wallpaper").start();
    }

    private void toast(int text) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
    }
}
