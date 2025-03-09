package com.example.multidevicechessapp.btConnector;


import android.bluetooth.BluetoothSocket;

public interface btThread {
    BluetoothSocket connection = null;
    void cancel();
    void start();
}
