package com.example.multidevicechessapp;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothServerSocket;
import android.util.Log;

import java.io.IOException;
import java.util.UUID;


public class HostBluetoothThread extends Thread {
    private final BluetoothServerSocket btServerSocket;

    @SuppressLint("MissingPermission")
    public HostBluetoothThread(BluetoothAdapter btA){
        BluetoothServerSocket tmp = null;
        try {
            tmp = btA.listenUsingRfcommWithServiceRecord(("Chess Host "+"Abc"), UUID.randomUUID());
        } catch (IOException e) {
            Log.e("", "Socket's listen() method failed", e)
        }
        btServerSocket = tmp;
    }
}