/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.android.satellite;

import com.google.android.satellite.aidl.IBooleanConsumer;
import com.google.android.satellite.aidl.IIntegerConsumer;
import com.google.android.satellite.aidl.INtnSignalStrengthConsumer;
import com.google.android.satellite.aidl.ISatelliteCapabilitiesConsumer;
import com.google.android.satellite.aidl.SatelliteDatagram;
import com.google.android.satellite.aidl.SatelliteModemEnableRequestAttributes;
import com.google.android.satellite.aidl.SystemSelectionSpecifier;

import java.util.List;

public class SatelliteUtils {

    public static final class SatelliteEnabledRequest {
        public final IIntegerConsumer mErrorCallback;
        public final SatelliteModemEnableRequestAttributes mRequestAttributes;

        SatelliteEnabledRequest(SatelliteModemEnableRequestAttributes requestAttributes,
                IIntegerConsumer errorCallback) {
            this.mRequestAttributes = requestAttributes;
            this.mErrorCallback = errorCallback;
        }
    }

    public static final class SatelliteIntBoolConsumer {
        public final IIntegerConsumer mErrorCallback;
        public final IBooleanConsumer mCallback;

        SatelliteIntBoolConsumer(IIntegerConsumer errorCallback,
                                 IBooleanConsumer callback) {
            this.mErrorCallback = errorCallback;
            this.mCallback = callback;
        }
    }

    public static final class SatelliteIsEnabledRequest {
        public final IIntegerConsumer mResultCallback;
        public final IBooleanConsumer mCallback;

        SatelliteIsEnabledRequest(IIntegerConsumer resultCallback,
                                  IBooleanConsumer callback) {
            this.mResultCallback = resultCallback;
            this.mCallback = callback;
        }
    }

    public static final class SatelliteCapabilities {
        public final IIntegerConsumer mErrorCallback;
        public final ISatelliteCapabilitiesConsumer mCallback;

        SatelliteCapabilities(IIntegerConsumer errorCallback,
                              ISatelliteCapabilitiesConsumer callback) {
            this.mErrorCallback = errorCallback;
            this.mCallback = callback;
        }
    }

    public static final class SatelliteIntIntConsumer {
        public final IIntegerConsumer mErrorCallback;
        public final IIntegerConsumer mCallback;

        SatelliteIntIntConsumer(IIntegerConsumer errorCallback,
                                IIntegerConsumer callback) {
            this.mErrorCallback = errorCallback;
            this.mCallback = callback;
        }
    }

    public static class SatelliteEnabledListening {
        public final boolean mEnable;
        public final int mTimeout;
        public final IIntegerConsumer mErrorCallback;

        SatelliteEnabledListening(boolean enable, int timeout,
                                  IIntegerConsumer errorCallback) {
            this.mEnable = enable;
            this.mTimeout = timeout;
            this.mErrorCallback = errorCallback;
        }
    }

    public static class SatelliteEnableCellularMode {
        public final boolean mEnable;
        public final IIntegerConsumer mErrorCallback;

        SatelliteEnableCellularMode(boolean enable,
                                    IIntegerConsumer errorCallback) {
            this.mEnable = enable;
            this.mErrorCallback = errorCallback;
        }
    }

    public static class SatelliteSendDatagram {
        SatelliteDatagram mDatagram;
        boolean mIsEmergency;
        IIntegerConsumer mErrorCallback;

        SatelliteSendDatagram(SatelliteDatagram datagram, boolean isEmergency,
                              IIntegerConsumer errorCallback) {
            this.mDatagram = datagram;
            this.mIsEmergency = isEmergency;
            this.mErrorCallback = errorCallback;
        }
    }

    public static class SatelliteConfig {
        int mBand;
        int mEarfcnScanTimerMillis;
        int[] mEarfcnList;
        int[] mAntennaList;
        String mSatelliteId;
        double mLatitude;
        double mLongitude;
        double mAltitude;

        //UTC timestamp in millis from epoch. (When location was acquired)
        long mLocTimeMillis;
        int mSarRule;
        IBooleanConsumer mCallback;

