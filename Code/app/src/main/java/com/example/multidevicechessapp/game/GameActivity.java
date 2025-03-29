package com.example.multidevicechessapp.game;


import android.media.MediaPlayer;
import android.os.Bundle;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;


public class GameActivity extends BaseActivity {

    protected MediaPlayer sfx_move;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sfx_move = MediaPlayer.create(this, R.raw.chess_move_2);
    }

}