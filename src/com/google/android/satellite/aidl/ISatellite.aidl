/* Copyright (C) 2023 The Android Open Source Project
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

package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.IBooleanConsumer;
import com.google.android.satellite.aidl.IIntegerConsumer;

/**
 * Interface for vendor satellite service.
 */
oneway interface ISatellite
{
    void createSatelliteServiceProvider();
    void removeSatelliteServiceProvider();
    void requestSatelliteEnabled(in boolean enableSatellite, in boolean enableDemoMode,
            in IIntegerConsumer resultCallback);
    void requestIsSatelliteSupported(in IIntegerConsumer resultCallback,
            in IBooleanConsumer callback);

}