        SatelliteConfig(int band, int earfcnScanTimerMillis, int[] earfcnList, int[] antennaList,
                String satelliteId, double latitude, double longitude, double altitude,
                long locTimeMillis, int sarRule,
                IBooleanConsumer callback) {
            this.mBand = band;
            this.mEarfcnScanTimerMillis = earfcnScanTimerMillis;
            this.mEarfcnList = earfcnList;
            this.mAntennaList = antennaList;
            this.mSatelliteId = satelliteId;
            this.mLatitude = latitude;
            this.mLongitude = longitude;
            this.mAltitude = altitude;
            this.mLocTimeMillis = locTimeMillis;
            this.mSarRule = sarRule;
            this.mCallback = callback;
        }
    }

    public static class SatelliteRequestOneShotModemMetric {
        public final boolean reset;
        public final int transactionId;

        SatelliteRequestOneShotModemMetric(boolean reset, int transactionId) {
            this.reset = reset;
            this.transactionId = transactionId;
        }
    }

    public static class SatelliteRequestSignalStrength {
        public final IIntegerConsumer mResultCallback;
        public final INtnSignalStrengthConsumer mCallback;

        SatelliteRequestSignalStrength(IIntegerConsumer resultCallback,
                INtnSignalStrengthConsumer callback) {
            this.mResultCallback = resultCallback;
            this.mCallback = callback;
        }
    }

    public static class SatelliteSetSatelliteEnabledForCarrier {
        public final int mSimSlot;
        public final boolean mSatelliteEnabled;
        public final IIntegerConsumer mCallback;

        SatelliteSetSatelliteEnabledForCarrier(int simSlot, boolean satelliteEnabled,
                IIntegerConsumer callback) {
            this.mSimSlot = simSlot;
            this.mSatelliteEnabled = satelliteEnabled;
            this.mCallback = callback;
        }
    }

    public static class SatelliteIsSatelliteEnabledForCarrier {
        public final int mSimSlot;
        public final IIntegerConsumer mResultCallback;
        public final IBooleanConsumer mCallback;

        SatelliteIsSatelliteEnabledForCarrier(int simSlot, IIntegerConsumer resultCallback,
                IBooleanConsumer callback) {
            this.mSimSlot = simSlot;
            this.mResultCallback = resultCallback;
            this.mCallback = callback;
        }
    }

    public static class SatelliteUpdateSatelliteSubscription {
        public final String mIccId;
        public final IIntegerConsumer mResultCallback;

        SatelliteUpdateSatelliteSubscription(String iccId, IIntegerConsumer resultCallback) {
            this.mIccId = iccId;
            this.mResultCallback = resultCallback;
        }
    }

    public static class SatelliteSetSatellitePlmn {
        public final int mSlotId;
        public final List<String> mCarrierPlmnList;
        public final List<String> mAllSatellitePlmnList;
        public final IIntegerConsumer mResultCallback;

        SatelliteSetSatellitePlmn(int simSlot, List<String> carrierPlmnList,
                    List<String> allSatellitePlmnList, IIntegerConsumer resultCallback) {
            this.mSlotId = simSlot;
            this.mCarrierPlmnList = carrierPlmnList;
            this.mAllSatellitePlmnList = allSatellitePlmnList;
            this.mResultCallback = resultCallback;
        }
    }

    public static class SatelliteUpdateSatellitePhoneId {
        public final String mIccId;
        public final int mPhoneId;
        public final IBooleanConsumer mCallback;

        SatelliteUpdateSatellitePhoneId(String iccId, int phoneId, IBooleanConsumer callback) {
            this.mIccId = iccId;
            this.mPhoneId = phoneId;
            this.mCallback = callback;
        }
    }

    public static class SatelliteUpdateSatelliteNiddApn {
        public final String mNiddApn;
        public final IBooleanConsumer mCallback;

        SatelliteUpdateSatelliteNiddApn(String niddApn, IBooleanConsumer callback) {
            this.mNiddApn = niddApn;
            this.mCallback = callback;
        }
    }

    public static class SatelliteUpdateSystemSelectionChannels {
        public final List<SystemSelectionSpecifier> mSystemSelectionSpecifiers;
        public final IIntegerConsumer mResultCallback;

        SatelliteUpdateSystemSelectionChannels(
                        List<SystemSelectionSpecifier> systemSelectionSpecifiers,
                        IIntegerConsumer resultCallback) {
            this.mSystemSelectionSpecifiers = systemSelectionSpecifiers;
            this.mResultCallback = resultCallback;
        }
    }
}
