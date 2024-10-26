package com.example.multidevicechessapp.btConnector;



import android.annotation.SuppressLint;
import android.app.Application;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import java.io.IOException;


public class HostBluetoothThread extends Thread implements btThread {

    private final bluetoothConnectionPage hostProcess;

    private final BluetoothServerSocket btServerSocket;
    private final String TAG = "Bluetooth Host";

    public boolean active = false;

    public BluetoothDevice connection;

    @SuppressLint("MissingPermission")
    public HostBluetoothThread(bluetoothConnectionPage hostProcess){ //Sets up bluetooth server socket
        this.hostProcess = hostProcess;
        BluetoothServerSocket tmp = null;
        try {
            tmp = hostProcess.btAdapter.listenUsingRfcommWithServiceRecord(("Chess Host"), hostProcess.uuid);
            Log.i(TAG, tmp.toString());
        } catch (IOException e) {
            Log.e(TAG, "Socket's listen() method failed", e);
        }
        btServerSocket = tmp;
        Log.i(TAG, tmp.toString());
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

        while (active && socket==null){

            try {
                Log.i(TAG, "Trying to accept");
                socket = btServerSocket.accept();
                Log.i(TAG, "Accepted");
            } catch (IOException e) {
                if (!active) {Log.i(TAG, "Socket's accept() method failed due to 'close()' method call");}
                else {Log.e(TAG, "Socket's accept() method failed", e);}
                break;
            }

            if (socket!=null){
                //Manage connection
                Log.i(TAG, "Successfully connected maybe?");
                hostProcess.successfulConnection(socket.getRemoteDevice());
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
        Log.i(TAG, ("Active:" + active + ", closed"));
    }
}