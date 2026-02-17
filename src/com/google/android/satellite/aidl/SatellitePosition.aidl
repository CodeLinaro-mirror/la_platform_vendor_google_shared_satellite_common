package com.google.android.satellite.aidl;

parcelable SatellitePosition {
    /**
     * The longitude of the satellite in degrees, ranging from -180 to 180 degrees
     */
    double longitudeDegree;

    /**
     * The distance from the center of the earth to the satellite, measured in kilometers
     */
    double altitudeKm;
}
