package com.example.multidevicechessapp.btConnector;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothSocket;
import android.companion.AssociationInfo;
import android.companion.AssociationRequest;
import android.companion.BluetoothDeviceFilter;
import android.companion.CompanionDeviceManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.ParcelUuid;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.multiplayerGame.btChessGame;

import java.util.ArrayList;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;

public class bluetoothConnectionPage extends AppCompatActivity {

    private btApplication app;

    private final bluetoothConnectionPage self = this;
    private Button hostButton;
    private Button clientButton;
    private LinearLayout loadingDisplay;
    private TextView loadingText;

    private LinearLayout btDisplay;

    protected BluetoothManager btManager;
    protected BluetoothAdapter btAdapter;
    protected static UUID uuid = UUID.fromString("fa87c0d0-afac-11de-8a39-0800200c9a66");

    private btThread thread;


    public int btMode = 0;

    @SuppressLint("MissingPermission")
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

        btManager = getSystemService(BluetoothManager.class);
        btAdapter = btManager.getAdapter();

        app = (btApplication) getApplication();

        //Device does not support Bluetooth
        if (btAdapter == null) {
            showDialogue("This device does not support Bluetooth", "Unfortunately, your device does not support Bluetooth functionality. As such, this part of the app will not work.");
        }


        if (true){
            String[] permissions = new String[] {
                    "android.permission.BLUETOOTH_SCAN",
                    "android.permission.BLUETOOTH_ADVERTISE",
                    "android.permission.BLUETOOTH_CONNECT",
                    "android.permission.BLUETOOTH_ADMIN"
            };
            requestPermissions(permissions, 1);
            startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE));
        }
        if (!BluetoothEnabled()){
            showDialogue("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please enable Bluetooth to proceed.");
        }


        btDisplay = (LinearLayout) findViewById(R.id.btDisplay);
        loadingDisplay = (LinearLayout) findViewById(R.id.loadingDisplay);
        loadingText = (TextView) findViewById(R.id.loadingText);
        hostButton = (Button) findViewById(R.id.bt_hostButton);
        clientButton = (Button) findViewById(R.id.bt_joinButton);




        hostButton.setOnClickListener(v -> buttonPress(1));
        clientButton.setOnClickListener(v -> buttonPress(2));

    }

    @SuppressLint("MissingPermission")
    private void buttonPress(int source){
        killallThreads();
        switch (source){
            default:
                btMode = 0;
                break;
            case 1:
                if (btMode == 1){btMode = 0;} else {btMode = 1;}
                break;
            case 2:
                if (btMode == 2){btMode = 0;} else {btMode = 2;}
                break;
        }

        loadingDisplay.setVisibility(View.GONE);
        hostButton.setPressed(false);
        clientButton.setPressed(false);

        if (btMode == 1) {
            app.username = "Host";
            app.isHost = true;
            loadingDisplay.setVisibility(View.VISIBLE);
            loadingText.setText("Hosting, waiting for client");
            hostButton.setPressed(true);
            bt_Host();
            Log.i("Bluetooth Visibility", String.valueOf(btAdapter.isEnabled()));

        } else if (btMode == 2) {
            app.username = "Client";
            app.isHost = false;
            loadingDisplay.setVisibility(View.VISIBLE);
            loadingText.setText("Searching for a match");
            clientButton.setPressed(true);
            bt_Client();
        }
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
                .setNeutralButton(android.R.string.ok, (dialog, which) -> finish()).show();
    }


    private void bt_Host(){
        try {
            thread.cancel();
        } catch (Exception e){Log.i("Error closing thread", e.getMessage());}
        thread = new HostBluetoothThread(self);
        thread.start();
    }

    @SuppressLint("NewApi")
    private void bt_Client(){
        BluetoothDeviceFilter dv = new BluetoothDeviceFilter.Builder()
                .setNamePattern(Pattern.compile("Chess Host"))
                .addServiceUuid(new ParcelUuid(uuid), null)
                .build();
        AssociationRequest pairingRequest = new AssociationRequest.Builder()
                //.addDeviceFilter(dv)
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
                killallThreads();
                try {
                    thread.cancel();
                } catch (Exception e){Log.i("Error closing thread", e.getMessage());}
                thread = new ConnectBluetoothThread(self, btD);
                thread.start();
            }

            @Override
            public void onFailure(CharSequence errorMessage) {
                // To handle the failure.
                buttonPress(0);
            }

        });
    }

    private void killallThreads(){
        try {
            thread.cancel();
        } catch (Exception e){Log.i("Error closing thread", e.getMessage());}
        thread = null;
    }

    //to be called by a thread upon successful creation and takes an instance of the socket
    public void successfulConnection(btThread bt){
        successfulConnection(bt.connection);
    }
    public void successfulConnection(BluetoothSocket socket) {
        if (socket != null) {
            app.setBtConnection(socket);
            startActivity(new Intent(bluetoothConnectionPage.this, btChessGame.class));
        } else {Log.e("btConnectionPage - Success", "btDevice was null");}
    }
}



