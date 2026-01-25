package com.google.android.satellite;

import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;
import com.google.android.satellite.SatelliteUtils.SatelliteCapabilities;
import com.google.android.satellite.SatelliteUtils.SatelliteConfig;
import com.google.android.satellite.SatelliteUtils.SatelliteEnableCellularMode;
import com.google.android.satellite.SatelliteUtils.SatelliteEnabledListening;
import com.google.android.satellite.SatelliteUtils.SatelliteEnabledRequest;
import com.google.android.satellite.SatelliteUtils.SatelliteIntBoolConsumer;
import com.google.android.satellite.SatelliteUtils.SatelliteIntIntConsumer;
import com.google.android.satellite.SatelliteUtils.SatelliteIsEnabledRequest;
import com.google.android.satellite.SatelliteUtils.SatelliteIsSatelliteEnabledForCarrier;
import com.google.android.satellite.SatelliteUtils.SatelliteRequestOneShotModemMetric;
import com.google.android.satellite.SatelliteUtils.SatelliteRequestSignalStrength;
import com.google.android.satellite.SatelliteUtils.SatelliteSendDatagram;
import com.google.android.satellite.SatelliteUtils.SatelliteSetSatelliteEnabledForCarrier;
import com.google.android.satellite.SatelliteUtils.SatelliteSetSatellitePlmn;
import com.google.android.satellite.SatelliteUtils.SatelliteSuspendRequest;
import com.google.android.satellite.SatelliteUtils.SatelliteUpdateSatelliteNiddApn;
import com.google.android.satellite.SatelliteUtils.SatelliteUpdateSatellitePhoneId;
import com.google.android.satellite.SatelliteUtils.SatelliteUpdateSatelliteSubscription;
import com.google.android.satellite.SatelliteUtils.SatelliteUpdateSystemSelectionChannels;
import com.google.android.satellite.aidl.IBooleanConsumer;
import com.google.android.satellite.aidl.IIntegerConsumer;
import com.google.android.satellite.aidl.INtnSignalStrengthConsumer;
import com.google.android.satellite.aidl.ISatellite;
import com.google.android.satellite.aidl.ISatelliteCapabilitiesConsumer;
import com.google.android.satellite.aidl.ISatelliteListener;
import com.google.android.satellite.aidl.SatelliteDatagram;
import com.google.android.satellite.aidl.SatelliteModemEnableRequestAttributes;
import com.google.android.satellite.aidl.SystemSelectionSpecifier;
import java.util.List;

/**
 * Base implementation of vendor satellite service. Any vendor service wishing to provide satellite
 * services should extend this class and implement all methods that the service supports.
 *
 * @hide
 */
