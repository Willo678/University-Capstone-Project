package com.example.multidevicechessapp.game.multiplayer_btConnector;

import android.Manifest;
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

/**
 * Activity responsible for negotiating a Bluetooth connection
 * <br>
 * User can either choose to host or search for a multiplayer session
 * @see ConnectBluetoothThread
 * @see HostBluetoothThread
 */
public class bluetoothConnectionActivity extends BaseActivity {

    protected static final String logTag = "Bluetooth Connection Page";


    /** Reference to button for hosting*/
    private Button hostButton;
    /** Reference to button for searching */
    private Button clientButton;
    /** Reference to loading display*/
    private ConstraintLayout loadingDisplay;
    /** Reference to loading display text*/
    private TextView loadingText;


    /** Reference to {@link BluetoothAdapter}*/
    protected BluetoothAdapter btAdapter;
    protected static UUID uuid = UUID.fromString("fa87c0d0-afac-11de-8a39-0800200c9a66");

    /**
     * Stores either an instance of {@link ConnectBluetoothThread} or {@link HostBluetoothThread}
     */
    private Thread thread;

    /** Tracks the current mode:
     * <ul>
     *     <li>Idle - 0</li>
     *     <li>Hosting - 1</li>
     *     <li>Searching - 2</li>
     * </ul>
     */
    public int btMode = 0;


    /**
     * onCreate method - Instantiates certain fields and performs permission checks
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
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


        hostButton.setOnClickListener(v -> switchMode(1));
        clientButton.setOnClickListener(v -> switchMode(2));

    }

    /**
     * Helper method, detects whether Bluetooth connection permissions have been granted
     * @return Whether granted or not
     */
    private boolean BluetoothEnabled(){
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED){
            Log.i(logTag, "Is Bluetooth Enabled: True");
            return true;
        } else {
            Log.i(logTag, "Is Bluetooth Enabled: False");
            return false;}
    }

    /**
     * Called when required permissions are lacking
     * <br>
     * Shows an appropriate message dialogue, then finishes
     * @param messageTitle Message Title
     * @param message Message Text
     */
    private void missingBTPermissions(String messageTitle, String message) {
        new AlertDialog.Builder(this)
                .setTitle(messageTitle)
                .setMessage(message)
                .setNeutralButton(android.R.string.ok, (dialog, which) -> finish()).show();
        finish();
    }



    /**
     * Handles switching between idle, hosting and searching
     * @param newMode Mode to switch to
     * @see #btMode
     * @see #bt_Host()
     * @see #bt_Client()
     */
    protected void switchMode(int newMode){
        killThreads();
        btMode = (btMode==newMode) ? 0 : newMode;

        loadingDisplay.setVisibility(View.GONE);
        hostButton.setPressed(false);
        clientButton.setPressed(false);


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


    /** Starts {@link HostBluetoothThread}*/
    private void bt_Host(){
        thread = new HostBluetoothThread(this);
        thread.start();
    }

    /** Starts {@link ConnectBluetoothThread}*/
    private void bt_Client(){
        thread = new ConnectBluetoothThread(this);
        thread.start();
    }

    /** Attempts to stop {@link #thread} if running*/
    private void killThreads(){
        try {
            thread.interrupt();
        } catch (Exception e){Log.e(logTag, "Error closing thread", e);}
        thread = null;
    }


    /**
     * Called by a thread upon successful negotiation of a connection
     * <br>
     * Launches the multiplayer {@link game_Bluetooth game}
     * @param socket Connection Instance
     */
    public void successfulConnection(BluetoothSocket socket) {
        if (socket != null) {
            baseApplication.setBtConnection(socket);
            startActivity(new Intent(bluetoothConnectionActivity.this, game_Bluetooth.class));
        } else {Log.e(logTag, "Error initiating successful connection - btDevice was null");}
    }


}



