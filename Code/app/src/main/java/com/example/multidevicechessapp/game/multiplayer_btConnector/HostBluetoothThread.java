package com.example.multidevicechessapp.game.multiplayer_btConnector;


import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import androidx.annotation.RequiresPermission;
import androidx.preference.PreferenceManager;

import java.io.IOException;

import kotlin.random.Random;


/**
 * Class responsible for hosting and listening for a client to establish a connection with
 * @see ConnectBluetoothThread
 * @see bluetoothConnectionActivity
 */
public class HostBluetoothThread extends Thread {

    /** Tag used for Logging*/
    private static final String logTag = "Bluetooth Host";

    /** Reference to parent Activity*/
    private final bluetoothConnectionActivity parent;


    /**
     * Constructor, sets {@link android.bluetooth.BluetoothAdapter BluetoothAdapter} name
     * @param parent {@link #parent}
     */
    @SuppressLint("MissingPermission")
    public HostBluetoothThread(bluetoothConnectionActivity parent){
        this.parent = parent;

        String hostName = PreferenceManager.getDefaultSharedPreferences(parent.getBaseContext()).getString("displayName", Integer.toString(Random.Default.nextInt(1000)));
        parent.btAdapter.setName("Chess Host" + " : " + hostName);
    }


    /**
     * Creates a {@link BluetoothServerSocket} object and listens for an incoming connection.
     * <br>
     * Upon accepted incoming connection, returns the {@link BluetoothSocket} object to the {@link bluetoothConnectionActivity#successfulConnection Parent}
     * @see android.bluetooth.BluetoothAdapter#listenUsingRfcommWithServiceRecord
     */
    @Override
    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    public void run() {
        setName("acceptThread");


        BluetoothSocket socket = null;

        try (BluetoothServerSocket btServerSocket = parent.btAdapter.listenUsingRfcommWithServiceRecord(("Chess Host"), bluetoothConnectionActivity.uuid)) {
            while (!Thread.currentThread().isInterrupted() && socket == null) {

                try {
                    Log.i(logTag, "Trying to accept");
                    socket = btServerSocket.accept();
                    Log.i(logTag, "Accepted");
                } catch (IOException e) {
                    Log.e(logTag, "Socket's accept() method failed", e);
                    interrupt();
                }

                if (socket != null) {
                    //Manage connection
                    Log.i(logTag, "Successfully connected");
                    parent.successfulConnection(socket);
                }
            }
        } catch (Exception e) {Log.e(logTag, "Error", e);}

        Log.i(logTag, "Thread Exiting");
    }

}