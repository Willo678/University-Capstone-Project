package com.example.multidevicechessapp.game;


import android.media.MediaPlayer;
import android.os.Bundle;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;


public class GameActivity extends BaseActivity {

    final GameActivity self = this;
    MediaPlayer move_audio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        move_audio = MediaPlayer.create(this, R.raw.chess_move_2);
    }
}