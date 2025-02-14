package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.SatelliteSubscriptionInfo;

parcelable SatelliteModemEnableRequestAttributes {
    /**
     * {@code true} to enable satellite and {@code false} to disable.
     */
    boolean isEnabled;
    /**
     * {@code true} to enable demo mode and {@code false} to disable.
     */
    boolean isDemoMode;
    /**
     * {@code true} to enable emergency modeand {@code false} to disable.
     */
    boolean isEmergencyMode;
    /**
     * The subscription related info.
     */
    SatelliteSubscriptionInfo satelliteSubscriptionInfo;
}
