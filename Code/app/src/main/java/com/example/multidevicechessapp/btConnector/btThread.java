package com.example.multidevicechessapp.btConnector;


import android.bluetooth.BluetoothSocket;

public interface btThread {
    public BluetoothSocket connection = null;
    public void cancel();
    public void start();
}
