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
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ScrollView;

import androidx.fragment.app.FragmentActivity;

import com.android.settings.R;

/** A page with a back button, a title and tiles. */
abstract class FaltuActivity extends FragmentActivity {
    /** Where the content starts, in the units of {@link FaltuGrid}. */
    protected static final int TOP = 180;

    protected FaltuPalette mPalette;
    protected FaltuGrid mGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mPalette = FaltuPalette.of(this);
        mGrid = new FaltuGrid(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setBackgroundColor(mPalette.page);
        scroll.setClipToPadding(true);
        scroll.addView(mGrid, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsets.CONSUMED;
        });
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        setContentView(scroll);

        boolean light = Color.luminance(mPalette.page) > .5f;
        int bars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
        WindowInsetsController controller = getWindow().getInsetsController();
        if (controller != null) controller.setSystemBarsAppearance(light ? bars : 0, bars);

        ZindaTiles.IconButton back = new ZindaTiles.IconButton(this, mPalette,
                R.drawable.ic_arrow_back, getString(R.string.faltu_back));
        back.mRadius = 50;
        back.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        mGrid.add(back, 50, 40, 100, 100);
        mGrid.add(new PlaygroundTiles.PageTitle(this, mPalette, getTitle()), 190, 40, 840, 100);
        buildPage();
    }

    protected abstract void buildPage();

    protected void addTile(FaltuTile tile, View.OnClickListener listener, int x, int y, int w,
            int h) {
        tile.setOnClickListener(listener);
        mGrid.add(tile, x, y, w, h);
    }
}
