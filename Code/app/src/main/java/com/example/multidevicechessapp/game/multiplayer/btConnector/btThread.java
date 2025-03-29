package com.example.multidevicechessapp.game.multiplayer.btConnector;


import android.bluetooth.BluetoothSocket;

public interface btThread {
    BluetoothSocket connection = null;
    void cancel();
    void start();
}
