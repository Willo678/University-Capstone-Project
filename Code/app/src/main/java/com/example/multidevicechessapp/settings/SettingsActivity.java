package com.example.multidevicechessapp.settings;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.ActionBar;
import androidx.preference.PreferenceFragmentCompat;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;

/**
 * Activity for the app settings page, features a back button and {@link SettingsFragment}
 * @see #onCreate
 * @see android.content.SharedPreferences SharedPreferences
 * @see R.xml#root_preferences
 */
public class SettingsActivity extends BaseActivity {

    /**
     * onCreate method for the {@link SettingsActivity}
     * <br>
     * Begins the {@link SettingsFragment} and creates a back button to return from this activity
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_activity);
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings, new SettingsFragment())
                    .commit();
        }
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
        ImageButton backButton = findViewById(R.id.settings_exitButton);
        backButton.setOnClickListener(v -> finish());
    }


    public static class SettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.root_preferences, rootKey);
        }
    }
}