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
import android.app.Activity;
import android.app.WallpaperManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.hardware.display.DisplayManager;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.BatteryManager;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.os.UserManager;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;
import android.text.TextUtils;
import android.text.format.Formatter;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import androidx.recyclerview.widget.RecyclerView;

import com.android.settings.R;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Puts the chosen look on top of the classic home page.
 *
 * <p>The classic list stays alive below it: the tiles take their names, availability and clicks
 * from its preferences, so everything that works in the list keeps working here.
 */
public final class FaltuHome implements DefaultLifecycleObserver {
    private static final String TAG = "FaltuHome";
    private static final long OPENED_AFTER_MS = 1500;
    private static final long UPDATE_DELAY_MS = 100;

    private static final String NETWORK = "top_level_network";
    private static final String BATTERY = "top_level_battery";
    private static final String SOUND = "top_level_sound";
    private static final String DISPLAY = "top_level_display";
    private static final String WALLPAPER = "top_level_wallpaper";
    private static final String PLAYGROUND = "top_level_playground";
    private static final String STORAGE = "top_level_storage";
    private static final String APPS = "top_level_apps";
    private static final String ALERTS = "top_level_notifications";
    private static final Set<String> TILES = new HashSet<>(Arrays.asList(NETWORK, BATTERY, SOUND,
            DISPLAY, WALLPAPER, PLAYGROUND, STORAGE, APPS, ALERTS));

    /** The icons in the list are drawn on colored shapes, these are the same ones without them. */
    private static final Map<String, Integer> ICONS = Map.ofEntries(
            Map.entry("top_level_connected_devices", R.drawable.ic_devices_other_filled),
            Map.entry("top_level_priority_modes",
                    com.android.internal.R.drawable.ic_zen_priority_modes),
            Map.entry("top_level_system", R.drawable.ic_settings_system_dashboard_filled),
            Map.entry("top_level_about_device", R.drawable.ic_settings_about_device_filled),
            Map.entry("top_level_safety_center", R.drawable.ic_settings_safety_center_filled),
            Map.entry("top_level_security", R.drawable.ic_settings_security_filled),
            Map.entry("top_level_privacy", R.drawable.ic_settings_privacy_filled),
            Map.entry("top_level_location", R.drawable.ic_settings_location_filled),
            Map.entry("top_level_accounts", R.drawable.ic_settings_passwords_filled),
            Map.entry("top_level_accounts_and_backup",
                    R.drawable.ic_settings_accounts_and_backup_filled),
            Map.entry("top_level_supervision", R.drawable.ic_account_child_invert),
            Map.entry("top_level_emergency", R.drawable.ic_settings_emergency_filled),
            Map.entry("top_level_accessibility", R.drawable.ic_settings_accessibility_filled),
            Map.entry("top_level_support", R.drawable.ic_help_filled));

    private static final int ROWS_TOP = 1882;
    private static final int ROW_HEIGHT = 158;
    private static final int ROW_GAP = 6;

