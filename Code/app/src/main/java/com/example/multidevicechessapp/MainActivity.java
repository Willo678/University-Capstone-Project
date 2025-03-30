package com.example.multidevicechessapp;

import android.Manifest;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.game.multiplayer.btConnector.bluetoothConnectionPage;
import com.example.multidevicechessapp.settings.SettingsWheel;
import com.example.multidevicechessapp.game.singleplayer.singleplayer_ai;
import com.example.multidevicechessapp.game.singleplayer.singleplayer_passandplay;

public class MainActivity extends BaseActivity {

    private Button singleplayerButton;
    private Button passplayButton;
    private Button multiplayerButton;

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

        SettingsWheel settingsWheel = new SettingsWheel(this);
        this.addContentView(settingsWheel, settingsWheel.getLayoutParams());


        singleplayerButton = findViewById(R.id.main_SinglePlayerButton);
        passplayButton = findViewById(R.id.main_PassplayButton);
        multiplayerButton = findViewById(R.id.main_MultiplayerButton);

        singleplayerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, singleplayer_ai.class));
            }
        });

        passplayButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, singleplayer_passandplay.class));
            }
        });

        multiplayerButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                if (BluetoothEnabled()) {
                    startActivity(new Intent(MainActivity.this, bluetoothConnectionPage.class));
                } else {
                    requestBluetoothPermissions();
                }
            }
        });
    }

    private void requestBluetoothPermissions(){
        BluetoothManager btManager = getSystemService(BluetoothManager.class);
        BluetoothAdapter btAdapter = btManager.getAdapter();

        //Device does not support Bluetooth
        if (btAdapter == null) {
            showDialogue("This device does not support Bluetooth", "Unfortunately, your device does not support Bluetooth functionality. As such, this part of the app will not work.");
        }
        String[] permissions = new String[] {
                "android.permission.BLUETOOTH_SCAN",
                "android.permission.BLUETOOTH_ADVERTISE",
                "android.permission.BLUETOOTH_CONNECT",
                "android.permission.BLUETOOTH_ADMIN",

        };
        requestPermissions(permissions, 1);
    }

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
                startActivity(new Intent(MainActivity.this, bluetoothConnectionPage.class));
            } else {showDialogue("Please Enable Bluetooth", "This part of the app requires Bluetooth functionality. Please accept the requested permissions to proceed.");}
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
}