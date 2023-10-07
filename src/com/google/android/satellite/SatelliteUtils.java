/*
 * Copyright (C) 2023 The Android Open Source Project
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

package com.google.android.satellite;

import com.google.android.satellite.aidl.IBooleanConsumer;
import com.google.android.satellite.aidl.IIntegerConsumer;

public class SatelliteUtils {

    public static final class SatelliteEnabledRequest {
        public final IIntegerConsumer mErrorCallback;
        public final boolean mEnableSatellite;
        public final boolean mEnableDemoMode;

        SatelliteEnabledRequest(
                boolean enableSatellite, boolean enableDemoMode, IIntegerConsumer errorCallback) {
            this.mEnableSatellite = enableSatellite;
            this.mEnableDemoMode = enableDemoMode;
            this.mErrorCallback = errorCallback;
        }
    }

    public static final class SatelliteIsSupportedRequest {
        public final IIntegerConsumer mErrorCallback;
        public final IBooleanConsumer mCallback;

        SatelliteIsSupportedRequest(IIntegerConsumer errorCallback, IBooleanConsumer callback) {
            this.mErrorCallback = errorCallback;
            this.mCallback = callback;
        }
    }
}
