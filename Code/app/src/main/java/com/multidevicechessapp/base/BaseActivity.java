package com.multidevicechessapp.base;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import com.multidevicechessapp.R;
import com.multidevicechessapp.util.ResourceHandler;

import java.util.concurrent.Executor;

/**
 * Base class for all activities within the app.
 * <br>
 * Responsible for automatically refreshing and applying options, such as Theme or Bordered-Pieces
 * @see #onCreate
 * @see #updateOptions()
 * @see SharedPreferences.OnSharedPreferenceChangeListener
 */
public class BaseActivity extends AppCompatActivity {

    /** String to be used as the tag whilst logging - should be overridden for each activity*/
    protected static String logTag = "multidevicechessapp";

    /** Listener that triggers whenever {@link SharedPreferences} is updated, calls {@link #updateOptions()} and recreates {@link android.app.Activity Activity}*/
    private final SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener = (sharedPreferences, key) -> {
        Executor h = Runnable::run;
        h.execute(() -> {
            updateOptions();
            runOnUiThread(BaseActivity.this::recreate);
        });


    };


    /**
     * Called upon {@link SharedPreferences} update, performs the following:
     * <ul>
     *     <li>Gets and sets new value of {@link R.style Theme}</li>
     *     <li>Gets and sets new value of {@link ResourceHandler#drawBorders}</li>
     * </ul>
     */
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

    /**
     * Default onCreate method for all activities; updates options then registers {@link #preferenceChangeListener}
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     *
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        updateOptions();

        PreferenceManager.getDefaultSharedPreferences(this).registerOnSharedPreferenceChangeListener(preferenceChangeListener);


    }

}