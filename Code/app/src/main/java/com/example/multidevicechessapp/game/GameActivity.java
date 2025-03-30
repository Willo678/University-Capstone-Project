package com.example.multidevicechessapp.game;


import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.LightingColorFilter;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.preference.PreferenceManager;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.engine.Board;
import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.Point;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


public class GameActivity extends BaseActivity {


    protected btApplication app;
    protected MediaPlayer sfx_move;


    // Board Information
    protected Board b = new Board();
    protected ImageView boardDisplay;
    protected int boardSize = 0;
    protected int squareSize = 0;
    protected int[] boardXY = new int[2];
    protected int boardColor;



    // Board Overlay Display Information
    protected Map<Integer, ImageView> boardPieces = new HashMap<>(32);
    protected ArrayList<ImageView> boardMoves = new ArrayList<>();
    protected Map<String, Integer> takenPieces = new HashMap<>();
    protected ImageView[] pastMoveHighlights = new ImageView[2];
    protected ImageView boardSelectionHighlight;
    protected int pastMoveHighlightColour = Color.argb(100, 255, 255, 0);



    // Move Making Information
    protected Point start;
    protected ArrayList<Move> possibleMoves;



    // Player Information
    protected ConstraintLayout opponentInfoView;
    protected ConstraintLayout selfInfoView;
    protected ImageView opponentImage;
    protected ImageView selfImage;

    // Info follows format: Name, isHost, isWhite, etc.
    protected String[] selfInfo = new String[10];
    protected String[] opponentInfo = new String[10];





    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TypedValue val = new TypedValue(); getTheme().resolveAttribute(com.google.android.material.R.attr.colorSecondary, val, true);
        boardColor = val.data;


        app = (btApplication) getApplication();
        b.init_Board();


        //Gets preferences
        Map<String, ?> preferences = PreferenceManager.getDefaultSharedPreferences(getBaseContext()).getAll();
        Log.i("Preferences", preferences.toString());


        String username = (app.isHost) ? "HOST" : "CLIENT";
        if (preferences.containsKey("displayName")) {username = (String) preferences.get("displayName");}
        boolean prefersWhite = true;
        if (preferences.containsKey("chosenColour")) {prefersWhite = Objects.equals(preferences.get("chosenColour"), "1");}
        Log.i("Preferred colour", (preferences.get("chosenColour") + ": " +prefersWhite));
        selfInfo = new String[] {
                username,                                               //Username
                String.valueOf(app.isHost),                             //isHost
                String.valueOf(prefersWhite)                            //preferred colour
        };


        opponentInfoView = findViewById(R.id.game_opponentInfo);
        selfInfoView = findViewById(R.id.game_selfInfo);
        opponentImage = findViewById(R.id.game_OpponentImage);
        selfImage = findViewById(R.id.game_SelfImage);



        boardDisplay = findViewById(R.id.game_boardImage);
        boardDisplay.setColorFilter(new LightingColorFilter(boardColor, 0));
        boardSelectionHighlight = findViewById(R.id.game_boardSelectionHighlight);
        pastMoveHighlights[0] = findViewById(R.id.game_pastMoveHighlight1);
        pastMoveHighlights[1] = findViewById(R.id.game_pastMoveHighlight2);

        sfx_move = MediaPlayer.create(this, R.raw.chess_move_2);
    }

}