package com.google.android.satellite.aidl;

@Backing(type="int")
enum SatelliteModemState {
    /**
     * Satellite modem is in idle state.
     */
    SATELLITE_MODEM_STATE_IDLE = 0,
    /**
     * Satellite modem is listening for incoming datagrams.
     */
    SATELLITE_MODEM_STATE_LISTENING = 1,
    /**
     * Satellite modem is sending and/or receiving datagrams.
     */
    SATELLITE_MODEM_STATE_DATAGRAM_TRANSFERRING = 2,
    /**
     * Satellite modem is retrying to send and/or receive datagrams.
     */
    SATELLITE_MODEM_STATE_DATAGRAM_RETRYING = 3,
    /**
     * Satellite modem is powered off.
     */
    SATELLITE_MODEM_STATE_OFF = 4,
    /**
     * Satellite modem is unavailable.
     */
    SATELLITE_MODEM_STATE_UNAVAILABLE = 5,
    /**
     * The satellite modem is powered on but the device is out of service.
     */
    SATELLITE_MODEM_STATE_OUT_OF_SERVICE = 6,
    /**
     * The satellite modem is powered on and the device is registered and in service.
     */
    SATELLITE_MODEM_STATE_IN_SERVICE = 7,
    /**
     * The satellite modem is in suspension.
     * In this state, the modem is still powered on and in satellite enabled state,
     * but all satellite communication is unavailable and it will not attach to TN networks.
     * Modem will enter or exit this state only when it receives the explicit request
     * {@code ISatellite#requestSatelliteSuspended} from the Telephony framework or when the
     * modem is rebooted.
     */
    SATELLITE_MODEM_STATE_SUSPENDED = 8,
    /**
     * Satellite modem state is unknown. This generic modem state should be used only when the
     * modem state cannot be mapped to other specific modem states.
     */
    SATELLITE_MODEM_STATE_UNKNOWN = -1,
}
