package com.example.multidevicechessapp.game.multiplayer_btConnector;



import android.annotation.SuppressLint;
import android.bluetooth.BluetoothServerSocket;
import android.bluetooth.BluetoothSocket;
import android.util.Log;

import androidx.preference.PreferenceManager;

import com.example.multidevicechessapp.baseApplication;

import java.io.IOException;
import java.util.Map;

import kotlin.random.Random;


public class HostBluetoothThread extends Thread implements btThread {

    baseApplication app;
    private final bluetoothConnectionActivity hostProcess;

    private final BluetoothServerSocket btServerSocket;
    private final String TAG = "Bluetooth Host";

    public boolean active = false;

    public BluetoothSocket connection;

    @SuppressLint("MissingPermission")
    public HostBluetoothThread(bluetoothConnectionActivity hostProcess){ //Sets up bluetooth server socket
        this.hostProcess = hostProcess;
        BluetoothServerSocket tmp = null;
        app = (baseApplication) hostProcess.getApplication();

        Map<String, ?> preferences = PreferenceManager.getDefaultSharedPreferences(hostProcess.getBaseContext()).getAll();
        String name = preferences.containsKey("displayName") ? (String) preferences.get("displayName") : Integer.toString(Random.Default.nextInt(4));
        hostProcess.btAdapter.setName("Chess Host" + " : " + name);

        try {
            tmp = hostProcess.btAdapter.listenUsingRfcommWithServiceRecord(("Chess Host"), bluetoothConnectionActivity.uuid);
            Log.i(TAG, tmp.toString());
        } catch (IOException e) {
            Log.e(TAG, "Socket's listen() method failed", e);
        }
        btServerSocket = tmp;
        Log.i(TAG, (tmp!=null)?tmp.toString():"Server socket is null");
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
                connection = socket;
                hostProcess.successfulConnection(connection);
            }
        }
    }

    public void cancel(){
        try {
            active = false;
            btServerSocket.close();
            Log.i(TAG, "Closed serverSocket");
        } catch (IOException e){
            Log.e(TAG, "Failed to close host socket on 'cancel()'", e);
        }
    }
}