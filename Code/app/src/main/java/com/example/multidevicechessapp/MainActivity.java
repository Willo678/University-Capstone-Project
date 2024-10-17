package com.example.multidevicechessapp;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.btConnector.bluetoothConnectionPage;

public class MainActivity extends AppCompatActivity {

    private Button singleplayerButton;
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

        singleplayerButton = (Button) findViewById(R.id.SinglePlayerButton);
        multiplayerButton = (Button) findViewById(R.id.MultiplayerButton);


        multiplayerButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                Log.i("Test", getPackageName());
                startActivity(new Intent(MainActivity.this, com.example.multidevicechessapp.btConnector.bluetoothConnectionPage.class));
                //setContentView(R.layout.activity_bluetooth_connection_page);
            }
        });
    }
}