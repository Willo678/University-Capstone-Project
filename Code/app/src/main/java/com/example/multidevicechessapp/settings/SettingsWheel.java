package com.example.multidevicechessapp.settings;

import android.content.Context;
import android.content.Intent;
import android.view.Gravity;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.example.multidevicechessapp.R;

/**
 * A class that acts as entry to the {@link SettingsActivity}
 * <br>
 * Upon creating a new instance, will automatically set its image to the settings icon and place itself in the top right
 * @see SettingsWheel
 * @see android.widget.ImageButton
 */
public class SettingsWheel extends androidx.appcompat.widget.AppCompatImageButton {

    /**
     * Constructor, takes context of parent activity and automatically places itself in the top-right corner
     * @param context {@link Context} of parent {@link android.app.Activity Activity}
     */
    public SettingsWheel(@NonNull Context context) {
        super(context);


        this.setImageResource(R.drawable.settings_icon0);

        this.setBackground(null);
        this.setScaleType(ScaleType.FIT_XY);

        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(150, 150);
        layoutParams.gravity = Gravity.END;
        layoutParams.topMargin = (int) (30 * context.getResources().getDisplayMetrics().density + 0.5f);
        this.setLayoutParams(layoutParams);


        this.setOnClickListener(v -> context.startActivity(new Intent(context, SettingsActivity.class)));


    }

}
