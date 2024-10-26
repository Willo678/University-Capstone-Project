package com.example.multidevicechessapp;

import android.app.Application;
import android.bluetooth.BluetoothDevice;
import android.util.Log;

public class btApplication extends Application {
    public BluetoothDevice btDevice;

    public synchronized BluetoothDevice getBtConnection() {
        return btDevice;
    }

    public synchronized void setBtConnection(BluetoothDevice device) {
        btDevice = device;
    }


}