public abstract class SatelliteServiceImpl extends Service {
    private static final String TAG = SatelliteServiceImpl.class.getSimpleName();
    private static final int SATELLITE_SERVICE_REMOVE_SATELLITE_SERVICE_PROVIDER = 1;
    private static final int SATELLITE_SERVICE_CREATE_SATELLITE_SERVICE_PROVIDER = 2;
    private static final int SATELLITE_SERVICE_SET_LISTENER = 3;
    private static final int SATELLITE_SERVICE_LISTENING_ENABLED = 4;
    private static final int SATELLITE_SERVICE_ENABLE_CELLULAR_MODEM = 5;
    private static final int SATELLITE_SERVICE_REQUEST_ENABLED = 6;
    private static final int SATELLITE_SERVICE_REQUEST_IS_ENABLED = 7;
    private static final int SATELLITE_SERVICE_REQUEST_IS_SUPPORTED = 8;
    private static final int SATELLITE_SERVICE_REQUEST_SATELLITE_CAPABILITIES = 9;
    private static final int SATELLITE_SERVICE_START_SENDING_POINTING_INFO = 10;
    private static final int SATELLITE_SERVICE_STOP_SENDING_POINTING_INFO = 11;
    private static final int SATELLITE_SERVICE_POLL_PENDING_DATAGRAM = 12;
    private static final int SATELLITE_SERVICE_SEND_DATAGRAM = 13;
    private static final int SATELLITE_SERVICE_REQUEST_MODEM_STATE = 14;
    private static final int SATELLITE_SERVICE_COMMUNICATION_ALLOWED_FOR_CURRENT_LOCATION = 15;
    private static final int SATELLITE_SERVICE_TIME_FOR_NEXT_VISIBILITY = 16;
    private static final int SATELLITE_SERVICE_UPDATE_SATELLITE_CONFIG = 17;
    private static final int SATELLITE_SERVICE_REQUEST_SIGNAL_STRENGTH = 18;
    private static final int SATELLITE_SERVICE_START_SENDING_NTN_SIGNAL_STRENGTH = 19;
    private static final int SATELLITE_SERVICE_STOP_SENDING_NTN_SIGNAL_STRENGTH = 20;
    private static final int SATELLITE_SERVICE_REQUEST_EFS_SYNC = 21;
    private static final int SATELLITE_SERVICE_REQUEST_ONE_SHOT_MODEM_METRIC = 22;
    private static final int SATELLITE_SERVICE_REQUEST_SET_SATELLITE_PLMN = 23;
    private static final int SATELLITE_SERVICE_SET_ENABLED_FOR_CARRIER = 24;
    private static final int SATELLITE_SERVICE_IS_ENABLED_FOR_CARRIER = 25;
    private static final int SATELLITE_SERVICE_ABORT_SENDING_DATAGRAM = 26;
    private static final int SATELLITE_SERVICE_REQUEST_UPDATE_SUBSCRIPTION = 27;
    private static final int SATELLITE_SERVICE_REQUEST_UPDATE_PHONE_ID = 28;
    private static final int SATELLITE_SERVICE_REQUEST_UPDATE_NIDD_APN = 29;
    private static final int SATELLITE_SERVICE_REQUEST_UPDATE_SYSTEM_SELECTION_CHANNELS = 30;
    private static final int SATELLITE_SERVICE_REQUEST_IS_RIL_CONNECTED = 31;
    public static final int SATELLITE_SERVICE_REQUEST_SUSPEND = 32;
    public static final String SERVICE_INTERFACE =
            "com.google.android.satellite.SatelliteServiceImpl";

    private final HandlerThread mHandlerThread;
    private final SatelliteServiceHandler mHandler;
    private SatelliteServiceProvider mSatelliteServiceProvider = null;

    /**
     * The abstract class of the actual satellite service implementation. The satellite service
     * provider must extend this class.
     */
    public abstract class SatelliteServiceProvider implements AutoCloseable {

        public void setSatelliteListener(ISatelliteListener listener) {}

        public void requestSatelliteListeningEnabled(
                boolean enable, int timeout, IIntegerConsumer errorCallback) {}

        public void enableTerrestrialNetworkScanWhileSatelliteModeIsOn(
                boolean enable, IIntegerConsumer errorCallback) {}

        public void requestSatelliteSuspended(boolean enable,
                IIntegerConsumer errorCallback) {}

        public void requestSatelliteEnabled(SatelliteModemEnableRequestAttributes requestAttributes,
                IIntegerConsumer errorCallback) {}

        public void requestIsSatelliteEnabled(
                IIntegerConsumer errorCallback, IBooleanConsumer callback) {}

        public void requestIsSatelliteSupported(
                IIntegerConsumer errorCallback, IBooleanConsumer callback) {}

        public void requestSatelliteCapabilities(
                IIntegerConsumer errorCallback, ISatelliteCapabilitiesConsumer callback) {}

        public void startSendingSatellitePointingInfo(IIntegerConsumer errorCallback) {}

        public void stopSendingSatellitePointingInfo(IIntegerConsumer errorCallback) {}

        public void pollPendingSatelliteDatagrams(IIntegerConsumer errorCallback) {}

        public void sendSatelliteDatagram(
                SatelliteDatagram datagram, boolean isEmergency, IIntegerConsumer errorCallback) {}

        public void requestSatelliteModemState(
                IIntegerConsumer errorCallback, IIntegerConsumer callback) {}

