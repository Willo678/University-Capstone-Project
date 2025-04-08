package com.example.multidevicechessapp.game;


import android.annotation.SuppressLint;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.LightingColorFilter;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.preference.PreferenceManager;

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.baseApplication;
import com.example.multidevicechessapp.engine.Board;
import com.example.multidevicechessapp.engine.ChessType;
import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.MoveGenerator;
import com.example.multidevicechessapp.engine.Point;
import com.example.multidevicechessapp.game.multiplayer.bluetooth_game;
import com.example.multidevicechessapp.game.multiplayer.passandplay_game;
import com.example.multidevicechessapp.game.singleplayer.AI_game;
import com.example.multidevicechessapp.util.ResourceHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * Abstract base class for all game Activities
 * @see AI_game
 * @see passandplay_game
 * @see bluetooth_game
 */
public abstract class GameActivity extends BaseActivity {


    protected baseApplication app;
    protected MediaPlayer sfx_move;
    protected boolean firstRun = true;
    protected Thread opponentThread = new Thread(()->{});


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
    protected boolean playingAsWhite = true;
    protected boolean isWhiteTurn = true;
    protected boolean selectingSelf = true;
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

        getTheme().resolveAttribute(com.google.android.material.R.attr.colorAccent, val, true);
        pastMoveHighlightColour = val.data;

        app = (baseApplication) getApplication();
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

