package com.example.multidevicechessapp;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.preference.PreferenceManager;

import java.util.Map;

public class BaseActivity extends AppCompatActivity {


    private SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
        @Override
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, @Nullable String key) {

            Handler h = new Handler();
            h.postDelayed(new Runnable() {
                @Override
                public void run() {
                    updateTheme();
                    runOnUiThread(BaseActivity.this::recreate);
                }
            }, 200);


        }
    };


    private void updateTheme() {
        Map<String, ?> preferences = PreferenceManager.getDefaultSharedPreferences(getBaseContext()).getAll();
        int resourceID;
        int option = Integer.valueOf((String) ((preferences.containsKey("theme")) ? preferences.get("theme") : 0));
        switch (option) {
            case 0:
                resourceID = R.style.DefaultStyle;
                break;
            case 1:
                resourceID = R.style.OriginalStyle;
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

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateTheme();
        

        PreferenceManager.getDefaultSharedPreferences(this).registerOnSharedPreferenceChangeListener(preferenceChangeListener);


    }

}