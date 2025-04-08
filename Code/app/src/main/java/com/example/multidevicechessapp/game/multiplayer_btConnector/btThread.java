package com.example.multidevicechessapp.game.multiplayer_btConnector;


import android.bluetooth.BluetoothSocket;

public interface btThread {
    BluetoothSocket connection = null;
    void cancel();
    void start();
}
