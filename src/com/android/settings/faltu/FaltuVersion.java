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
import android.os.SystemProperties;
import android.system.Os;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** The versions of everything that is on the bill. */
final class FaltuVersion {
    private static final Pattern NUMBER = Pattern.compile("\\d+(\\.\\d+)*");

    private FaltuVersion() {}

    static String faltu() {
        String version = SystemProperties.get("ro.custom.faltu_version", "");
        return version.isEmpty() ? SystemProperties.get("ro.custom.build.date", "-") : version;
    }

    static String android() {
        // The second release of a year has a minor SDK version of its own.
        boolean second = Build.getMinorSdkVersion(Build.VERSION.SDK_INT_FULL) > 0;
        return Build.VERSION.RELEASE_OR_PREVIEW_DISPLAY + (second ? " QPR2" : "");
    }

    static String chip() {
        // The names people know them by. Other chips are shown by their number.
        if ("SM6375".equalsIgnoreCase(Build.SOC_MODEL)) return "Snapdragon 695";
        return Build.UNKNOWN.equals(Build.SOC_MODEL) ? Build.HARDWARE : Build.SOC_MODEL;
    }

    static String kernel() {
        Matcher matcher = NUMBER.matcher(Os.uname().release);
        return matcher.find() ? matcher.group() : "-";
    }

    static String securityPatch() {
        try {
            Date date = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(
                    Build.VERSION.SECURITY_PATCH);
            // The bill is in English, and its typeface only has Latin characters.
            return date == null ? "-" : new SimpleDateFormat("d MMM yyyy", Locale.US).format(date);
        } catch (ParseException e) {
            return Build.VERSION.SECURITY_PATCH.isEmpty() ? "-" : Build.VERSION.SECURITY_PATCH;
        }
    }

    static String uptime(long millis) {
        long minutes = millis / 60000;
        long days = minutes / (24 * 60);
        long hours = minutes / 60 % 24;
        if (days > 0) return days + " d " + hours + " h";
        return hours > 0 ? hours + " h " + minutes % 60 + " min" : minutes + " min";
    }
}
