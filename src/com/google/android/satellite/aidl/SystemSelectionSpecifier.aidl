package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.SatelliteInfo;

parcelable SystemSelectionSpecifier {
    /**
     * Network plmn associated with channel information.
     * This value is populated from the first item in the {@link #mMccMncs} field if provided,
     * for backward compatibility.
     * This field is optional. The default value is an empty string.
     * @deprecated Use the {@link #mMccMncs} field instead.
     */
    String mMccMnc;

    /**
     * The frequency bands to scan.
     * Bands will be filled only if the whole band is needed.
     * Maximum length of the vector is 8.
     * The values are populated from the mBands array within the SatelliteInfo[] array, which is
     * included in the SystemSelectionSpecifier, for backward compatibility.
     * This field is optional. The default value is an empty array.
     * @deprecated Use the bands field inside {@link #satelliteInfos} instead.
     */
    int[] mBands;

    /**
     * The radio channels to scan as defined in 3GPP TS 25.101 and 36.101.
     * The values are populated from the earfcns defined in the EarfcnRange[] array inside
     * SatelliteInfo[], which is included in the SystemSelectionSpecifier, for backward
     * compatibility.
     * Maximum length of the vector is 32.
     * This field is optional. The default value is an empty array.
     */
    int[] mEarfcs;

    /**
     * The list of satellites configured for the current location.
     * This field is optional. The default value is an empty array.
     */
    SatelliteInfo[] satelliteInfos;

    /**
     * The list of tag IDs associated with the current location.
     * This field is optional and empty by default.
     */
    int[] tagIds;

    /**
     * The ICC ID of the satellite subscription.
     * This field is optional. The default value is an empty string.
     */
    String mIccId;

    /**
     * Satellite PLMNs supported by a carrier associated with the satellite subscription.
     * This field is optional. The default value is an empty array.
     */
    String[] mMccMncs;
}
