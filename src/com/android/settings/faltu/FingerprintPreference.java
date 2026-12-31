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
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.android.settings.R;

/** The card at the top of the spoofing page. */
public class FingerprintPreference extends Preference {
    public FingerprintPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.faltu_card_preference);
    }

    /** Reads the fingerprint again. */
    public void refresh() {
        notifyChanged();
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        holder.setDividerAllowedAbove(false);
        holder.setDividerAllowedBelow(false);
        FrameLayout frame = (FrameLayout) holder.itemView;
        PlaygroundTiles.Fingerprint card;
        if (frame.getChildCount() == 0) {
            FaltuGrid grid = new FaltuGrid(getContext());
            card = new PlaygroundTiles.Fingerprint(getContext());
            grid.add(card, 0, 0, FaltuGrid.WIDTH, 340);
            frame.addView(grid, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            card = (PlaygroundTiles.Fingerprint) ((FaltuGrid) frame.getChildAt(0)).getChildAt(0);
        }
        card.setInfo(FingerprintInfo.read(getContext()));
    }
}
