package com.example.multidevicechessapp.game;


import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.ImageView;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class GameActivity extends BaseActivity {

    protected MediaPlayer sfx_move;

    ImageView boardDisplay;
    ImageView boardSelectionHighlight;
    int pastMoveHighlightColour = Color.argb(100, 255, 255, 0);
    int boardColor;
    ImageView[] pastMoveHighlights = new ImageView[2];
    Map<Integer, ImageView> boardPieces = new HashMap<>(32);
    ArrayList<ImageView> boardMoves = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sfx_move = MediaPlayer.create(this, R.raw.chess_move_2);
    }

}