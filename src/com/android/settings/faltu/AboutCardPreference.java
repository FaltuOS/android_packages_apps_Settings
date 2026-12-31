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
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

/** Shows the version of FALTU OS on top of the classic list. */
final class AboutCardPreference extends Preference {
    static final String KEY = "faltu_about_card";

    AboutCardPreference(@NonNull Context context) {
        super(context);
        setKey(KEY);
        setLayoutResource(R.layout.faltu_card_preference);
        setSelectable(false);
        setPersistent(false);
        setOrder(-100);
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        FrameLayout frame = (FrameLayout) holder.itemView;
        if (frame.getChildCount() != 0) return;
        Context context = getContext();
        AboutTiles.Card card = new AboutTiles.Card(context, FaltuPalette.of(context));
        card.setLabel("FALTU OS", FaltuVersion.faltu() + " \u00b7 Android "
                + FaltuVersion.android());
        FaltuGrid grid = new FaltuGrid(context);
        grid.add(card, 0, 0, FaltuGrid.WIDTH, 290);
        frame.addView(grid, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
    }
}
