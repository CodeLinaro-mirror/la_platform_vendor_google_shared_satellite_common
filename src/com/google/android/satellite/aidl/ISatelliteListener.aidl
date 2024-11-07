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

package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.NTRadioTechnology;
import com.google.android.satellite.aidl.NtnSignalStrength;
import com.google.android.satellite.aidl.PointingInfo;
import com.google.android.satellite.aidl.SatelliteDatagram;
import com.google.android.satellite.aidl.SatelliteModemState;
import com.google.android.satellite.aidl.SatelliteCapabilities;

oneway interface ISatelliteListener {
    /**
     * Indicates that new datagrams have been received on the device.
     *
     * @param datagram New datagram that was received.
     * @param pendingCount Number of additional datagrams yet to be received.
     */
    void onSatelliteDatagramReceived(in SatelliteDatagram datagram, in int pendingCount);

    /**
     * Indicates that the satellite has pending datagrams for the device to be pulled.
     */
    void onPendingDatagrams();

    /**
     * Indicates that the satellite pointing input has changed.
     *
     * @param pointingInfo The current pointing info.
     */
    void onSatellitePositionChanged(in PointingInfo pointingInfo);

    /**
     * Indicates that the satellite modem state has changed.
     *
     * @param state The current satellite modem state.
     */
    void onSatelliteModemStateChanged(in SatelliteModemState state);

    /**
     * Called when NTN signal strength changes.
     *
     * @param ntnSignalStrength The new NTN signal strength.
     */
    void onNtnSignalStrengthChanged(in NtnSignalStrength ntnSignalStrength);

    /**
     * Called when satellite capabilities of the satellite service have changed.
     *
     * @param SatelliteCapabilities The current satellite capabilities.
     */
    void onSatelliteCapabilitiesChanged(in SatelliteCapabilities capabilities);

    /**
     * Called when supported state of satellite has changed
     *
     * @param supported True means satellite service is supported and false means it is not.
     */
    void onSatelliteSupportedStateChanged(in boolean supported);

    /**
     * Indicates that the satellite registration failed with following failure code
     *
     * @param causeCode the primary failure cause code of the procedure.
     *        For LTE (EMM), cause codes are TS 24.301 Sec 9.9.3.9
     */
    void onRegistrationFailure(in int causeCode);

    /**
     * Modem can send the callback with available for either in service or limited service.
     *
     * @param isAvailable True means there's terrestrial network and false means there's not.
     */
    void onTerrestrialNetworkAvailableChanged(in boolean isAvailable);

    /**
     * Called when when PSS requests a one shot metric and modem returns the result.
     *
     * @param jsonMetric The json string encapsulating modem metrics
     */
    void onModemMetricUpdate(in String jsonMetric);

    /**
     * Called when CP report certain predefined modem events and
     * pass these events to PSS for modem metric pulling.
     *
     * @param eventId The event that CP need to report to PSS
     * @param eventData The data associated with the event
     */
    void onModemMetricEvent(in int eventId, in int eventData);
}
