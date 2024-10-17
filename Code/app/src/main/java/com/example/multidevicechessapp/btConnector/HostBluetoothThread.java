package com.example.multidevicechessapp.btConnector;



import android.annotation.SuppressLint;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;


public class HostBluetoothThread extends Thread {
    private final BluetoothServerSocket btServerSocket;
    private final String TAG = "Bluetooth Host";

    public boolean active = false;

    @SuppressLint("MissingPermission")
    public HostBluetoothThread(bluetoothConnectionPage hostProcess){
        BluetoothServerSocket tmp = null;
        try {
            tmp = hostProcess.btAdapter.listenUsingRfcommWithServiceRecord(("Chess Host "+"Abc"), hostProcess.uuid);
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

        if (btServerSocket==null){
            Log.e(TAG, "Bluetooth Server Socket is Null");
            return;
        }

        while (socket==null && active){
            try {
                socket = btServerSocket.accept();
                Log.i(TAG, "Trying to accept");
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
            active = false;
            btServerSocket.close();
        } catch (IOException e){
            Log.e(TAG, "Could not close the connect socket", e);
        }
    }
}