package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.UUID;
import com.google.android.satellite.aidl.SatellitePosition;
import com.google.android.satellite.aidl.EarfcnRange;

parcelable SatelliteInfo {
    /**
     * Unique identification number for the satellite.
     * This ID is used to distinguish between different satellites in the network.
     */
    UUID id;

    /**
     * Position information of a geostationary satellite.
     * This includes the longitude and altitude of the satellite.
     * If the SatellitePosition is invalid,
     * longitudeDegree and altitudeKm will be represented as DOUBLE.NaN.
     */
    SatellitePosition position;

    /**
     * The frequency bands to scan.
     * Bands will be filled only if the whole band is needed.
     * Maximum length of the vector is 8.
     */
    int[] bands;

    /**
     * The supported frequency ranges. Earfcn ranges and earfcns won't overlap.
     */
    EarfcnRange[] earfcnRanges;
}
