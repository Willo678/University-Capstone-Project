package com.multidevicechessapp.base;

import android.app.Application;
import android.bluetooth.BluetoothSocket;

import com.multidevicechessapp.game.game_Bluetooth;
import com.multidevicechessapp.game.multiplayer_btConnector.bluetoothConnectionActivity;

/**
 * Base {@link Application} class for the app
 * <br>
 * Tracks information for multiplayer over Bluetooth: {@link #isHost Whether Hosting} and {@link #btSocket Socket Instance}
 * @see bluetoothConnectionActivity
 * @see game_Bluetooth
 */
public class BaseApplication extends Application {

    /** Whether Hosting the multiplayer session or connecting*/
    public static boolean isHost = false;
    /** Stores negotiated Bluetooth connection*/
    private static volatile BluetoothSocket btSocket;



    /** Synchronised Getter for {@link #btSocket}*/
    public static synchronized BluetoothSocket getBtConnection() {
        return btSocket;
    }

    /** Synchronised Setter for {@link #btSocket}*/
    public static synchronized void setBtConnection(BluetoothSocket socket) {
        btSocket = socket;
    }


}
