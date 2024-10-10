package com.example.multidevicechessapp;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;
import java.util.UUID;

public class ConnectBluetoothThread extends Thread{

    private final BluetoothDevice device;
    private final BluetoothSocket socket;

    private final BluetoothAdapter btAdapter;

    private final String TAG = "Bluetooth Client";

    @SuppressLint("MissingPermission")
    public ConnectBluetoothThread(BluetoothAdapter bta, BluetoothDevice device, UUID uuid){
        this.device = device;
        this.btAdapter = bta;
        BluetoothSocket tmp = null;
        try {
            tmp = device.createRfcommSocketToServiceRecord(uuid);
        } catch (IOException e) {
            Log.e(TAG, "Error creating Bluetooth Socket");
        }
        socket = tmp;
    }

    @SuppressLint("MissingPermission")
    public void run(){
        setName("ConnectThread");
        btAdapter.cancelDiscovery();

        try {
            socket.connect();
        } catch (IOException e) {
            Log.e(TAG, "Connection Failed");
            try {
                socket.close();
            } catch (IOException e2) {}
        }
        Log.i(TAG, "CONNECTED?");
    }
}
