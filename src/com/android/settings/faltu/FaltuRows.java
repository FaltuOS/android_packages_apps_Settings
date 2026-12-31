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

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.preference.Preference;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceScreen;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Shows the preferences of a list as rows on a grid, and keeps them up to date. */
final class FaltuRows extends RecyclerView.AdapterDataObserver {
    private static final long UPDATE_DELAY_MS = 100;
    private static final int ROW_HEIGHT = 158;
    private static final int ROW_GAP = 6;
    private static final int SECTION_GAP = 24;

    private final Context mContext;
    private final FaltuPalette mPalette;
    private final FaltuGrid mGrid;
    private final RecyclerView mList;
    private final Map<String, Integer> mIcons;
    private final Set<String> mSkipped;
    private final String mLastSection;
    private final int mTop;
    private final Runnable mOnChanged;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final List<View> mRows = new ArrayList<>();
    private List<String> mRowKeys = new ArrayList<>();
    private RecyclerView.Adapter<?> mObserved;

    /**
     * @param icons plain icons for the preferences, the others use their own
     * @param skipped the preferences that are shown in another way
     * @param lastSection the category that is moved to the end, if any
     * @param onChanged called some time after a preference has changed
     */
    FaltuRows(FaltuGrid grid, FaltuPalette palette, RecyclerView list, int top,
            Map<String, Integer> icons, Set<String> skipped, String lastSection,
            Runnable onChanged) {
        mContext = grid.getContext();
        mGrid = grid;
        mPalette = palette;
        mList = list;
        mTop = top;
        mIcons = icons;
        mSkipped = skipped;
        mLastSection = lastSection;
        mOnChanged = onChanged;
    }

    /** The preferences get their summaries at any time, the list is told about all of them. */
    void startListening() {
        mObserved = mList.getAdapter();
        if (mObserved != null) mObserved.registerAdapterDataObserver(this);
    }

    void stopListening() {
        mHandler.removeCallbacksAndMessages(null);
        if (mObserved != null) mObserved.unregisterAdapterDataObserver(this);
        mObserved = null;
    }

    @Override
    public void onChanged() {
        mHandler.removeCallbacks(mOnChanged);
        mHandler.postDelayed(mOnChanged, UPDATE_DELAY_MS);
    }

    @Override
    public void onItemRangeChanged(int start, int count) {
        onChanged();
    }

    @Override
    public void onItemRangeInserted(int start, int count) {
        onChanged();
    }

    @Override
    public void onItemRangeRemoved(int start, int count) {
        onChanged();
    }

    @Override
    public void onItemRangeMoved(int from, int to, int count) {
        onChanged();
    }

    private void collect(PreferenceGroup group, List<List<Preference>> out,
            List<List<Preference>> last) {
        List<Preference> section = new ArrayList<>();
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (!preference.isVisible()) continue;
            if (preference instanceof PreferenceGroup) {
                collect((PreferenceGroup) preference, out, last);
            } else if (!mSkipped.contains(key(preference))
                    && !TextUtils.isEmpty(preference.getTitle())) {
                section.add(preference);
            }
        }
        if (section.isEmpty()) return;
        (mLastSection != null && mLastSection.equals(group.getKey()) ? last : out).add(section);
    }

    void update(PreferenceScreen screen) {
        if (screen == null) return;
        List<List<Preference>> sections = new ArrayList<>();
        List<List<Preference>> last = new ArrayList<>();
        collect(screen, sections, last);
        sections.addAll(last);

        List<String> keys = new ArrayList<>();
        for (List<Preference> section : sections) {
            for (Preference preference : section) {
                keys.add(preference.getKey() + "|" + preference.getTitle() + "|"
                        + System.identityHashCode(preference) + "|"
                        + System.identityHashCode(preference.getIcon()));
            }
            keys.add("");
        }
        if (!keys.equals(mRowKeys)) {
            mRowKeys = keys;
            for (View row : mRows) mGrid.removeView(row);
            mRows.clear();
            int y = mTop;
            for (List<Preference> section : sections) {
                for (int i = 0; i < section.size(); i++) {
                    View row = createRow(section.get(i), i == 0, i == section.size() - 1);
                    mRows.add(row);
                    mGrid.add(row, 40, y, 1000, ROW_HEIGHT);
                    y += ROW_HEIGHT + ROW_GAP;
                }
                y += SECTION_GAP - ROW_GAP;
            }
        }
        int index = 0;
        for (List<Preference> section : sections) {
            for (Preference preference : section) {
                FaltuTile row = (FaltuTile) mRows.get(index++);
                row.setLabel(preference.getTitle(), isPrivate(preference)
                        ? mContext.getString(R.string.device_info_protected_single_press)
                        : preference.getSummary());
                row.setAlpha(preference.isEnabled() ? 1f : .45f);
            }
        }
    }

    /** These must not end up on a screenshot. Their dialog shows them. */
    private static boolean isPrivate(Preference preference) {
        return key(preference).startsWith("imei_info");
    }

    private static String key(Preference preference) {
        return preference.getKey() == null ? "" : preference.getKey();
    }

    private View createRow(Preference preference, boolean first, boolean last) {
        Integer plain = mIcons.get(key(preference));
        if (plain == null && isPrivate(preference)) plain = mIcons.get("imei_info");
        Drawable icon = plain != null ? mContext.getDrawable(plain) : preference.getIcon();
        if (icon != null) {
            // The list still uses the original.
            Drawable.ConstantState state = icon.getConstantState();
            if (state != null) icon = state.newDrawable(mContext.getResources()).mutate();
        }
        // The other icons bring their own colors.
        ZindaTiles.Row row = new ZindaTiles.Row(mContext, mPalette, icon,
                plain != null ? mPalette.icon : 0, first, last);
        if (preference.isSelectable()) row.setOnClickListener(v -> preference.performClick());
        if (preference.isCopyingEnabled() && !isPrivate(preference)) {
            row.setOnLongClickListener(v -> copy(preference));
        }
        return row;
    }

    private boolean copy(Preference preference) {
        CharSequence value = preference.getSummary();
        if (TextUtils.isEmpty(value)) return false;
        mContext.getSystemService(ClipboardManager.class).setPrimaryClip(
                ClipData.newPlainText(preference.getTitle(), value));
        Toast.makeText(mContext, mContext.getString(R.string.faltu_copied, preference.getTitle()),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    /** Keeps a scrolling page below the clock, on windows that don't do that themselves. */
    static void keepBelowStatusBar(View view) {
        padBelowStatusBar(view);
        view.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                v.post(() -> padBelowStatusBar(v)));
    }

    private static void padBelowStatusBar(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null) {
            insets = view.getContext().getSystemService(WindowManager.class)
                    .getCurrentWindowMetrics().getWindowInsets();
        }
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int top = Math.max(0, insets.getInsets(WindowInsets.Type.statusBars()
                | WindowInsets.Type.displayCutout()).top - location[1]);
        if (view.getPaddingTop() != top) view.setPadding(0, top, 0, 0);
        // The padding alone doesn't keep the tiles from scrolling behind the clock.
        view.setClipBounds(new Rect(0, top, view.getWidth(), view.getHeight()));
    }
}
