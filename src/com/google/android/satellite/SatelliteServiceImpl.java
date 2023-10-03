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

import android.app.Service;
import android.content.Intent;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;

import com.google.android.satellite.SatelliteUtils.SatelliteEnabledRequest;
import com.google.android.satellite.SatelliteUtils.SatelliteIsSupportedRequest;
import com.google.android.satellite.aidl.IBooleanConsumer;
import com.google.android.satellite.aidl.IIntegerConsumer;
import com.google.android.satellite.aidl.ISatellite;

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
    private static final int SATELLITE_SERVICE_REQUEST_ENABLED = 3;
    private static final int SATELLITE_SERVICE_REQUEST_IS_SUPPORTED = 4;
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

        public void requestSatelliteEnabled(
                boolean enableSatellite, boolean enableDemoMode, IIntegerConsumer errorCallback) {}

        public void requestIsSatelliteSupported(
                IIntegerConsumer errorCallback, IBooleanConsumer callback) {}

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
                case SATELLITE_SERVICE_REQUEST_ENABLED:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteEnabledRequest enabledRequest = (SatelliteEnabledRequest) message.obj;
                    mSatelliteServiceProvider.requestSatelliteEnabled(
                            enabledRequest.mEnableSatellite,
                            enabledRequest.mEnableDemoMode,
                            enabledRequest.mErrorCallback);
                    break;
                case SATELLITE_SERVICE_REQUEST_IS_SUPPORTED:
                    if (mSatelliteServiceProvider == null) break;
                    SatelliteIsSupportedRequest isSupportedRequest =
                            (SatelliteIsSupportedRequest) message.obj;
                    mSatelliteServiceProvider.requestIsSatelliteSupported(
                            isSupportedRequest.mErrorCallback, isSupportedRequest.mCallback);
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
    private final IBinder mBinder = new ISatellite.Stub() {
        @Override
        public void createSatelliteServiceProvider() throws RemoteException {
            Message.obtain(mHandler, SATELLITE_SERVICE_CREATE_SATELLITE_SERVICE_PROVIDER)
                    .sendToTarget();
        }

        @Override
        public void removeSatelliteServiceProvider() throws RemoteException {
            Message.obtain(mHandler, SATELLITE_SERVICE_REMOVE_SATELLITE_SERVICE_PROVIDER)
                    .sendToTarget();
        }

        @Override
        public void requestSatelliteEnabled(
                boolean enableSatellite,
                boolean enableDemoMode,
                IIntegerConsumer errorCallback)
                throws RemoteException {
            Message.obtain(
                            mHandler,
                            SATELLITE_SERVICE_REQUEST_ENABLED,
                            new SatelliteEnabledRequest(
                                    enableSatellite, enableDemoMode, errorCallback))
                    .sendToTarget();
        }

        @Override
        public void requestIsSatelliteSupported(
                IIntegerConsumer errorCallback, IBooleanConsumer callback)
                throws RemoteException {
            Message.obtain(
                            mHandler,
                            SATELLITE_SERVICE_REQUEST_IS_SUPPORTED,
                            new SatelliteIsSupportedRequest(errorCallback, callback))
                    .sendToTarget();
        }
    };
}
