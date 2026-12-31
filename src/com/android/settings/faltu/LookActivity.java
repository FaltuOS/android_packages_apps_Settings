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
import com.android.settings.R;

/** Chooses how the Settings home page looks. A new look only has to be added to the list here. */
public class LookActivity extends FaltuActivity {
    private static final int[] LOOKS = {FaltuLook.ZINDA, FaltuLook.CLASSIC};
    private static final int[] NAMES = {R.string.faltu_look_zinda, R.string.faltu_look_classic};

    private final PlaygroundTiles.LookChoice[] mChoices =
            new PlaygroundTiles.LookChoice[LOOKS.length];

    @Override
    protected void buildPage() {
        for (int i = 0; i < LOOKS.length; i++) {
            int look = LOOKS[i];
            mChoices[i] = new PlaygroundTiles.LookChoice(this, mPalette, getString(NAMES[i]), look);
            addTile(mChoices[i], v -> {
                // The home page notices the change when it is shown again.
                FaltuLook.set(this, look);
                update();
            }, 40 + i % 2 * 512, TOP + 10 + i / 2 * 940, 488, 900);
        }
        PlaygroundTiles.Toggle colors = new PlaygroundTiles.Toggle(this, mPalette);
        colors.setLabel(getString(R.string.faltu_colors_title),
                getString(R.string.faltu_colors_summary));
        colors.setSelected(FaltuLook.hasColors(this));
        addTile(colors, v -> {
            boolean enabled = !FaltuLook.hasColors(this);
            FaltuLook.setColors(this, enabled);
            colors.setSelected(enabled);
            colors.invalidate();
        }, 40, TOP + 10 + (LOOKS.length + 1) / 2 * 940, 1000, 190);
        update();
    }

    private void update() {
        int current = FaltuLook.get(this);
        for (int i = 0; i < LOOKS.length; i++) {
            mChoices[i].setSelected(LOOKS[i] == current);
            mChoices[i].invalidate();
        }
    }
}
