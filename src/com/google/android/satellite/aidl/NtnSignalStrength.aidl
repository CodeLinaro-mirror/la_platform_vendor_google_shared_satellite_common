package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.NtnSignalStrengthLevel;

parcelable NtnSignalStrength {
    /**
     * Non-terrestrial signal strength. The value represents the level of signal strength which can
     * be translated to the number of signal bars.
     */
    NtnSignalStrengthLevel signalStrengthLevel;
}
