package com.example.multidevicechessapp.game.multiplayer.btConnector;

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
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.game.multiplayer.multiplayer_game;
import com.example.multidevicechessapp.settings.SettingsWheel;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;

public class bluetoothConnectionPage extends BaseActivity {

    private btApplication app;

    private final bluetoothConnectionPage self = this;
    private Button hostButton;
    private Button clientButton;
    private ConstraintLayout loadingDisplay;
    private TextView loadingText;


    protected BluetoothManager btManager;
    protected BluetoothAdapter btAdapter;
    protected static UUID uuid = UUID.fromString("fa87c0d0-afac-11de-8a39-0800200c9a66");

    private btThread thread;


    private final String btNameFilter = "Chess Host";
    public int btMode = 0;

    Set<BluetoothDevice> foundBTDevices = new HashSet<>();
    private final BroadcastReceiver btReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context context, Intent intent) {
            BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);

            //If missing permission, return
            if (ActivityCompat.checkSelfPermission(bluetoothConnectionPage.this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                missingBTPermissions("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please enable Bluetooth to proceed.");
            }

            Log.i("BT Device found", device.getName());

            //If device matching regex filter, add it to set of found devices
            if (device != null && device.getName().matches(btNameFilter)) {
                foundBTDevices.add(device);
                Log.i("Found matching BT Devices", foundBTDevices.toString());
            }
        }
    };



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
            missingBTPermissions("This device does not support Bluetooth", "Unfortunately, your device does not support Bluetooth functionality. As such, this part of the app will not work.");
        }
        if (!BluetoothEnabled()){
            missingBTPermissions("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please enable Bluetooth to proceed.");
        }

        registerReceiver(btReceiver, new IntentFilter(BluetoothDevice.ACTION_FOUND));


        //Perhaps modify this to only be for hosting?
        startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 0));



        SettingsWheel settingsWheel = new SettingsWheel(this);
        this.addContentView(settingsWheel, settingsWheel.getLayoutParams());



        loadingDisplay = (ConstraintLayout) findViewById(R.id.connection_loadingDisplay);
        loadingText = (TextView) findViewById(R.id.loadingText);
        hostButton = (Button) findViewById(R.id.bt_hostButton);
        clientButton = (Button) findViewById(R.id.bt_joinButton);


        loadingDisplay.setVisibility(View.GONE);


        hostButton.setOnClickListener(v -> buttonPress(1));
        clientButton.setOnClickListener(v -> buttonPress(2));

    }

    @SuppressLint("MissingPermission")
    private void buttonPress(int source){
        killallThreads();
        switch (source){
            case 1:
                if (btMode == 1){btMode = 0;} else {btMode = 1;}
                break;
            case 2:
                if (btMode == 2){btMode = 0;} else {btMode = 2;}
                break;
            default:
                btMode = 0;
        }

        loadingDisplay.setVisibility(View.GONE);
        hostButton.setPressed(false);
        clientButton.setPressed(false);

        if (btAdapter.isDiscovering()) {btAdapter.cancelDiscovery();}

        if (btMode == 1) {
            app.isHost = true;
            loadingDisplay.setVisibility(View.VISIBLE);
            loadingText.setText("Hosting, waiting for client");
            hostButton.setPressed(true);
            bt_Host();
            Log.i("Bluetooth Visibility", String.valueOf(btAdapter.isEnabled()));

        } else if (btMode == 2) {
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
            public void onDeviceFound(@NonNull IntentSender chooserLauncher) {
                try {
                    startIntentSenderForResult(
                            chooserLauncher, 0, null, 0, 0, 0
                    );
                } catch (IntentSender.SendIntentException e) {
                    Log.e("MainActivity", "Failed to send intent");
                }
            }


            @Override
            public void onAssociationCreated(@NonNull AssociationInfo associationInfo) {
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
        successfulConnection(btThread.connection);
    }
    public void successfulConnection(BluetoothSocket socket) {
        if (socket != null) {
            app.setBtConnection(socket);
            startActivity(new Intent(bluetoothConnectionPage.this, multiplayer_game.class));
        } else {Log.e("btConnectionPage - Success", "btDevice was null");}
    }

    private void missingBTPermissions(String messageTitle, String message) {
        showDialogue(messageTitle, message);
        missingBTPermissions();
    }
    private void missingBTPermissions() {
        finish();
    }

}