        sfx_move = ResourceHandler.getMoveSound(this);
    }


    protected abstract void onFirstRun();

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (firstRun) {
            boardSize = boardDisplay.getMeasuredWidth();
            boardDisplay.getLocationOnScreen(boardXY);
            squareSize = (boardSize / 8);

            boardSelectionHighlight.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));
            boardSelectionHighlight.setVisibility(View.INVISIBLE);

            for (ImageView pastMove : pastMoveHighlights) {
                pastMove.setImageResource(R.drawable.board_selection4);
                pastMove.setColorFilter(new LightingColorFilter(1, pastMoveHighlightColour));
                pastMove.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));
                pastMove.setVisibility(View.INVISIBLE);
            }

            updateInfo();
            updateTurnDisplay();
            displayBoard();

            onFirstRun();
            opponentThread.start();

            firstRun = false;
        }
    }


    //Overrides default touch event handling, detects if touch was within bounds of board
    //If so, calculates which square of the board the input was on
    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (boardSize!=0 && squareSize!=0 && event.getAction()==MotionEvent.ACTION_DOWN){
            if (event.getY()<boardXY[1] || event.getY()>(boardXY[1]+boardSize)){return super.onTouchEvent(event);}
            int xSquare = (int) (event.getX()-boardXY[0])/squareSize;
            int ySquare = (int) (event.getY()-boardXY[1])/squareSize;

            inputEvent(xSquare, ySquare);
        }

        return super.onTouchEvent(event);
    }


    @SuppressLint("SetTextI18n")
    protected void updateInfo() {

        if (this instanceof bluetooth_game) {
            Log.i("Updating info", "Is opponent host: "+opponentInfo[1]);
            if (Objects.equals(opponentInfo[1], "true")){
                playingAsWhite = !Boolean.parseBoolean(opponentInfo[2]);
            } else {playingAsWhite = Boolean.parseBoolean(selfInfo[2]);}
            ((TextView) findViewById(R.id.game_OpponentName)).setText("Opponent - "+opponentInfo[0]);
            ((TextView) findViewById(R.id.game_SelfName)).setText("You - "+selfInfo[0]);
        } else if (this instanceof AI_game){
            playingAsWhite = Boolean.parseBoolean(selfInfo[2]);
            ((TextView) findViewById(R.id.game_OpponentName)).setText("Opponent - AI");
            ((TextView) findViewById(R.id.game_SelfName)).setText("You - "+selfInfo[0]);
        } else {
            ((TextView) findViewById(R.id.game_OpponentName)).setText("Black");
            ((TextView) findViewById(R.id.game_SelfName)).setText("White");
        }

        Log.i("Updating info", "Changed playingAsWhite to: " + playingAsWhite);



        int bPawn = R.drawable.profile_black;
        int wPawn = R.drawable.profile_white;

        selfImage.setImageResource((playingAsWhite) ? wPawn : bPawn);
        opponentImage.setImageResource((!playingAsWhite) ? wPawn : bPawn);

        displayBoard();
        updateTurnDisplay();
    }

    protected void updateTurnDisplay() {
        TextView opponentIndicator = findViewById(R.id.game_opponent_turnIndicator);
        TextView selfIndicator = findViewById(R.id.game_self_turnIndicator);

        int g = View.GONE;
        int v = View.VISIBLE;


        boolean isMyTurn = playingAsWhite==isWhiteTurn;

        Log.i("Turn", "isWhiteTurn: "+isWhiteTurn+" , playingAsWhite:"+playingAsWhite+" , isMyTurn:"+isMyTurn);

        opponentIndicator.setVisibility((isMyTurn) ? g : v);
        selfIndicator.setVisibility((isMyTurn) ? v : g);
    }



    protected void displayBoard(){

        //Initialise board
        if (boardPieces.isEmpty()){
            for (int i=0; i<32; i++){
                boardPieces.put(i, new ImageView(this));
                this.addContentView(boardPieces.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
            }
        }


        //Places piece icons (32 total)
        for (int i=0; i<32; i++){
            int x = b.pieceList_Get(i).getX();
            int y = b.pieceList_Get(i).getY();
            boolean isWhite = b.pieceList_Get(i).isWhite();


            ImageView im = boardPieces.get(i);

            //If piece has been taken or is null, hides icon and skips
            if (b.pieceList_Get(i)==null) {continue;}

            if (im!=null) {
                if (b.pieceList_Get(i).getX()==-1){im.setVisibility(View.GONE); continue;}

                //Allocates appropriate image resource for the piece type in question
                int resourceID = ResourceHandler.getPieceImage(b.pieceList_Get(i).getType(), isWhite);
                im.setImageResource(resourceID);

                //Sets appropriate image location on the board
                im.setX(boardXY[0]+(squareSize*(x)));
                im.setY(boardXY[1]+(squareSize*((playingAsWhite) ? 7-y : y)));
                im.bringToFront();
                im.setVisibility(View.VISIBLE);
            }
        }
        //Brings past move highlights to front
        for (ImageView pastMove : pastMoveHighlights) {pastMove.bringToFront();}
        boardSelectionHighlight.bringToFront();
    }


    protected void displayMoves() {

        //If arraylist of ImageViews is empty, initialises 32 new image views
        if (boardMoves.isEmpty()){
            for (int i=0; i<32; i++){
                boardMoves.add(new ImageView(this));
                this.addContentView(boardMoves.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
                boardMoves.get(i).setImageResource(R.drawable.possiblemove_0);
            }
        }

        //Hides each image view, just to be safe
        for (ImageView v : boardMoves){
            v.setVisibility(View.GONE);
        }

        //Checks player is not selecting themselves, then places ImageViews at correct locations and makes them visible
        if (!selectingSelf) {
            for (int i=0; i<possibleMoves.size(); i++){
                Move m = possibleMoves.get(i);
                boardMoves.get(i).setX(boardXY[0] + (squareSize * (m.end.x)));
                boardMoves.get(i).setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-m.end.y : m.end.y)));
                boardMoves.get(i).setVisibility(View.VISIBLE);
            }
        }

    }


    protected void inputEvent(int xSquare, int ySquare) {
        int y = (playingAsWhite || (this instanceof passandplay_game)) ? 7 - ySquare : ySquare;

        Point p = b.mailbox_Get(xSquare, y);
        boolean isSelfSelection = true;

        updateTurnDisplay();

        Log.i("Selection Highlight", "X: "+boardXY[0] + (squareSize * (xSquare)));
        Log.i("Selection Highlight", "Y: "+boardXY[1] + (squareSize * (ySquare)));


        if (this instanceof passandplay_game) {
            if (p == null || p.holding == null || p.holding.isWhite() != isWhiteTurn) {isSelfSelection=false;}
        } else {
            if (p == null || p.holding == null || p.holding.isWhite() != playingAsWhite) {isSelfSelection=false;}
        }


        if (isSelfSelection == selectingSelf || (start!=null && start.holding!=null && p!=null && p.holding!=null && start.holding.getType()==ChessType.KING && p.holding.getType()==ChessType.ROOK)) {

            boardSelectionHighlight.setX(boardXY[0] + (squareSize * (xSquare)));
            boardSelectionHighlight.setY(boardXY[1] + (squareSize * (ySquare)));
            boardSelectionHighlight.setVisibility(View.VISIBLE);

            if (selectingSelf) {
                start = p;
                possibleMoves = MoveGenerator.getPossibleLegalMoves(b, xSquare, y);
                if (!possibleMoves.isEmpty()) {
                    selectingSelf = false;
                }
            } else {
                int moveIndex = possibleMoves.indexOf(new Move(start, p));

                if (moveIndex!=-1){

                    Move move = possibleMoves.get(moveIndex);
                    if (move.moveType>=3 && move.moveType<=6) {showPromotionDialogue(move);}
                    else {MakeMove(move);}


                }
                selectingSelf = true;
            }
        } else {
            boardSelectionHighlight.setVisibility(View.GONE);
            selectingSelf = true;
            possibleMoves = new ArrayList<>();
        }


        displayMoves();
        displayBoard();
        updateTurnDisplay();
    }



    protected void updateTakenDisplay() {
        LinearLayout selfTakenPieces = findViewById(R.id.game_selfInfoTakenPieces);
        LinearLayout opponentTakenPieces = findViewById(R.id.game_opponentInfoTakenPieces);

        //Removes, then re-adds all views
        selfTakenPieces.removeAllViews();
        opponentTakenPieces.removeAllViews();

        //Iterates through map of taken pieces and amounts,
        for (Map.Entry<String, Integer> e : takenPieces.entrySet()){
            String[] splitPiece = e.getKey().split(" ");
            boolean isWhite = Objects.equals(splitPiece[0], "W");

            //Gets appropriate image resource for taken piece
            int resourceID = ResourceHandler.getPieceImage(ChessType.valueOf(splitPiece[1]), isWhite);

            //Creates 'x' images and adds them to the display, where 'x' is number of taken pieces of that type
            for (int i=0; i<e.getValue(); i++){
                ImageView takenPiece = new ImageView(this);
                takenPiece.setImageResource(resourceID);
                takenPiece.setAdjustViewBounds(true);
                if (isWhite==playingAsWhite){
                    opponentTakenPieces.addView(takenPiece);
                } else {selfTakenPieces.addView(takenPiece);}
            }
        }
    }


    protected abstract void MakeMove(Move m);
    protected void MakeMove(boolean selfOriginating, Move m) {
        int x1 = m.start.x; int y1 = m.start.y;
        int x2 = m.end.x; int y2 = m.end.y;


        String taken = b.makeMove(x1, y1, x2, y2, m.moveType);
        if (!taken.isEmpty()){takenPieces.merge(taken, 1, Integer::sum); updateTakenDisplay();}


        //Highlights start position
        pastMoveHighlights[0].setX(boardXY[0] + (squareSize * (x1)));
        pastMoveHighlights[0].setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-y1 : y1)));
        pastMoveHighlights[0].setVisibility(View.VISIBLE);

        //Highlights end position
        pastMoveHighlights[1].setX(boardXY[0] + (squareSize * (x2)));
        pastMoveHighlights[1].setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-y2 : y2)));
        pastMoveHighlights[1].setVisibility(View.VISIBLE);


        displayBoard();
        updateTakenDisplay();
        updateTurnDisplay();

        sfx_move.start();

        if (b.n_half_moves>=50) {
            showEndDialogue("Game Draw", "Fifty moves have been played without capture or pawn movement", "The game has come to a draw");
        }

        isWhiteTurn = !isWhiteTurn;
    }


    @Override
    protected void onDestroy() {
        this.sfx_move.release();
        this.opponentThread.interrupt();
        super.onDestroy();
    }

    //Handles promotion of pieces
    protected void showPromotionDialogue(Move m) {
        //Creates new dialogue and gives it the appropriate layout
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialogue_promotion);

        //Gets respective ImageButtons
        ImageButton btnPromoteQueen = dialog.findViewById(R.id.promote_btn_queen);
        ImageButton btnPromoteKnight = dialog.findViewById(R.id.promote_btn_knight);
        ImageButton btnPromoteRook = dialog.findViewById(R.id.promote_btn_rook);
        ImageButton btnPromoteBishop = dialog.findViewById(R.id.promote_btn_bishop);

        //Sets appropriate images depending on which colour player is promoting
        btnPromoteQueen.setImageResource(ResourceHandler.getPieceImage(ChessType.QUEEN, playingAsWhite));
        btnPromoteKnight.setImageResource(ResourceHandler.getPieceImage(ChessType.KNIGHT, playingAsWhite));
        btnPromoteRook.setImageResource(ResourceHandler.getPieceImage(ChessType.ROOK, playingAsWhite));
        btnPromoteBishop.setImageResource(ResourceHandler.getPieceImage(ChessType.BISHOP, playingAsWhite));


        btnPromoteQueen.setOnClickListener(v -> {
            //Call promotion method
            Log.i("Dialogue Testing", "Attempting to promote to queen");
            m.moveType = 3;
            MakeMove(m);
            dialog.dismiss();
        });


        btnPromoteKnight.setOnClickListener(v -> {
            //Call promotion method
            Log.i("Dialogue Testing", "Attempting to promote to knight");
            m.moveType = 4;
            MakeMove(m);
            dialog.dismiss();
        });


        btnPromoteRook.setOnClickListener(v -> {
            //Call promotion method
            Log.i("Dialogue Testing", "Attempting to promote to rook");
            m.moveType = 5;
            MakeMove(m);
            dialog.dismiss();
        });


        btnPromoteBishop.setOnClickListener(v -> {
            //Call promotion method
            Log.i("Dialogue Testing", "Attempting to promote to bishop");
            m.moveType = 6;
            MakeMove(m);
            dialog.dismiss();
        });


        dialog.setOnCancelListener(dialog1 -> Log.i("Dialogue Testing", "Cancelled"));

        dialog.show();
    }

    protected void showEndDialogue(String title, String msg1, String msg2) {
        //Creates new dialogue and gives it the appropriate layout
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialogue_end);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(R.color.transparent);

        //Gets and sets message labels
        TextView label0 = dialog.findViewById(R.id.endDialogue_titleText);
        TextView label1 = dialog.findViewById(R.id.endDialogue_message1);
        TextView label2 = dialog.findViewById(R.id.endDialogue_message2);

        label0.setText(title);
        label1.setText(msg1);
        label2.setText(msg2);



        //Sets button and cancel listeners to exit activity
        Button btnExit = dialog.findViewById(R.id.endDialogue_exit);
        btnExit.setOnClickListener(dialogX -> finish());
        dialog.setOnCancelListener(dialogX -> finish());

        opponentThread.interrupt();

        dialog.show();
    }


}