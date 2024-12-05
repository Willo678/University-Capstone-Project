package com.example.multidevicechessapp.settings;

import android.app.Activity;
import android.content.Context;
import android.graphics.Point;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.multidevicechessapp.R;

public class SettingsWheel extends androidx.appcompat.widget.AppCompatImageButton {


    public SettingsWheel(@NonNull Context context) {
        super(context);


        this.setImageResource(R.drawable.settings_icon0);

        this.setBackground(null);
        this.setScaleType(ScaleType.FIT_XY);

        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(150, 150);
        layoutParams.gravity = Gravity.END;
        layoutParams.topMargin = (int) (30 * context.getResources().getDisplayMetrics().density + 0.5f);
        this.setLayoutParams(layoutParams);


        this.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                context.startActivity(new Intent(context, com.example.multidevicechessapp.settings.SettingsActivity.class));
            }
        });


    }

}
