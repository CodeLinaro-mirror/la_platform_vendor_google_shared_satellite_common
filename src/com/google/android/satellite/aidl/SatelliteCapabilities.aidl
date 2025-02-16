package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.NTRadioTechnology;
import com.google.android.satellite.aidl.AntennaPosition;

parcelable SatelliteCapabilities {
    /**
     * List of technologies supported by the satellite modem.
     */
    NTRadioTechnology[] supportedRadioTechnologies;

    /**
     * Whether UE needs to point to a satellite to send and receive data.
     */
    boolean isPointingRequired;

    /**
     * The maximum number of bytes per datagram that can be sent over satellite.
     */
    int maxBytesPerOutgoingDatagram;

    /**
     * Keys which are used to fill mAntennaPositionMap.
     */
    int[] antennaPositionKeys;

    /**
     * Antenna Position for different display modes received from satellite modem.
     */
    AntennaPosition[] antennaPositionValues;
}
