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

import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;

import java.util.Map;
import java.util.Set;

/**
 * Puts the chosen look on top of the page about the phone.
 *
 * <p>Works like {@link FaltuHome}: the classic list stays alive below it and handles all clicks.
 */
public final class FaltuAbout implements DefaultLifecycleObserver {
    private static final String TAG = "FaltuAbout";
    private static final long OPENED_AFTER_MS = 1500;
    private static final long UPTIME_UPDATE_MS = 30000;

    private static final String BUILD_NUMBER = "build_number";
    /** These are on the bill. */
    private static final Set<String> ON_BILL = Set.of(BUILD_NUMBER, "up_time",
            "my_device_info_header", AboutCardPreference.KEY);
    private static final Map<String, Integer> ICONS = Map.ofEntries(
            Map.entry("device_name", R.drawable.ic_settings_about_device_filled),
            Map.entry("branded_account", R.drawable.ic_settings_accounts_and_backup_filled),
            Map.entry("radio_info_settings", R.drawable.ic_settings_wireless_filled),
            Map.entry("sim_status", R.drawable.ic_sim_card),
            Map.entry("sim_status1", R.drawable.ic_sim_card),
            Map.entry("sim_status2", R.drawable.ic_sim_card),
            Map.entry("device_model", R.drawable.ic_devices_other_filled),
            Map.entry("eid_info", R.drawable.ic_sim_card_download),
            Map.entry("imei_info", R.drawable.ic_fingerprint),
            Map.entry("firmware_version", R.drawable.ic_android),
            Map.entry("battery_info", R.drawable.ic_settings_battery_filled),
            Map.entry("wifi_ip_address", R.drawable.ic_settings_language),
            Map.entry("saved_accesspoints_wifi_mac_address",
                    R.drawable.ic_settings_wireless_filled),
            Map.entry("wifi_mac_address", R.drawable.ic_settings_wireless_filled),
            Map.entry("bt_address", R.drawable.ic_settings_bluetooth),
            Map.entry("manual", R.drawable.ic_help_filled),
            Map.entry("device_feedback", R.drawable.ic_feedback),
            Map.entry("fcc_equipment_id", R.drawable.ic_info),
            Map.entry("legal_container", R.drawable.ic_article),
            Map.entry("regulatory_info", R.drawable.ic_article),
            Map.entry("safety_info", R.drawable.ic_article));

    private final PreferenceFragmentCompat mFragment;
    private final FragmentActivity mActivity;
    private final RecyclerView mList;
    private final FaltuPalette mPalette;
    private final FaltuGrid mGrid;
    private final ScrollView mScroll;
    private final FaltuRows mRows;
    private final AboutTiles.Bill mBill;
    private final int mLook;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private boolean mResumed;

