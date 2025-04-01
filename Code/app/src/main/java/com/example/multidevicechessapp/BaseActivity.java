package com.example.multidevicechessapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import com.example.multidevicechessapp.util.ResourceHandler;

import java.util.Map;

public class BaseActivity extends AppCompatActivity {


    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, @Nullable String key) {

            Handler h = new Handler();
            h.postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateOptions();
                    runOnUiThread(BaseActivity.this::recreate);
                }
            }, 200);


        }
    };


    private void updateOptions() {
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getBaseContext());
        int resourceID;
        int option = Integer.parseInt(preferences.getString("theme", "0"));
        switch (option) {
            case 0:
                resourceID = R.style.DefaultStyle;
                break;
            case 1:
                resourceID = R.style.DarkStyle;
                break;
            case 2:
                resourceID = R.style.GreenStyle;
                break;
            case 3:
                resourceID = R.style.GrayStyle;
                break;
            default:
                resourceID = R.style.DefaultStyle;
                break;
        }

        setTheme(resourceID);

        ResourceHandler.drawBorders = !preferences.getString("border", "0").equals("0");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateOptions();
        

        PreferenceManager.getDefaultSharedPreferences(this).registerOnSharedPreferenceChangeListener(preferenceChangeListener);


    }

}