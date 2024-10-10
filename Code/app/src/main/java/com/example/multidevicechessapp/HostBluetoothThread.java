package com.example.multidevicechessapp;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;
import java.util.UUID;


public class HostBluetoothThread extends Thread {
    private final BluetoothServerSocket btServerSocket;
    private final String TAG = "Bluetooth Host";

    public boolean active = false;

    @SuppressLint("MissingPermission")
    public HostBluetoothThread(BluetoothAdapter btA, UUID uuid){
        BluetoothServerSocket tmp = null;
        try {
            tmp = btA.listenUsingRfcommWithServiceRecord(("Chess Host "+"Abc"), uuid);
        } catch (IOException e) {
            Log.e(TAG, "Socket's listen() method failed", e);
        }
        btServerSocket = tmp;
    }

    @Override
    public void run() {
        setName("acceptThread");
        BluetoothSocket socket = null;
        active = true;
        while (socket==null){
            try {
                socket = btServerSocket.accept();
            } catch (IOException e) {
                Log.e(TAG, "Socket's accept() method failed", e);
                break;
            }

            if (socket!=null){
                //Manage connection
                Log.i(TAG, "Successfully connected maybe?");
                cancel();
                break;
            }
        }
    }

    public void cancel(){
        try {
            btServerSocket.close();
            active = false;
        } catch (IOException e){
            Log.e(TAG, "Could not close the connect socket", e);
        }
    }
}