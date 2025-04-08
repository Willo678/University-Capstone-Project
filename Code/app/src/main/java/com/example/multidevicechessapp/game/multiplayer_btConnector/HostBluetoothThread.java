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


public class HostBluetoothThread extends Thread {

    private final bluetoothConnectionActivity hostProcess;
    private static final String logTag = "Bluetooth Host";


    @SuppressLint("MissingPermission")
    public HostBluetoothThread(bluetoothConnectionActivity hostProcess){ //Sets up bluetooth server socket
        this.hostProcess = hostProcess;

        String hostName = PreferenceManager.getDefaultSharedPreferences(hostProcess.getBaseContext()).getString("displayName", Integer.toString(Random.Default.nextInt(1000)));
        hostProcess.btAdapter.setName("Chess Host" + " : " + hostName);
    }


    @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
    @Override
    public void run() {
        setName("acceptThread");



        BluetoothSocket socket = null;

        try (BluetoothServerSocket btServerSocket = hostProcess.btAdapter.listenUsingRfcommWithServiceRecord(("Chess Host"), bluetoothConnectionActivity.uuid)) {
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
                    hostProcess.successfulConnection(socket);
                }
            }
        } catch (Exception e) {Log.e(logTag, "Error", e);}

        Log.i(logTag, "Thread Exiting");
    }

}