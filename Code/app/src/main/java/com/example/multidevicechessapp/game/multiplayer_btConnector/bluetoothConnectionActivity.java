package com.example.multidevicechessapp.game.multiplayer_btConnector;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.baseApplication;
import com.example.multidevicechessapp.game.game_Bluetooth;
import com.example.multidevicechessapp.settings.SettingsWheel;

import java.util.UUID;

public class bluetoothConnectionActivity extends BaseActivity {

    private static final String logTag = "Bluetooth Connection Page";

    private Button hostButton;
    private Button clientButton;
    private ConstraintLayout loadingDisplay;
    private TextView loadingText;



    protected BluetoothAdapter btAdapter;
    protected static UUID uuid = UUID.fromString("fa87c0d0-afac-11de-8a39-0800200c9a66");

    private Thread thread;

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


        btAdapter = getSystemService(BluetoothManager.class).getAdapter();


        //Device does not support Bluetooth
        if (btAdapter == null) {
            missingBTPermissions("This device does not support Bluetooth", "Unfortunately, your device does not support Bluetooth functionality. As such, this part of the app will not work.");
        }
        if (!BluetoothEnabled()){
            missingBTPermissions("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please enable Bluetooth to proceed.");
        }


        //Perhaps modify this to only be for hosting?
        startActivity(new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE).putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 0));



        SettingsWheel settingsWheel = new SettingsWheel(this);
        this.addContentView(settingsWheel, settingsWheel.getLayoutParams());



        loadingDisplay = findViewById(R.id.connection_loadingDisplay);
        loadingText = findViewById(R.id.loadingText);
        hostButton = findViewById(R.id.bt_hostButton);
        clientButton = findViewById(R.id.bt_joinButton);


        loadingDisplay.setVisibility(View.GONE);


        hostButton.setOnClickListener(v -> buttonPress(1));
        clientButton.setOnClickListener(v -> buttonPress(2));

    }

    @SuppressLint("MissingPermission")
    protected void buttonPress(int source){
        killallThreads();
        btMode = (btMode==source) ? 0 : source;

        loadingDisplay.setVisibility(View.GONE);
        hostButton.setPressed(false);
        clientButton.setPressed(false);

        if (btAdapter.isDiscovering()) {btAdapter.cancelDiscovery();}

        if (btMode == 1) {
            Log.i(logTag, "Begun Hosting");
            baseApplication.isHost = true;
            loadingDisplay.setVisibility(View.VISIBLE);
            loadingText.setText(R.string.btConn_hosting);
            hostButton.setPressed(true);
            bt_Host();

        } else if (btMode == 2) {
            Log.i(logTag, "Begun Searching");
            baseApplication.isHost = false;
            loadingDisplay.setVisibility(View.VISIBLE);
            loadingText.setText(R.string.btConn_searching);
            clientButton.setPressed(true);
            bt_Client();
        }
    }

    private boolean BluetoothEnabled(){
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED){
            Log.i(logTag, "Is Bluetooth Enabled: True");
            return true;
        } else {
            Log.i(logTag, "Is Bluetooth Enabled: False");
            return false;}
    }

    private void showDialogue(String title, String message){
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setNeutralButton(android.R.string.ok, (dialog, which) -> finish()).show();
    }


    private void bt_Host(){
        thread = new HostBluetoothThread(this);
        thread.start();
    }

    private void bt_Client(){
        thread = new ConnectBluetoothThread(this);
        thread.start();
    }

    private void killallThreads(){
        try {
            thread.interrupt();
        } catch (Exception e){Log.e(logTag, "Error closing thread", e);}
        thread = null;
    }

    //to be called by a thread upon successful creation and takes an instance of the socket
    public void successfulConnection(BluetoothSocket socket) {
        if (socket != null) {
            baseApplication.setBtConnection(socket);
            startActivity(new Intent(bluetoothConnectionActivity.this, game_Bluetooth.class));
        } else {Log.e(logTag, "Error initiating successful connection - btDevice was null");}
    }

    private void missingBTPermissions(String messageTitle, String message) {
        showDialogue(messageTitle, message);
        missingBTPermissions();
    }
    private void missingBTPermissions() {
        finish();
    }

}



