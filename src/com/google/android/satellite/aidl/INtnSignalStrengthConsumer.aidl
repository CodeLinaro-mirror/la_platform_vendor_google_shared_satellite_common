package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.NtnSignalStrength;

/**
 * Consumer pattern for a request that receives the signal strength of non-terrestrial network from
 * the SatelliteService.
 */
oneway interface INtnSignalStrengthConsumer {
    void accept(in NtnSignalStrength result);
}
