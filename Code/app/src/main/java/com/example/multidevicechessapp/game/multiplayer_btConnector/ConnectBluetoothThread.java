package com.example.multidevicechessapp.game.multiplayer_btConnector;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;

public class ConnectBluetoothThread extends Thread implements btThread {

    private final BluetoothDevice device;
    private final BluetoothSocket btClientSocket;

    private final BluetoothAdapter btAdapter;
    private final bluetoothConnectionActivity hostProcess;

    private final String TAG = "Bluetooth Client";

    public BluetoothSocket connection;

    @SuppressLint("MissingPermission")
    public ConnectBluetoothThread(bluetoothConnectionActivity hostProcess, BluetoothDevice device){


        this.device = device;
        this.hostProcess = hostProcess;
        this.btAdapter = hostProcess.btAdapter;
        BluetoothSocket tmp = null;
        try {
            tmp = device.createRfcommSocketToServiceRecord(bluetoothConnectionActivity.uuid);
        } catch (IOException e) {
            Log.e(TAG, "Error creating Bluetooth Socket");
        }
        btClientSocket = tmp;
    }

    @SuppressLint("MissingPermission")
    public void run(){
        setName("ConnectThread");
        btAdapter.cancelDiscovery();

        try {
            btClientSocket.connect();
            Log.i(TAG, "CONNECTED?");
            connection = btClientSocket;
            hostProcess.successfulConnection(connection);
        } catch (IOException e) {
            Log.e(TAG, "Connection Failed");
            try {
                btClientSocket.close();
            } catch (IOException e2) {Log.e(TAG, "Failed to close socket");}
        }
    }

    @Override
    public void cancel() {
        try {
            btClientSocket.close();
            Log.i(TAG, "Closed clientSocket");
        } catch (IOException e) {Log.e(TAG, "Failed to close client socket on 'cancel()'");}
    }
}