        public void requestIsSatelliteCommunicationAllowedForCurrentLocation(
                IIntegerConsumer errorCallback, IBooleanConsumer callback) {}

        public void requestTimeForNextSatelliteVisibility(
                IIntegerConsumer errorCallback, IIntegerConsumer callback) {}

        public void updateCurrentSatelliteConfig(
                int band,
                int earfcnScanTimerMillis,
                int[] earfcnList,
                int[] antennaList,
                String satelliteId,
                double latitude,
                double longitude,
                double altitude,
                long locTimeMillis,
                int sarRule,
                IBooleanConsumer callback) {}

        public void requestSignalStrength(
                IIntegerConsumer resultCallback, INtnSignalStrengthConsumer callback) {}

        public void startSendingNtnSignalStrength(IIntegerConsumer resultCallback) {}

        public void stopSendingNtnSignalStrength(IIntegerConsumer resultCallback) {}

        public void requestEfsSync(IBooleanConsumer resultCallback) {}

        public void requestOneShotModemMetric(boolean reset, int transactionId) {}

        public void setSatellitePlmn(
                int simSlot,
                List<String> carrierPlmnList,
                List<String> allSatellitePlmnList,
                IIntegerConsumer resultCallback) {}

        public void setSatelliteEnabledForCarrier(
                int simSlot, boolean satelliteEnabled, IIntegerConsumer callback) {}

        public void requestIsSatelliteEnabledForCarrier(
                int simSlot, IIntegerConsumer resultCallback, IBooleanConsumer callback) {}

        public void abortSendingSatelliteDatagrams(IIntegerConsumer resultCallback) {}

        public void updateSatelliteSubscription(String iccId, IIntegerConsumer resultCallback) {}

        public void updateSystemSelectionChannels(
                List<SystemSelectionSpecifier> systemSelectionSpecifiers,
                IIntegerConsumer resultCallback) {}

        public void updateSatellitePhoneId(String iccId, int phoneId, IBooleanConsumer callback) {}

        public void updateSatelliteNiddApn(String niddApn, IBooleanConsumer callback) {}

        public void requestIsRilConnected(IBooleanConsumer resultCallback) {}

        @Override
        public abstract void close();
    }

    private class SatelliteServiceHandler extends Handler {

        SatelliteServiceHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message message) {
            SatelliteServiceProvider serviceProvider = mSatelliteServiceProvider;
            Log.d(TAG, "handleMessage: " + message.what);
            switch (message.what) {
                case SATELLITE_SERVICE_CREATE_SATELLITE_SERVICE_PROVIDER:
                    serviceProvider = onCreateSatelliteServiceProvider();
                    if (serviceProvider != null) {
                        mSatelliteServiceProvider = serviceProvider;
                    }
                    break;
                case SATELLITE_SERVICE_REMOVE_SATELLITE_SERVICE_PROVIDER:
                    if (serviceProvider != null) {
                        serviceProvider.close();
                        mSatelliteServiceProvider = null;
                    }
                    break;
                case SATELLITE_SERVICE_SET_LISTENER:
                    if (mSatelliteServiceProvider == null) break;
                    mSatelliteServiceProvider.setSatelliteListener(
                            (ISatelliteListener) message.obj);
                    break;
                case SATELLITE_SERVICE_LISTENING_ENABLED:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteEnabledListening satelliteEnabledListening =
                            (SatelliteEnabledListening) message.obj;
                    mSatelliteServiceProvider.requestSatelliteListeningEnabled(
                            satelliteEnabledListening.mEnable,
                            satelliteEnabledListening.mTimeout,
                            satelliteEnabledListening.mErrorCallback);
                    break;
                case SATELLITE_SERVICE_ENABLE_CELLULAR_MODEM:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteEnableCellularMode satelliteEnabledCellularMode =
                            (SatelliteEnableCellularMode) message.obj;
                    mSatelliteServiceProvider.enableTerrestrialNetworkScanWhileSatelliteModeIsOn(
                            satelliteEnabledCellularMode.mEnable,
                            satelliteEnabledCellularMode.mErrorCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_SUSPEND:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteSuspendRequest suspendSatelliteMode =
                            (SatelliteSuspendRequest)message.obj;
                    mSatelliteServiceProvider.requestSatelliteSuspended(
                            suspendSatelliteMode.mEnable,
                            suspendSatelliteMode.mErrorCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_ENABLED:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteEnabledRequest enabledRequest = (SatelliteEnabledRequest) message.obj;
                    mSatelliteServiceProvider.requestSatelliteEnabled(
                            enabledRequest.mRequestAttributes, enabledRequest.mErrorCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_IS_ENABLED:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIsEnabledRequest isEnabledRequest =
                            (SatelliteIsEnabledRequest) message.obj;
                    mSatelliteServiceProvider.requestIsSatelliteEnabled(
                            isEnabledRequest.mResultCallback, isEnabledRequest.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_IS_SUPPORTED:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIntBoolConsumer isSupportedRequest =
                            (SatelliteIntBoolConsumer) message.obj;
                    mSatelliteServiceProvider.requestIsSatelliteSupported(
                            isSupportedRequest.mErrorCallback, isSupportedRequest.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_SATELLITE_CAPABILITIES:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteCapabilities capabilities = (SatelliteCapabilities) message.obj;
                    mSatelliteServiceProvider.requestSatelliteCapabilities(
                            capabilities.mErrorCallback, capabilities.mCallback);
                    break;
                case SATELLITE_SERVICE_START_SENDING_POINTING_INFO:
                    if (mSatelliteServiceProvider == null) break;
                    IIntegerConsumer errorCallback = (IIntegerConsumer) message.obj;
                    mSatelliteServiceProvider.startSendingSatellitePointingInfo(errorCallback);
                    break;
                case SATELLITE_SERVICE_STOP_SENDING_POINTING_INFO:
                    if (mSatelliteServiceProvider == null) break;
                    IIntegerConsumer callback = (IIntegerConsumer) message.obj;
                    mSatelliteServiceProvider.stopSendingSatellitePointingInfo(callback);
                    break;
                case SATELLITE_SERVICE_POLL_PENDING_DATAGRAM:
                    if (mSatelliteServiceProvider == null) break;
                    IIntegerConsumer datagramCallback = (IIntegerConsumer) message.obj;
                    mSatelliteServiceProvider.pollPendingSatelliteDatagrams(datagramCallback);
                    break;
                case SATELLITE_SERVICE_SEND_DATAGRAM:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteSendDatagram datagram = (SatelliteSendDatagram) message.obj;
                    mSatelliteServiceProvider.sendSatelliteDatagram(
                            datagram.mDatagram, datagram.mIsEmergency, datagram.mErrorCallback);
                    break;
                case SATELLITE_SERVICE_UPDATE_SATELLITE_CONFIG:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteConfig satelliteConfig = (SatelliteConfig) message.obj;
                    mSatelliteServiceProvider.updateCurrentSatelliteConfig(
                            satelliteConfig.mBand,
                            satelliteConfig.mEarfcnScanTimerMillis,
                            satelliteConfig.mEarfcnList,
                            satelliteConfig.mAntennaList,
                            satelliteConfig.mSatelliteId,
                            satelliteConfig.mLatitude,
                            satelliteConfig.mLongitude,
                            satelliteConfig.mAltitude,
                            satelliteConfig.mLocTimeMillis,
                            satelliteConfig.mSarRule,
                            satelliteConfig.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_MODEM_STATE:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIntIntConsumer modemState = (SatelliteIntIntConsumer) message.obj;
                    mSatelliteServiceProvider.requestSatelliteModemState(
                            modemState.mErrorCallback, modemState.mCallback);
                    break;
                case SATELLITE_SERVICE_COMMUNICATION_ALLOWED_FOR_CURRENT_LOCATION:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIntBoolConsumer commForCurrentLocation =
                            (SatelliteIntBoolConsumer) message.obj;
                    mSatelliteServiceProvider
                            .requestIsSatelliteCommunicationAllowedForCurrentLocation(
                                    commForCurrentLocation.mErrorCallback,
                                    commForCurrentLocation.mCallback);

                    break;
                case SATELLITE_SERVICE_TIME_FOR_NEXT_VISIBILITY:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIntIntConsumer nextVisibility = (SatelliteIntIntConsumer) message.obj;
                    mSatelliteServiceProvider.requestTimeForNextSatelliteVisibility(
                            nextVisibility.mErrorCallback, nextVisibility.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_SIGNAL_STRENGTH:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteRequestSignalStrength requestSignalStrength =
                            (SatelliteRequestSignalStrength) message.obj;
                    mSatelliteServiceProvider.requestSignalStrength(
                            requestSignalStrength.mResultCallback, requestSignalStrength.mCallback);
                    break;
                case SATELLITE_SERVICE_START_SENDING_NTN_SIGNAL_STRENGTH:
                    if (mSatelliteServiceProvider == null) break;
                    IIntegerConsumer startResultCallback = (IIntegerConsumer) message.obj;
                    mSatelliteServiceProvider.startSendingNtnSignalStrength(startResultCallback);
                    break;
                case SATELLITE_SERVICE_STOP_SENDING_NTN_SIGNAL_STRENGTH:
                    if (mSatelliteServiceProvider == null) break;
                    IIntegerConsumer stopResultCallback = (IIntegerConsumer) message.obj;
                    mSatelliteServiceProvider.stopSendingNtnSignalStrength(stopResultCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_EFS_SYNC:
                    if (mSatelliteServiceProvider == null) break;
                    IBooleanConsumer efsSyncCallback = (IBooleanConsumer) message.obj;
                    mSatelliteServiceProvider.requestEfsSync(efsSyncCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_ONE_SHOT_MODEM_METRIC:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteRequestOneShotModemMetric requestModemMetric =
                            (SatelliteRequestOneShotModemMetric) message.obj;
                    mSatelliteServiceProvider.requestOneShotModemMetric(
                            requestModemMetric.reset, requestModemMetric.transactionId);
                    break;
                case SATELLITE_SERVICE_SET_ENABLED_FOR_CARRIER:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteSetSatelliteEnabledForCarrier setEnabledForCarrier =
                            (SatelliteSetSatelliteEnabledForCarrier) message.obj;
                    mSatelliteServiceProvider.setSatelliteEnabledForCarrier(
                            setEnabledForCarrier.mSimSlot,
                            setEnabledForCarrier.mSatelliteEnabled,
                            setEnabledForCarrier.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_SET_SATELLITE_PLMN:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteSetSatellitePlmn setSatellitePlmn =
                            (SatelliteSetSatellitePlmn) message.obj;
                    mSatelliteServiceProvider.setSatellitePlmn(
                            setSatellitePlmn.mSlotId,
                            setSatellitePlmn.mCarrierPlmnList,
                            setSatellitePlmn.mAllSatellitePlmnList,
                            setSatellitePlmn.mResultCallback);
                    break;
                case SATELLITE_SERVICE_IS_ENABLED_FOR_CARRIER:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIsSatelliteEnabledForCarrier isEnabledForCarrier =
                            (SatelliteIsSatelliteEnabledForCarrier) message.obj;
                    mSatelliteServiceProvider.requestIsSatelliteEnabledForCarrier(
                            isEnabledForCarrier.mSimSlot,
                            isEnabledForCarrier.mResultCallback,
                            isEnabledForCarrier.mCallback);
                    break;
                case SATELLITE_SERVICE_ABORT_SENDING_DATAGRAM:
                    if (mSatelliteServiceProvider == null) break;
                    IIntegerConsumer abortResultCallback = (IIntegerConsumer) message.obj;
                    mSatelliteServiceProvider.abortSendingSatelliteDatagrams(abortResultCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_UPDATE_SUBSCRIPTION:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteUpdateSatelliteSubscription updateSubInfo =
                            (SatelliteUpdateSatelliteSubscription) message.obj;
                    mSatelliteServiceProvider.updateSatelliteSubscription(
                            updateSubInfo.mIccId, updateSubInfo.mResultCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_UPDATE_SYSTEM_SELECTION_CHANNELS:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteUpdateSystemSelectionChannels channels =
                            (SatelliteUpdateSystemSelectionChannels) message.obj;
                    mSatelliteServiceProvider.updateSystemSelectionChannels(
                            channels.mSystemSelectionSpecifiers, channels.mResultCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_UPDATE_PHONE_ID:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteUpdateSatellitePhoneId updatePhoneId =
                            (SatelliteUpdateSatellitePhoneId) message.obj;
                    mSatelliteServiceProvider.updateSatellitePhoneId(
                            updatePhoneId.mIccId, updatePhoneId.mPhoneId, updatePhoneId.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_UPDATE_NIDD_APN:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteUpdateSatelliteNiddApn updateNiddApn =
                            (SatelliteUpdateSatelliteNiddApn) message.obj;
                    mSatelliteServiceProvider.updateSatelliteNiddApn(
                            updateNiddApn.mNiddApn, updateNiddApn.mCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_IS_RIL_CONNECTED:
                    if (mSatelliteServiceProvider == null) break;
                    IBooleanConsumer isRilConnectedCallback = (IBooleanConsumer) message.obj;
                    mSatelliteServiceProvider.requestIsRilConnected(isRilConnectedCallback);
                    break;
                default:
                    break;
            }
        }
    }

    /**
     * Create the instance of SatelliteServiceProvider. Satellite service provider must override
     * this method to facilitate the creation of SatelliteServiceProvider instance. The Pixel
     * satellite service will call this method after binding the satellite service.
     *
     * <p>This methead is guaranteed to be invoked in SatelliteServiceImpl's internal handler thread
     * whose looper can be retrieved with Looper.myLooper() when override this method.
     *
     * @return SatelliteServiceProvider object. Null if failed to create the provider
     */
    public abstract SatelliteServiceProvider onCreateSatelliteServiceProvider();

    /**
     * Create SatelliteServiceImpl with handler in which methods being called from the
     * PixelSatelliteService will execute.
     */
    public SatelliteServiceImpl() {
        mHandlerThread = new HandlerThread(TAG);
        mHandlerThread.start();

        mHandler = new SatelliteServiceHandler(mHandlerThread.getLooper());
        Log.d(TAG, "Satellite service created");
    }

    @Override
    public IBinder onBind(Intent intent) {
        if (intent == null || !SERVICE_INTERFACE.equals(intent.getAction())) {
            Log.d(TAG, "Unexpected intent " + intent);
            return null;
        }
        return mBinder;
    }

    /**
     * Checks if caller UID corresponds to SatelliteServiceImpl or SYSTEM_UID.
     *
     * @throws SecurityException if UID is not allowed
     */
    private void checkCallerUid() {
        int callingUid = Binder.getCallingUid();
        if (!(callingUid == Process.myUid() || callingUid == Process.SYSTEM_UID)) {
            throw new SecurityException("Calling UID is not allowed: " + callingUid);
        }
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Message.obtain(mHandler, SATELLITE_SERVICE_REMOVE_SATELLITE_SERVICE_PROVIDER)
                .sendToTarget();
        return false;
    }

    @Override
    public void onDestroy() {
        mHandlerThread.getLooper().quitSafely();
        super.onDestroy();
    }

    /** ISatellite stub implementation */
    private final IBinder mBinder =
            new ISatellite.Stub() {
                @Override
                public void createSatelliteServiceProvider() throws RemoteException {
                    checkCallerUid();
                    Message.obtain(mHandler, SATELLITE_SERVICE_CREATE_SATELLITE_SERVICE_PROVIDER)
                            .sendToTarget();
                }

                @Override
                public void removeSatelliteServiceProvider() throws RemoteException {
                    checkCallerUid();
                    Message.obtain(mHandler, SATELLITE_SERVICE_REMOVE_SATELLITE_SERVICE_PROVIDER)
                            .sendToTarget();
                }

                @Override
                public void setSatelliteListener(ISatelliteListener listener)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(mHandler, SATELLITE_SERVICE_SET_LISTENER, listener)
                            .sendToTarget();
                }

                @Override
                public void requestSatelliteListeningEnabled(
                        boolean enable, int timeout, IIntegerConsumer errorCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_LISTENING_ENABLED,
                                    new SatelliteEnabledListening(enable, timeout, errorCallback))
                            .sendToTarget();
                }

                @Override
                public void enableTerrestrialNetworkScanWhileSatelliteModeIsOn(
                        boolean enable, IIntegerConsumer errorCallback) throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_ENABLE_CELLULAR_MODEM,
                                    new SatelliteEnableCellularMode(enable, errorCallback))
                            .sendToTarget();
                }

                @Override
                public void requestSatelliteSuspended(
                        boolean enable, IIntegerConsumer errorCallback) throws RemoteException {
                    checkCallerUid();
                    Message.obtain(mHandler,
                                   SATELLITE_SERVICE_REQUEST_SUSPEND,
                                   new SatelliteSuspendRequest(enable, errorCallback))
                            .sendToTarget();
                }

                @Override
                public void requestSatelliteEnabled(
                        SatelliteModemEnableRequestAttributes requestAttributes,
                        IIntegerConsumer errorCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_ENABLED,
                                    new SatelliteEnabledRequest(requestAttributes, errorCallback))
                            .sendToTarget();
                }

                @Override
                public void requestIsSatelliteEnabled(
                        IIntegerConsumer resultCallback, IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_IS_ENABLED,
                                    new SatelliteIsEnabledRequest(resultCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void requestIsSatelliteSupported(
                        IIntegerConsumer errorCallback, IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_IS_SUPPORTED,
                                    new SatelliteIntBoolConsumer(errorCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void requestSatelliteCapabilities(
                        IIntegerConsumer errorCallback, ISatelliteCapabilitiesConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_SATELLITE_CAPABILITIES,
                                    new SatelliteCapabilities(errorCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void startSendingSatellitePointingInfo(IIntegerConsumer errorCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_START_SENDING_POINTING_INFO,
                                    errorCallback)
                            .sendToTarget();
                }

                @Override
                public void stopSendingSatellitePointingInfo(IIntegerConsumer errorCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_STOP_SENDING_POINTING_INFO,
                                    errorCallback)
                            .sendToTarget();
                }

                @Override
                public void pollPendingSatelliteDatagrams(IIntegerConsumer errorCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(mHandler, SATELLITE_SERVICE_POLL_PENDING_DATAGRAM, errorCallback)
                            .sendToTarget();
                }

                @Override
                public void sendSatelliteDatagram(
                        SatelliteDatagram datagram,
                        boolean isEmergency,
                        IIntegerConsumer errorCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_SEND_DATAGRAM,
                                    new SatelliteSendDatagram(datagram, isEmergency, errorCallback))
                            .sendToTarget();
                }

                @Override
                public void updateCurrentSatelliteConfig(
                        int band,
                        int earfcnScanTimerMillis,
                        int[] earfcnList,
                        int[] antennaList,
                        String satelliteId,
                        double latitude,
                        double longitude,
                        double altitude,
                        long locTimeMillis,
                        int sarRule,
                        IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_UPDATE_SATELLITE_CONFIG,
                                    new SatelliteConfig(
                                            band,
                                            earfcnScanTimerMillis,
                                            earfcnList,
                                            antennaList,
                                            satelliteId,
                                            latitude,
                                            longitude,
                                            altitude,
                                            locTimeMillis,
                                            sarRule,
                                            callback))
                            .sendToTarget();
                }

                @Override
                public void requestSatelliteModemState(
                        IIntegerConsumer errorCallback, IIntegerConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_MODEM_STATE,
                                    new SatelliteIntIntConsumer(errorCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void requestIsSatelliteCommunicationAllowedForCurrentLocation(
                        IIntegerConsumer errorCallback, IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_COMMUNICATION_ALLOWED_FOR_CURRENT_LOCATION,
                                    new SatelliteIntBoolConsumer(errorCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void requestTimeForNextSatelliteVisibility(
                        IIntegerConsumer errorCallback, IIntegerConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_TIME_FOR_NEXT_VISIBILITY,
                                    new SatelliteIntIntConsumer(errorCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void requestSignalStrength(
                        IIntegerConsumer resultCallback, INtnSignalStrengthConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_SIGNAL_STRENGTH,
                                    new SatelliteRequestSignalStrength(resultCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void startSendingNtnSignalStrength(IIntegerConsumer resultCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_START_SENDING_NTN_SIGNAL_STRENGTH,
                                    resultCallback)
                            .sendToTarget();
                }

                @Override
                public void stopSendingNtnSignalStrength(IIntegerConsumer resultCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_STOP_SENDING_NTN_SIGNAL_STRENGTH,
                                    resultCallback)
                            .sendToTarget();
                }

                @Override
                public void requestEfsSync(IBooleanConsumer resultCallback) throws RemoteException {
                    checkCallerUid();
                    Message.obtain(mHandler, SATELLITE_SERVICE_REQUEST_EFS_SYNC, resultCallback)
                            .sendToTarget();
                }

                @Override
                public void requestOneShotModemMetric(boolean reset, int transactionId)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_ONE_SHOT_MODEM_METRIC,
                                    new SatelliteRequestOneShotModemMetric(reset, transactionId))
                            .sendToTarget();
                }

                @Override
                public void setSatellitePlmn(
                        int simSlot,
                        List<String> carrierPlmnList,
                        List<String> allSatellitePlmnList,
                        IIntegerConsumer resultCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_SET_SATELLITE_PLMN,
                                    new SatelliteSetSatellitePlmn(
                                            simSlot, carrierPlmnList,
                                            allSatellitePlmnList, resultCallback))
                            .sendToTarget();
                }

                @Override
                public void setSatelliteEnabledForCarrier(
                        int simSlot, boolean satelliteEnabled, IIntegerConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_SET_ENABLED_FOR_CARRIER,
                                    new SatelliteSetSatelliteEnabledForCarrier(
                                            simSlot, satelliteEnabled, callback))
                            .sendToTarget();
                }

                @Override
                public void requestIsSatelliteEnabledForCarrier(
                        int simSlot, IIntegerConsumer resultCallback, IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_IS_ENABLED_FOR_CARRIER,
                                    new SatelliteIsSatelliteEnabledForCarrier(
                                            simSlot, resultCallback, callback))
                            .sendToTarget();
                }

                @Override
                public void abortSendingSatelliteDatagrams(IIntegerConsumer resultCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_ABORT_SENDING_DATAGRAM,
                                    resultCallback)
                            .sendToTarget();
                }

                @Override
                public void updateSatelliteSubscription(
                        String iccId, IIntegerConsumer resultCallback) throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_UPDATE_SUBSCRIPTION,
                                    new SatelliteUpdateSatelliteSubscription(iccId, resultCallback))
                            .sendToTarget();
                }

                @Override
                public void updateSystemSelectionChannels(
                        List<SystemSelectionSpecifier> systemSelectionSpecifiers,
                        IIntegerConsumer resultCallback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_UPDATE_SYSTEM_SELECTION_CHANNELS,
                                    new SatelliteUpdateSystemSelectionChannels(
                                            systemSelectionSpecifiers, resultCallback))
                            .sendToTarget();
                }

                @Override
                public void updateSatellitePhoneId(
                        String iccId, int phoneId, IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_UPDATE_PHONE_ID,
                                    new SatelliteUpdateSatellitePhoneId(iccId, phoneId, callback))
                            .sendToTarget();
                }

                @Override
                public void updateSatelliteNiddApn(String niddApn, IBooleanConsumer callback)
                        throws RemoteException {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_UPDATE_NIDD_APN,
                                    new SatelliteUpdateSatelliteNiddApn(niddApn, callback))
                            .sendToTarget();
                }

                @Override
                public void requestIsRilConnected(IBooleanConsumer resultCallback) {
                    checkCallerUid();
                    Message.obtain(
                                    mHandler,
                                    SATELLITE_SERVICE_REQUEST_IS_RIL_CONNECTED,
                                    resultCallback)
                            .sendToTarget();
                }
            };
}