    private final PreferenceFragmentCompat mFragment;
    private final Activity mActivity;
    private final FaltuPalette mPalette;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final FaltuGrid mGrid;
    private final RecyclerView mList;
    private final int mLook;
    private final Map<String, FaltuTile> mTiles = new HashMap<>();
    private final List<View> mRows = new ArrayList<>();
    private List<String> mRowKeys = new ArrayList<>();
    private boolean mResumed;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) {
                updateBattery(intent);
            } else {
                updateSound();
            }
        }
    };

    private final Runnable mUpdate = this::updateIfResumed;

    /** The preferences get their summaries at any time, the list is told about all of them. */
    private final RecyclerView.AdapterDataObserver mListObserver =
            new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    mHandler.removeCallbacks(mUpdate);
                    mHandler.postDelayed(mUpdate, UPDATE_DELAY_MS);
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
            };
    private RecyclerView.Adapter<?> mObserved;

    private final DisplayManager.DisplayListener mDisplayListener =
            new DisplayManager.DisplayListener() {
                @Override
                public void onDisplayAdded(int displayId) {}

                @Override
                public void onDisplayRemoved(int displayId) {}

                @Override
                public void onDisplayChanged(int displayId) {
                    updateBrightness();
                }
            };

    private final ConnectivityManager.NetworkCallback mNetworkCallback =
            new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull android.net.Network network) {
                    updateNetwork();
                }

                @Override
                public void onLost(@NonNull android.net.Network network) {
                    updateNetwork();
                }

                @Override
                public void onCapabilitiesChanged(@NonNull android.net.Network network,
                        @NonNull NetworkCapabilities capabilities) {
                    updateNetwork();
                }
            };

    /** Shows the look on the home page. The classic list is left alone if anything goes wrong. */
    public static void attach(@NonNull PreferenceFragmentCompat fragment) {
        Activity activity = fragment.requireActivity();
        RecyclerView list = fragment.getListView();
        int look = FaltuLook.get(activity);
        fragment.getViewLifecycleOwner().getLifecycle().addObserver(
                new LookWatcher(activity, look));
        ViewGroup content = activity.findViewById(R.id.main_content);
        if (look == FaltuLook.CLASSIC || content == null) return;
        if (!FaltuLook.beginOpening(activity)) return;
        FaltuHome home = null;
        try {
            home = new FaltuHome(fragment, activity, list, look);
            content.addView(home.mGrid, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            home.takeOver();
            fragment.getViewLifecycleOwner().getLifecycle().addObserver(home);
        } catch (RuntimeException e) {
            Log.e(TAG, "Can't show the look, using the classic list", e);
            if (home != null) content.removeView(home.mGrid);
            list.setVisibility(View.VISIBLE);
            setVisibility(activity, R.id.app_bar, View.VISIBLE);
            FaltuLook.set(activity, FaltuLook.CLASSIC);
        }
    }

    /** Opens the home page again after another look was chosen. */
    private static final class LookWatcher implements DefaultLifecycleObserver {
        private final Activity mActivity;
        private final int mLook;

        LookWatcher(Activity activity, int look) {
            mActivity = activity;
            mLook = look;
        }

        @Override
        public void onResume(@NonNull LifecycleOwner owner) {
            if (FaltuLook.get(mActivity) != mLook) mActivity.recreate();
        }
    }

    private static void setVisibility(Activity activity, int id, int visibility) {
        View view = activity.findViewById(id);
        if (view != null) view.setVisibility(visibility);
    }

    private FaltuHome(PreferenceFragmentCompat fragment, Activity activity, RecyclerView list,
            int look) {
        mFragment = fragment;
        mActivity = activity;
        mList = list;
        mLook = look;
        mPalette = FaltuPalette.of(activity);
        mGrid = new FaltuGrid(activity);
        buildTiles();
        updateFromPreferences();
    }

    private void takeOver() {
        mList.setVisibility(View.GONE);
        setVisibility(mActivity, R.id.app_bar, View.GONE);
        // These are made visible again when a suggestion has been loaded.
        for (int id : new int[] {R.id.suggestion_content, R.id.contextual_cards_content}) {
            View cards = mActivity.findViewById(id);
            if (cards != null) cards.getLayoutParams().height = 0;
        }
        View scroll = mActivity.findViewById(R.id.main_content_scrollable_container);
        if (scroll != null) {
            // Without the app bar, the tiles would scroll below the clock.
            padBelowStatusBar(scroll);
            scroll.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) ->
                    v.post(() -> padBelowStatusBar(v)));
        }
        // The list hides a part of its padding below the search bar.
        View container = mActivity.findViewById(R.id.homepage_container);
        if (container != null
                && container.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) container.getLayoutParams()).topMargin = 0;
        }
        View root = mActivity.findViewById(android.R.id.content);
        if (root != null) root.setBackgroundColor(mPalette.page);
        mActivity.getWindow().getDecorView().setBackgroundColor(mPalette.page);
    }

    private static void padBelowStatusBar(View view) {
        WindowInsets insets = view.getRootWindowInsets();
        if (insets == null) {
            insets = view.getContext().getSystemService(WindowManager.class)
                    .getCurrentWindowMetrics().getWindowInsets();
        }
        int top = insets.getInsets(
                WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
        if (view.getPaddingTop() != top) view.setPadding(0, top, 0, 0);
    }

    private void buildTiles() {
        ZindaTiles.Name name = new ZindaTiles.Name(mActivity, mPalette);
        mGrid.add(name, 56, 40, 760, 108);
        View searchBar = mActivity.findViewById(R.id.search_action_bar);
        if (searchBar != null && searchBar.hasOnClickListeners()) {
            ZindaTiles.IconButton search = new ZindaTiles.IconButton(mActivity, mPalette,
                    R.drawable.ic_homepage_search, mActivity.getString(R.string.faltu_search));
            search.setOnClickListener(v -> searchBar.performClick());
            mGrid.add(search, 932, 36, 108, 108);
        }

        addTile(BATTERY, new ZindaTiles.Battery(mActivity), 40, 208, 488, 620);
        addTile(NETWORK, new ZindaTiles.Network(mActivity), 552, 208, 488, 298);
        addTile(SOUND, new ZindaTiles.Sound(mActivity), 552, 530, 488, 298);
        addTile(DISPLAY, new ZindaTiles.Display(mActivity, mPalette, this::setBrightness),
                40, 852, 1000, 170);
        addTile(WALLPAPER, new ZindaTiles.Wallpaper(mActivity), 40, 1046, 326, 470);
        addTile(PLAYGROUND, new ZindaTiles.Playground(mActivity), 390, 1046, 650, 470);
        addTile(STORAGE, new ZindaTiles.Storage(mActivity, mPalette), 40, 1540, 318, 318);
        addTile(APPS, new ZindaTiles.Apps(mActivity), 381, 1540, 318, 318);
        addTile(ALERTS, new ZindaTiles.Alerts(mActivity), 722, 1540, 318, 318);
    }

    private void addTile(String key, FaltuTile tile, int x, int y, int w, int h) {
        tile.setOnClickListener(v -> open(key));
        mTiles.put(key, tile);
        mGrid.add(tile, x, y, w, h);
    }

    private void open(String key) {
        Preference preference = mFragment.findPreference(key);
        if (preference != null) preference.performClick();
    }

    /** The short names only exist in English, everyone else gets the translated ones. */
    private CharSequence title(Preference preference, int shortName) {
        boolean english = "en".equals(mActivity.getResources().getConfiguration().getLocales()
                .get(0).getLanguage());
        if (english || preference == null || TextUtils.isEmpty(preference.getTitle())) {
            return mActivity.getString(shortName);
        }
        return preference.getTitle();
    }

    private void updateFromPreferences() {
        label(SOUND, R.string.faltu_tile_sound, null);
        label(DISPLAY, R.string.faltu_tile_display, null);
        label(WALLPAPER, R.string.faltu_tile_wallpaper, null);
        label(PLAYGROUND, R.string.faltu_playground_title,
                mActivity.getString(R.string.faltu_playground_tile_summary));
        label(STORAGE, R.string.faltu_tile_storage, null);
        label(APPS, R.string.faltu_tile_apps, null);
        label(ALERTS, R.string.faltu_tile_alerts, null);
        Preference battery = mFragment.findPreference(BATTERY);
        label(BATTERY, R.string.faltu_tile_battery, battery == null ? null : battery.getSummary());
        for (Map.Entry<String, FaltuTile> entry : mTiles.entrySet()) {
            Preference preference = mFragment.findPreference(entry.getKey());
            boolean usable = preference != null && preference.isVisible()
                    && preference.isEnabled();
            // A preference that was disabled by an admin explains why when it is clicked.
            entry.getValue().setClickable(preference != null && preference.isVisible());
            entry.getValue().setAlpha(usable ? 1f : .45f);
        }
        updateRows();
    }

    private void label(String key, int shortName, CharSequence summary) {
        FaltuTile tile = mTiles.get(key);
        if (tile != null) tile.setLabel(title(mFragment.findPreference(key), shortName), summary);
    }

    private static void collect(PreferenceGroup group, List<List<Preference>> out) {
        List<Preference> section = new ArrayList<>();
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference preference = group.getPreference(i);
            if (!preference.isVisible()) continue;
            if (preference instanceof PreferenceGroup) {
                collect((PreferenceGroup) preference, out);
            } else if (!TILES.contains(preference.getKey())
                    && !TextUtils.isEmpty(preference.getTitle())) {
                section.add(preference);
            }
        }
        if (!section.isEmpty()) out.add(section);
    }

    private void updateRows() {
        if (mFragment.getPreferenceScreen() == null) return;
        List<List<Preference>> sections = new ArrayList<>();
        collect(mFragment.getPreferenceScreen(), sections);

        List<String> keys = new ArrayList<>();
        for (List<Preference> section : sections) {
            for (Preference preference : section) {
                keys.add(preference.getKey() + "|" + preference.getTitle() + "|"
                        + System.identityHashCode(preference.getIcon()));
            }
            keys.add("");
        }
        if (!keys.equals(mRowKeys)) {
            mRowKeys = keys;
            for (View row : mRows) mGrid.removeView(row);
            mRows.clear();
            int y = ROWS_TOP;
            for (List<Preference> section : sections) {
                for (int i = 0; i < section.size(); i++) {
                    Preference preference = section.get(i);
                    ZindaTiles.Row row = createRow(preference, i == 0, i == section.size() - 1);
                    mRows.add(row);
                    mGrid.add(row, 40, y, 1000, ROW_HEIGHT);
                    y += ROW_HEIGHT + ROW_GAP;
                }
                y += 24 - ROW_GAP;
            }
        }
        int index = 0;
        for (List<Preference> section : sections) {
            for (Preference preference : section) {
                FaltuTile row = (FaltuTile) mRows.get(index++);
                row.setLabel(preference.getTitle(), preference.getSummary());
                row.setAlpha(preference.isEnabled() ? 1f : .45f);
            }
        }
    }

    private ZindaTiles.Row createRow(Preference preference, boolean first, boolean last) {
        Integer plain = ICONS.get(preference.getKey());
        Drawable icon = plain != null ? mActivity.getDrawable(plain) : preference.getIcon();
        if (icon != null) {
            // The list still uses the original.
            Drawable.ConstantState state = icon.getConstantState();
            if (state != null) icon = state.newDrawable(mActivity.getResources()).mutate();
        }
        // The other icons bring their own colors.
        ZindaTiles.Row row = new ZindaTiles.Row(mActivity, mPalette, icon,
                plain != null ? FaltuPalette.ORANGE : 0, first, last);
        row.setOnClickListener(v -> preference.performClick());
        return row;
    }

    @Override
    public void onResume(@NonNull LifecycleOwner owner) {
        if (FaltuLook.get(mActivity) != mLook) return;
        mResumed = true;
        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(AudioManager.VOLUME_CHANGED_ACTION);
        Intent battery = mActivity.registerReceiver(mReceiver, filter,
                Context.RECEIVER_NOT_EXPORTED);
        if (battery != null) updateBattery(battery);
        mActivity.getSystemService(DisplayManager.class).registerDisplayListener(mDisplayListener,
                mHandler, DisplayManager.EVENT_TYPE_DISPLAY_BRIGHTNESS);
        mActivity.getSystemService(ConnectivityManager.class).registerDefaultNetworkCallback(
                mNetworkCallback, mHandler);
        updateNetwork();
        updateSound();
        updateBrightness();
        updateFromPreferences();
        loadInBackground();
        mObserved = mList.getAdapter();
        if (mObserved != null) mObserved.registerAdapterDataObserver(mListObserver);
        mHandler.postDelayed(() -> FaltuLook.finishOpening(mActivity), OPENED_AFTER_MS);
    }

    @Override
    public void onPause(@NonNull LifecycleOwner owner) {
        if (!mResumed) return;
        mResumed = false;
        mHandler.removeCallbacksAndMessages(null);
        FaltuLook.finishOpening(mActivity);
        if (mObserved != null) mObserved.unregisterAdapterDataObserver(mListObserver);
        mActivity.unregisterReceiver(mReceiver);
        mActivity.getSystemService(DisplayManager.class).unregisterDisplayListener(
                mDisplayListener);
        mActivity.getSystemService(ConnectivityManager.class).unregisterNetworkCallback(
                mNetworkCallback);
    }

    @Override
    public void onDestroy(@NonNull LifecycleOwner owner) {
        // It may be closed without having been shown, which isn't a crash either.
        FaltuLook.finishOpening(mActivity);
    }

    private void updateIfResumed() {
        if (mResumed && mFragment.isAdded()) updateFromPreferences();
    }

    private void updateBattery(Intent intent) {
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        boolean plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
        if (level < 0 || scale <= 0) return;
        ((ZindaTiles.Battery) mTiles.get(BATTERY)).setBattery(level * 100 / scale, plugged);
    }

    private void updateSound() {
        AudioManager audio = mActivity.getSystemService(AudioManager.class);
        int max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        if (max <= 0) return;
        ((ZindaTiles.Sound) mTiles.get(SOUND)).setVolume(
                audio.getStreamVolume(AudioManager.STREAM_MUSIC) / (float) max);
    }

    private int displayId() {
        Display display = mActivity.getDisplay();
        return display == null ? Display.DEFAULT_DISPLAY : display.getDisplayId();
    }

    private void updateBrightness() {
        ZindaTiles.Display tile = (ZindaTiles.Display) mTiles.get(DISPLAY);
        if (tile.isDragging()) return;
        tile.setAdjustable(!mActivity.getSystemService(UserManager.class).hasUserRestriction(
                UserManager.DISALLOW_CONFIG_BRIGHTNESS));
        float percent = mActivity.getSystemService(DisplayManager.class).getBrightness(
                displayId(), DisplayManager.BRIGHTNESS_UNIT_PERCENTAGE);
        if (percent >= 0) tile.setBrightness(percent / 100f);
    }

    private void setBrightness(float value) {
        mActivity.getSystemService(DisplayManager.class).setBrightness(displayId(), value * 100f,
                DisplayManager.BRIGHTNESS_UNIT_PERCENTAGE);
    }

    private void updateNetwork() {
        Preference preference = mFragment.findPreference(NETWORK);
        CharSequence state = networkName();
        if (TextUtils.isEmpty(state) && preference != null) state = preference.getSummary();
        label(NETWORK, R.string.faltu_tile_internet, state);
    }

    private CharSequence networkName() {
        ConnectivityManager connectivity = mActivity.getSystemService(ConnectivityManager.class);
        NetworkCapabilities capabilities =
                connectivity.getNetworkCapabilities(connectivity.getActiveNetwork());
        if (capabilities == null) return mActivity.getString(R.string.faltu_offline);
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
            WifiInfo info = mActivity.getSystemService(WifiManager.class).getConnectionInfo();
            String ssid = info == null ? null : info.getSSID();
            if (TextUtils.isEmpty(ssid) || WifiManager.UNKNOWN_SSID.equals(ssid)) {
                return mActivity.getString(R.string.faltu_wifi);
            }
            return ssid.length() > 1 && ssid.startsWith("\"") && ssid.endsWith("\"")
                    ? ssid.substring(1, ssid.length() - 1) : ssid;
        }
        if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            TelephonyManager telephony = mActivity.getSystemService(TelephonyManager.class);
            return telephony == null ? null : telephony.createForSubscriptionId(
                    SubscriptionManager.getDefaultDataSubscriptionId()).getNetworkOperatorName();
        }
        return null;
    }

    private void loadInBackground() {
        Context app = mActivity.getApplicationContext();
        new Thread(() -> {
            StatFs stat = new StatFs(Environment.getDataDirectory().getPath());
            long total = stat.getTotalBytes();
            long free = stat.getAvailableBytes();
            float used = total <= 0 ? 0 : 1f - free / (float) total;
            String text = Formatter.formatShortFileSize(app, free);
            Bitmap wallpaper = loadWallpaper(app);
            mHandler.post(() -> {
                if (!mResumed) return;
                ((ZindaTiles.Storage) mTiles.get(STORAGE)).setStorage(used, text);
                if (wallpaper != null) {
                    ((ZindaTiles.Wallpaper) mTiles.get(WALLPAPER)).setBitmap(wallpaper);
                }
            });
        }, "faltu-home").start();
    }

    private static Bitmap loadWallpaper(Context context) {
        try {
            WallpaperManager manager = WallpaperManager.getInstance(context);
            // A live wallpaper has no picture of its own.
            if (manager.getWallpaperInfo() != null) return null;
            Drawable drawable = manager.getDrawable();
            if (drawable == null || drawable.getIntrinsicWidth() <= 0
                    || drawable.getIntrinsicHeight() <= 0) {
                return null;
            }
            int width = 400;
            int height = Math.min(1200,
                    width * drawable.getIntrinsicHeight() / drawable.getIntrinsicWidth());
            Bitmap bitmap = Bitmap.createBitmap(width, Math.max(1, height),
                    Bitmap.Config.ARGB_8888);
            drawable.setBounds(0, 0, bitmap.getWidth(), bitmap.getHeight());
            drawable.draw(new Canvas(bitmap));
            manager.forgetLoadedWallpaper();
            return bitmap;
        } catch (RuntimeException e) {
            Log.w(TAG, "Can't read the wallpaper", e);
            return null;
        }
    }
}