    /** Shows the look on the page. The classic list is left alone if anything goes wrong. */
    public static void attach(@NonNull PreferenceFragmentCompat fragment) {
        FragmentActivity activity = fragment.requireActivity();
        RecyclerView list = fragment.getListView();
        int look = FaltuLook.get(activity);
        fragment.getViewLifecycleOwner().getLifecycle().addObserver(
                new FaltuHome.LookWatcher(activity, look));
        if (look == FaltuLook.CLASSIC || !(list.getParent() instanceof ViewGroup)
                || !FaltuLook.beginOpening(activity)) {
            addCard(fragment);
            return;
        }
        ViewGroup parent = (ViewGroup) list.getParent();
        FaltuAbout about = null;
        try {
            about = new FaltuAbout(fragment, activity, list, look);
            parent.addView(about.mScroll, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            about.takeOver();
            fragment.getViewLifecycleOwner().getLifecycle().addObserver(about);
        } catch (RuntimeException e) {
            Log.e(TAG, "Can't show the look, using the classic list", e);
            if (about != null) parent.removeView(about.mScroll);
            list.setVisibility(View.VISIBLE);
            FaltuHome.setVisibility(activity, R.id.app_bar, View.VISIBLE);
            FaltuLook.set(activity, FaltuLook.CLASSIC);
        }
    }

    private static void addCard(PreferenceFragmentCompat fragment) {
        PreferenceScreen screen = fragment.getPreferenceScreen();
        if (screen != null && screen.findPreference(AboutCardPreference.KEY) == null) {
            screen.addPreference(new AboutCardPreference(screen.getContext()));
        }
    }

    private FaltuAbout(PreferenceFragmentCompat fragment, FragmentActivity activity,
            RecyclerView list, int look) {
        mFragment = fragment;
        mActivity = activity;
        mList = list;
        mLook = look;
        mPalette = FaltuPalette.of(activity);
        mGrid = new FaltuGrid(activity);

        ZindaTiles.IconButton back = new ZindaTiles.IconButton(activity, mPalette,
                R.drawable.ic_arrow_back, activity.getString(R.string.faltu_back));
        back.mRadius = 50;
        back.setOnClickListener(v -> activity.getOnBackPressedDispatcher().onBackPressed());
        mGrid.add(back, 50, 40, 100, 100);
        mGrid.add(new PlaygroundTiles.PageTitle(activity, mPalette,
                activity.getString(R.string.about_settings)), 190, 40, 840, 100);

        int top = FaltuActivity.TOP;
        mBill = new AboutTiles.Bill(activity, mPalette);
        mGrid.add(mBill, 40, top, AboutTiles.BILL_WIDTH, AboutTiles.BILL_HEIGHT);
        AboutTiles.Barcode barcode = new AboutTiles.Barcode(activity);
        barcode.setRotation(AboutTiles.TILT);
        barcode.setLabel(activity.getString(R.string.build_number), Build.DISPLAY);
        barcode.setOnClickListener(v -> {
            Preference preference = mFragment.findPreference(BUILD_NUMBER);
            if (preference != null) preference.performClick();
        });
        mGrid.add(barcode, 40 + 100, top + AboutTiles.BARCODE_TOP,
                AboutTiles.BILL_WIDTH - 200, AboutTiles.BARCODE_HEIGHT - 30);

        mRows = new FaltuRows(mGrid, mPalette, list, top + AboutTiles.BILL_HEIGHT + 24, ICONS,
                ON_BILL, "legal_category", this::updateIfResumed);
        mScroll = new ScrollView(activity);
        mScroll.setVerticalScrollBarEnabled(false);
        mScroll.setBackgroundColor(mPalette.page);
        mScroll.addView(mGrid, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        updateBill();
        mRows.update(fragment.getPreferenceScreen());
    }

    private void takeOver() {
        mList.setVisibility(View.GONE);
        FaltuHome.setVisibility(mActivity, R.id.app_bar, View.GONE);
        FaltuRows.keepBelowStatusBar(mScroll);
        View root = mActivity.findViewById(android.R.id.content);
        if (root != null) root.setBackgroundColor(mPalette.page);
        mActivity.getWindow().getDecorView().setBackgroundColor(mPalette.page);
    }

    private void updateBill() {
        mBill.setLines(Build.DISPLAY,
                "Version", FaltuVersion.faltu(),
                "Phone", Build.MODEL,
                "Chip", FaltuVersion.chip(),
                "Android", FaltuVersion.android(),
                "Security patch", FaltuVersion.securityPatch(),
                "Kernel", FaltuVersion.kernel(),
                "Awake for", FaltuVersion.uptime(SystemClock.elapsedRealtime()));
    }

    private void updateUptime() {
        updateBill();
        mHandler.postDelayed(this::updateUptime, UPTIME_UPDATE_MS);
    }

    private void updateIfResumed() {
        if (mResumed && mFragment.isAdded()) mRows.update(mFragment.getPreferenceScreen());
    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {
        if (FaltuLook.get(mActivity) != mLook) return;
        mResumed = true;
        mRows.startListening();
        updateIfResumed();
        updateUptime();
        mHandler.postDelayed(() -> FaltuLook.finishOpening(mActivity), OPENED_AFTER_MS);
    }

    @Override
    public void onPause(@NonNull LifecycleOwner owner) {
        if (!mResumed) return;
        mResumed = false;
        mHandler.removeCallbacksAndMessages(null);
        mRows.stopListening();
        FaltuLook.finishOpening(mActivity);
    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        // It may be closed without having been shown, which isn't a crash either.
        FaltuLook.finishOpening(mActivity);
    }
}
