package com.example.multidevicechessapp;

import android.app.Application;
import android.bluetooth.BluetoothSocket;

public class btApplication extends Application {

    public String username = "tmpUser";
    public boolean isHost = false;
    public boolean isWhite = false;






    private BluetoothSocket btSocket;

    public synchronized BluetoothSocket getBtConnection() {
        return btSocket;
    }

    public synchronized void setBtConnection(BluetoothSocket socket) {
        btSocket = socket;
    }


}
