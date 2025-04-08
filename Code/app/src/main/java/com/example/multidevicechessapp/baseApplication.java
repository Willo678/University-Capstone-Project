package com.example.multidevicechessapp;

import android.app.Application;
import android.bluetooth.BluetoothSocket;

import com.example.multidevicechessapp.game.multiplayer.btConnector.bluetoothConnectionActivity;
import com.example.multidevicechessapp.game.multiplayer.multiplayer_game;

/**
 * Base {@link Application} class for the app
 * <br>
 * Tracks information for multiplayer over Bluetooth: {@link #isHost Whether Hosting} and {@link #btSocket Socket Instance}
 * @see bluetoothConnectionActivity
 * @see multiplayer_game
 */
public class baseApplication extends Application {

    /** Whether Hosting the multiplayer session or connecting*/
    public boolean isHost = false;
    /** Stores negotiated Bluetooth connection*/
    private volatile BluetoothSocket btSocket;



    /** Synchronised Getter for {@link #btSocket}*/
    public synchronized BluetoothSocket getBtConnection() {
        return btSocket;
    }

    /** Synchronised Setter for {@link #btSocket}*/
    public synchronized void setBtConnection(BluetoothSocket socket) {
        btSocket = socket;
    }


}
