package com.example.multidevicechessapp;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.companion.AssociationInfo;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.ParcelUuid;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;

public class bluetoothConnectionPage extends AppCompatActivity {

    private Button hostButton;
    private Button joinButton;

    private LinearLayout btDisplay;

    BluetoothAdapter btAdapter;
    private UUID uuid = UUID.fromString("fa87c0d0-afac-11de-8a39-0800200c9a66");

    private int btMode = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bluetooth_connection_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_connectionPage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        BluetoothManager btManager = getSystemService(BluetoothManager.class);
        btAdapter = btManager.getAdapter();

        //Device does not support Bluetooth
        if (btAdapter == null) {
            showDialogue("This device does not support Bluetooth", "Unfortunately, your device does not support Bluetooth functionality. As such, this part of the app will not work.");
        }


        if (!BluetoothEnabled()){
            String[] permissions = new String[] {
                    "android.permission.BLUETOOTH_SCAN",
                    "android.permission.BLUETOOTH_ADVERTISE",
                    "android.permission.BLUETOOTH_CONNECT",
                    "android.permission.BLUETOOTH_ADMIN"
            };
            requestPermissions(permissions, 1);
        }
        if (!BluetoothEnabled()){
            showDialogue("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please enable Bluetooth to proceed.");
        }


        btDisplay = (LinearLayout) findViewById(R.id.btDisplay);
        hostButton = (Button) findViewById(R.id.bt_hostButton);
        joinButton = (Button) findViewById(R.id.bt_joinButton);

        HostBluetoothThread hoster = new HostBluetoothThread(btAdapter, uuid);

        hostButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                if (hoster.active){
                    hoster.cancel();
                } else {
                    hoster.start();
                }
            }
        });

        joinButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                clientConnect();
            }
        });

    }


    private boolean BluetoothEnabled(){
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED){
            Log.i("Is Bluetooth Enabled: ", "True");
            return true;
        }else {
            Log.i("Is Bluetooth Enabled: ", "False");
            return false;}
    }

    private void showDialogue(String title, String message){
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setNeutralButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                }).show();
    }

    @SuppressLint("NewApi")
    private void clientConnect(){
        BluetoothDeviceFilter dv = new BluetoothDeviceFilter.Builder()
                .setNamePattern(Pattern.compile("Chess Host"))
                .addServiceUuid(new ParcelUuid(uuid), null)
                .build();
        AssociationRequest pairingRequest = new AssociationRequest.Builder()
                .addDeviceFilter(dv)
                .build();

        CompanionDeviceManager deviceManager = (CompanionDeviceManager) getSystemService(Context.COMPANION_DEVICE_SERVICE);
        Executor executor = new Executor() {
            @Override
            public void execute(Runnable command) {
                command.run();
            }
        };
        deviceManager.associate(pairingRequest, executor, new CompanionDeviceManager.Callback() {
            // Called when a device is found. Launch the IntentSender so the user can
            // select the device they want to pair with.
            @Override
            public void onDeviceFound(IntentSender chooserLauncher) {
                try {
                    startIntentSenderForResult(
                            chooserLauncher, 0, null, 0, 0, 0
                    );
                } catch (IntentSender.SendIntentException e) {
                    Log.e("MainActivity", "Failed to send intent");
                }
            }

            @Override
            public void onAssociationCreated(AssociationInfo associationInfo) {
                // An association is created.
                BluetoothDevice btD = associationInfo.getAssociatedDevice().getBluetoothDevice();
                ConnectBluetoothThread conn = new ConnectBluetoothThread(btAdapter, btD, uuid);
                conn.run();
            }

            @Override
            public void onFailure(CharSequence errorMessage) {
                // To handle the failure.
            }

        });
    }
}

