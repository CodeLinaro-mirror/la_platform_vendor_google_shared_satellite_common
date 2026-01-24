package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.SatelliteInfo;

parcelable SystemSelectionSpecifier {
    /** Network plmn associated with channel information. */
    String mMccMnc;

    /**
     * The frequency bands to scan. Bands and earfcns won't overlap.
     * Bands will be filled only if the whole band is needed.
     * Maximum length of the vector is 8.
     */
    int[] mBands;

    /**
     * The radio channels to scan as defined in 3GPP TS 25.101 and 36.101.
     * Maximum length of the vector is 32.
     */
    int[] mEarfcs;

    /* The list of satellites configured for the current location */
    SatelliteInfo[] satelliteInfos;

    /* The list of tag IDs associated with the current location */
    int[] tagIds;
}
