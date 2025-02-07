package com.google.android.satellite.aidl;

parcelable SatelliteSubscriptionInfo {
    /**
     * The ICC ID used for satellite attachment.
     */
    String iccId;
    /**
     * The NIDD(Non IP Data) APN to be used for carrier roaming to satellite attachment.
     */
    String niddApn;
}
