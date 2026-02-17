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
import com.google.android.satellite.aidl.INtnSignalStrengthConsumer;
import com.google.android.satellite.aidl.ISatelliteCapabilitiesConsumer;
import com.google.android.satellite.aidl.ISatelliteListener;
import com.google.android.satellite.aidl.NtnSignalStrength;
import com.google.android.satellite.aidl.SatelliteDatagram;
import com.google.android.satellite.aidl.SatelliteModemEnableRequestAttributes;
import com.google.android.satellite.aidl.SystemSelectionSpecifier;

/**
 * Interface for vendor satellite service.
 */
oneway interface ISatellite
{
    const int LOGICAL_ANTENNA_0 = 0;
    const int LOGICAL_ANTENNA_1 = 1;
    const int LOGICAL_ANTENNA_2 = 2;
    const int LOGICAL_ANTENNA_3 = 3;
    void createSatelliteServiceProvider();
    void removeSatelliteServiceProvider();
    void setSatelliteListener(in ISatelliteListener listener);
    void requestSatelliteListeningEnabled(in boolean enable, in int timeout,
            in IIntegerConsumer resultCallback);
    void enableTerrestrialNetworkScanWhileSatelliteModeIsOn(in boolean enabled,
        in IIntegerConsumer errorCallback);
    void requestSatelliteEnabled(in SatelliteModemEnableRequestAttributes requestAttributes,
            in IIntegerConsumer resultCallback);
    void requestIsSatelliteEnabled(in IIntegerConsumer resultCallback,
            in IBooleanConsumer callback);
    void requestIsSatelliteSupported(in IIntegerConsumer resultCallback,
            in IBooleanConsumer callback);
    void requestSatelliteCapabilities(in IIntegerConsumer resultCallback,
            in ISatelliteCapabilitiesConsumer callback);
    void startSendingSatellitePointingInfo(in IIntegerConsumer resultCallback);
    void stopSendingSatellitePointingInfo(in IIntegerConsumer resultCallback);
    void pollPendingSatelliteDatagrams(in IIntegerConsumer resultCallback);
    void sendSatelliteDatagram(in SatelliteDatagram datagram, in boolean isEmergency,
            in IIntegerConsumer resultCallback);
    void requestSatelliteModemState(in IIntegerConsumer resultCallback,
            in IIntegerConsumer callback);
    void requestIsSatelliteCommunicationAllowedForCurrentLocation(
            in IIntegerConsumer resultCallback, in IBooleanConsumer callback);
    void requestTimeForNextSatelliteVisibility(in IIntegerConsumer resultCallback,
            in IIntegerConsumer callback);
    void updateCurrentSatelliteConfig(in int band, in int earfcnScanTimerMillis,
            in  int[] earfcnList, in int[] antennaList,
            in String satelliteId, in double latitude, in double longitude,
	    double altitude, long locTimeMillis, in int sarRule, in IBooleanConsumer callback);
    void requestSignalStrength(in IIntegerConsumer resultCallback,
            in INtnSignalStrengthConsumer callback);
    void startSendingNtnSignalStrength(in IIntegerConsumer resultCallback);
    void stopSendingNtnSignalStrength(in IIntegerConsumer resultCallback);
    void requestEfsSync(in IBooleanConsumer resultCallback);
    void requestOneShotModemMetric(in boolean reset, in int transactionId);
    void setSatellitePlmn(int simSlot, in List<String> carrierPlmnList,
            in List<String> allSatellitePlmnList, in IIntegerConsumer resultCallback);
    void setSatelliteEnabledForCarrier(int simSlot, boolean satelliteEnabled,
            in IIntegerConsumer callback);
    void requestIsSatelliteEnabledForCarrier(int simSlot, in IIntegerConsumer resultCallback,
            in IBooleanConsumer callback);
    void abortSendingSatelliteDatagrams(in IIntegerConsumer resultCallback);
    void updateSatelliteSubscription(in String iccId, in IIntegerConsumer resultCallback);
    void updateSystemSelectionChannels(in List<SystemSelectionSpecifier> systemSelectionSpecifiers,
            in IIntegerConsumer resultCallback);
    void updateSatellitePhoneId(in String iccId, in int phoneId, IBooleanConsumer callback);
    void updateSatelliteNiddApn(in String niddApn, IBooleanConsumer callback);
    void requestIsRilConnected(in IBooleanConsumer resultCallback);
    void requestSatelliteSuspended(in boolean enabled,
        in IIntegerConsumer errorCallback);
}
