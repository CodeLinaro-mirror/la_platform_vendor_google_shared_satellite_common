package com.google.android.satellite.aidl;

parcelable EarfcnRange {
    /**
     * The start frequency of the earfcn range and is inclusive in the range
     */
    int startEarfcn;

    /**
     * The end frequency of the earfcn range and is inclusive in the range.
     */
    int endEarfcn;
}
