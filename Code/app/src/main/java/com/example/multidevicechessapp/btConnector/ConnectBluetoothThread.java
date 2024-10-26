package com.example.multidevicechessapp.btConnector;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;

public class ConnectBluetoothThread extends Thread implements btThread {

    private final BluetoothDevice device;
    private final BluetoothSocket socket;

    private final BluetoothAdapter btAdapter;
    private final bluetoothConnectionPage hostProcess;

    private final String TAG = "Bluetooth Client";

    public BluetoothDevice connection;

    @SuppressLint("MissingPermission")
    public ConnectBluetoothThread(bluetoothConnectionPage hostProcess, BluetoothDevice device){
        this.device = device;
        this.hostProcess = hostProcess;
        this.btAdapter = hostProcess.btAdapter;
        BluetoothSocket tmp = null;
        try {
            tmp = device.createRfcommSocketToServiceRecord(hostProcess.uuid);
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
            } catch (IOException e2) {Log.e(TAG, "Failed to close socket");}
        }
        Log.i(TAG, "CONNECTED?");
        connection = socket.getRemoteDevice();
        hostProcess.successfulConnection(connection);

    }

    @Override
    public void cancel() {
        try {
            socket.close();
        } catch (IOException e) {Log.e(TAG, "Failed to close socket on 'cancel()'");}
    }
}
