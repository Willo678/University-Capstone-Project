package com.example.multidevicechessapp.btConnector;

import android.bluetooth.BluetoothDevice;

public interface btThread {
    public BluetoothDevice connection = null;
    public void cancel();
    public void start();
}
