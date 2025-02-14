package com.google.android.satellite.aidl;

import com.google.android.satellite.aidl.SatelliteCapabilities;

/**
 * Consumer pattern for a request that receives a SatelliteCapabilities from the SatelliteService.
 */
oneway interface ISatelliteCapabilitiesConsumer {
    void accept(in SatelliteCapabilities result);
}