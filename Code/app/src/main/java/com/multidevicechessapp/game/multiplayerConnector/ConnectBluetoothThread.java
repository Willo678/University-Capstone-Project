package com.multidevicechessapp.game.multiplayerConnector;

import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.companion.AssociationInfo;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.Context;
import android.content.IntentSender;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;

import java.util.concurrent.Executor;
import java.util.regex.Pattern;

/**
 * Class responsible for searching for a host and establishing a connection
 * @see HostBluetoothThread
 * @see bluetoothConnectionActivity
 */
public class ConnectBluetoothThread extends Thread {

    /** Tag used for Logging*/
    private static final String logTag = "Bluetooth Connection Thread";

    /** Reference to parent Activity*/
    private final bluetoothConnectionActivity parent;
    /** Stores association request used when searching, filters for specific names*/
    private final AssociationRequest pairingRequest;

    /**
     * Constructor, instantiates {@link #pairingRequest}
     * @param parent {@link #parent}
     */
    public ConnectBluetoothThread(bluetoothConnectionActivity parent) {
        this.parent = parent;
        BluetoothDeviceFilter dv = new BluetoothDeviceFilter.Builder()
                .setNamePattern(Pattern.compile("Chess Host"))
                .build();
        pairingRequest = new AssociationRequest.Builder()
                .addDeviceFilter(dv)
                .build();
    }

    /**
     * Firstly, uses {@link CompanionDeviceManager} to search for a device to associate with and presents this to the user
     * <br>
     * Once a device is found and the user chooses to associate with it, attempts to form a connection
     * <br>
     * If successful, returns the {@link BluetoothSocket} object to the {@link bluetoothConnectionActivity#successfulConnection Parent}
     * @see CompanionDeviceManager#associate
     * @see BluetoothDevice#createRfcommSocketToServiceRecord
     */
    @Override
    public void run() {
        CompanionDeviceManager deviceManager = (CompanionDeviceManager) parent.getSystemService(Context.COMPANION_DEVICE_SERVICE);
        Executor executor = Runnable::run;

        Log.i(logTag, "Searching for devices");
        deviceManager.associate(pairingRequest, executor, new CompanionDeviceManager.Callback() {
            @Override // Called when a device is found. Launches the IntentSender so the user can select the device they want to pair with.
            public void onAssociationPending(@NonNull IntentSender intentSender) {
                try {
                    parent.startIntentSender(intentSender, null, 0, 0, 0);
                } catch (IntentSender.SendIntentException e) {
                    Log.i(logTag, "Failed to send intent");
                }
            }

            @Override // Called when the user selects a device and creates an association
            @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
            public void onAssociationCreated(@NonNull AssociationInfo associationInfo) {
                Log.i(logTag, "Device associated");

                BluetoothSocket socket;
                try {
                    BluetoothDevice btD = associationInfo.getAssociatedDevice().getBluetoothDevice();
                    assert btD != null;
                    socket = btD.createRfcommSocketToServiceRecord(bluetoothConnectionActivity.uuid);
                    Log.i(logTag, "Attempting to connect");

                    socket.connect();
                    Log.i(logTag, "Connected");
                    
                    parent.successfulConnection(socket);
                } catch (Exception e) {
                    Log.e(logTag, "Error", e);
                }
            }

            @Override
            public void onFailure(CharSequence errorMessage) {
                // To handle the failure.
                parent.runOnUiThread(()-> parent.switchMode(0));
            }
        });
    }
}
