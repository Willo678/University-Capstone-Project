package com.multidevicechessapp;

import android.Manifest;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.multidevicechessapp.base.BaseActivity;
import com.multidevicechessapp.game.game_AI;
import com.multidevicechessapp.game.game_passandplay;
import com.multidevicechessapp.game.multiplayer_btConnector.bluetoothConnectionActivity;
import com.multidevicechessapp.util.SettingsWheelView;

/**
 * Homescreen Activity for the application, allows for user to select game mode and ensures Bluetooth permissions for Multiplayer mode
 * @see #onCreate
 */
public class MainActivity extends BaseActivity {

    /**
     * onCreate method for {@link MainActivity} - Sets button listeners and creates settings wheel object
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.bt_connectionPage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SettingsWheelView settingsWheel = new SettingsWheelView(this);
        this.addContentView(settingsWheel, settingsWheel.getLayoutParams());


        Button singleplayerButton = findViewById(R.id.main_SinglePlayerButton);
        Button passplayButton = findViewById(R.id.main_PassplayButton);
        Button multiplayerButton = findViewById(R.id.main_MultiplayerButton);

        singleplayerButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, game_AI.class)));

        passplayButton.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, game_passandplay.class)));

        multiplayerButton.setOnClickListener(v -> {
            if (BluetoothEnabled()) {
                startActivity(new Intent(MainActivity.this, bluetoothConnectionActivity.class));
            } else {
                requestBluetoothPermissions();
            }
        });

        logTag = "Home Activity";
    }

    /**
     * Requests Bluetooth permissions from the user; displays appropriate message if denied or device does not support the feature
     * @see #onRequestPermissionsResult
     */
    private void requestBluetoothPermissions(){
        BluetoothManager btManager = getSystemService(BluetoothManager.class);
        BluetoothAdapter btAdapter = btManager.getAdapter();

        //Device does not support Bluetooth
        if (btAdapter == null) {
            showDialogue("This device does not support Bluetooth", "Unfortunately, your device does not support Bluetooth functionality. As such, this part of the app will not work.");
        } else {
            String[] permissions = new String[] {
                    "android.permission.BLUETOOTH_SCAN",
                    "android.permission.BLUETOOTH_ADVERTISE",
                    "android.permission.BLUETOOTH_CONNECT",
                    "android.permission.BLUETOOTH_ADMIN",

            };
            requestPermissions(permissions, 1);
        }
    }

    /**
     * Handles the result of requesting Bluetooth permissions from the user
     * @param requestCode The request code passed in {@link #requestPermissions}
     * @param permissions The requested permissions. Never null.
     * @param grantResults The grant results for the corresponding permissions
     *     which is either {@link android.content.pm.PackageManager#PERMISSION_GRANTED}
     *     or {@link android.content.pm.PackageManager#PERMISSION_DENIED}. Never null.
     * @see #requestBluetoothPermissions
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults){
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode==1){
            boolean success = true;
            for (Integer i : grantResults){
                if (i == -1) {
                    success = false;
                    break;
                }
            }
            if (success) {
                startActivity(new Intent(MainActivity.this, bluetoothConnectionActivity.class));
            } else {showDialogue("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please accept the requested permissions to proceed.");}
        }
    }

    /**
     * Helper method; checks whether Bluetooth permissions have been enabled
     * @return Boolean - whether enabled
     */
    private boolean BluetoothEnabled(){
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED){
            Log.i(logTag, "Is Bluetooth Enabled: True");
            return true;
        }else {
            Log.i(logTag, "Is Bluetooth Enabled: False");
            return false;}
    }

    /**
     * Helper method; shows an {@link AlertDialog} with a given title and message
     * @param title Given title
     * @param message Given message
     */
    private void showDialogue(String title, String message){
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setNeutralButton(android.R.string.ok, (dialog, which) -> finish()).show();
    }
}