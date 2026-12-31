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
import android.icu.text.MessageFormat;
import android.provider.Settings;

import com.android.internal.util.custom.PixelDeviceRepository;
import com.android.settings.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/** What is known about the fingerprint that is in use. */
public final class FingerprintInfo {
    final String model;
    final boolean beta;
    final String released;
    /** Days until the fingerprint is expected to stop working, or null if that isn't known. */
    final Long daysLeft;

    private FingerprintInfo(String model, boolean beta, String released, Long daysLeft) {
        this.model = model;
        this.beta = beta;
        this.released = released;
        this.daysLeft = daysLeft;
    }

    static FingerprintInfo read(Context context) {
        String raw = Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.SPOOF_PIF_CONFIG);
        JSONObject config;
        try {
            config = new JSONObject(raw == null || raw.isEmpty() ? "{}" : raw);
        } catch (JSONException e) {
            config = new JSONObject();
        }
        String month = config.optString("_canary_month", "");
        String date = config.optString("_canary_release_date", "");
        boolean beta = !month.isEmpty() || !date.isEmpty();
        return new FingerprintInfo(config.optString("MODEL", ""), beta, formatDate(date),
                beta ? PixelDeviceRepository.getDaysUntilExpiry(month, date) : null);
    }

    /** Returns a yyyy-MM-dd date the way the user reads it, or nothing if it isn't one. */
    public static String formatDate(String date) {
        if (date == null || date.isEmpty()) return "";
        try {
            Date parsed = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date);
            return parsed == null ? "" : DateFormat.getDateInstance(DateFormat.MEDIUM).format(
                    parsed);
        } catch (ParseException e) {
            return "";
        }
    }

    String describeTime(Context context) {
        if (daysLeft == null) return "";
        if (daysLeft <= 0) return context.getString(R.string.faltu_fingerprint_expired);
        Map<String, Object> arguments = Collections.singletonMap("count", daysLeft);
        return new MessageFormat(context.getString(R.string.faltu_fingerprint_days_left),
                context.getResources().getConfiguration().getLocales().get(0)).format(arguments);
    }

    String describe(Context context) {
        if (model.isEmpty()) return context.getString(R.string.pif_no_config);
        String time = describeTime(context);
        return time.isEmpty() ? model : model + " \u00b7 " + time;
    }
}
