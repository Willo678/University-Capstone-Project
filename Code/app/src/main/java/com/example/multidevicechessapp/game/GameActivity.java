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
import com.example.multidevicechessapp.engine.Piece;
import com.example.multidevicechessapp.engine.Point;
import com.example.multidevicechessapp.util.ResourceHandler;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;


/**
 * Abstract base class for all game Activities
 * <br>
 * Stores all shared fields and code between the various activities
 * @see game_AI
 * @see game_passandplay
 * @see game_Bluetooth
 */
public abstract class GameActivity extends BaseActivity {

    /** Reference to {@link MediaPlayer} for playing sfx on {@link #MakeMove}*/
    protected MediaPlayer sfx_move;
    /** Tracks whether this is the first run of this activity*/
    protected boolean firstRun = true;
    /** Reference to thread for handling opponent if applicable*/
    protected Thread opponentThread = new Thread(()->{});


    // Board Information
    /** The {@link Board} object used in the backend of the application*/
    protected Board internalBoard = new Board();
    /** Reference to the Board background image displayed on the frontend*/
    protected ImageView boardDisplay;
    /** Size of the board in px, calculated if {@link #firstRun} in {@link #onWindowFocusChanged}*/
    protected int boardSize = 0;

    /** Size of the board in px, calculated at the same time as {@link #boardSize}*/
    protected int squareSize = 0;
    /** Top-left X&Y coordinates of the board, calculated at the same time as {@link #boardSize}*/
    protected int[] boardXY = new int[2];
    /** Colour of the board, derived from app theme*/
    protected int boardColor;



    // Board Overlay Display Information
    /** Stores each ImageView used to render {@link Piece Pieces}*/
    protected Map<Integer, ImageView> boardPieces = new HashMap<>(32);
    /** Stores each ImageView used to render available {@link Move Moves}*/
    protected ArrayList<ImageView> possibleMoveIcons = new ArrayList<>();
    /** Tracks the number of each kind of taken piece; e.g. <code>{"wPAWN":3, "bPAWN":1}</code>*/
    protected Map<String, Integer> takenPieces = new HashMap<>();
    /** Stores both ImageViews used to render start and end {@link Point Points} after {@link #MakeMove}*/
    protected ImageView[] pastMoveHighlights = new ImageView[2];

    /** Stores the ImageView used to render the currently selected grid location on {@link #boardInputEvent}*/
    protected ImageView boardSelectionHighlight;
    /** Colour of the overlay, used for {@link #pastMoveHighlights}*/
    protected int pastMoveHighlightColour = Color.argb(100, 255, 255, 0);



    // Move Making Information
    /** Whether the player is playing as White (true) or Black (false)*/
    protected boolean playingAsWhite = true;
    /** Whether it is White's turn*/
    protected boolean isWhiteTurn = true;
    /** Used during move selection, whether the player is selecting a piece to move (true), or a destination (false)*/
    protected boolean selectingSelf = true;
    /** Used during move selection, tracks starting move*/
    protected Point move_start;
    /** Used during move selection, available moves from {@link #move_start}*/
    protected ArrayList<Move> possibleMoves;



    // Player Information
    /** Reference to ConstraintLayout storing opponents information*/
    protected ConstraintLayout opponentInfoView;
    /** Reference to ConstraintLayout storing own information*/
    protected ConstraintLayout selfInfoView;
    /** Reference to ImageView storing opponents profile picture*/
    protected ImageView opponentImage;
    /** Reference to ImageView storing own profile picture*/
    protected ImageView selfImage;

    // Info follows format: Name, isHost, isWhite, etc.
    /**
     * Array of Strings, storing information relating to self.
     * <br>
     * Follows the format: Name, isHost, isWhite, etc.
     * @see #opponentInfo
     */
    protected String[] selfInfo = new String[10];
    /**
     * Array of Strings, storing information relating to opponent.
     * <br>
     * Follows the same format as own information.
     * @see #selfInfo
     */
    protected String[] opponentInfo = new String[10];


    /**
     * Super onCreate method for all game activities, sets fields such as {@link #opponentInfoView}, {@link #boardDisplay}, etc. now that layout has been loaded
     * <br>
     * Also responsible for initialising the board object and appropriately setting {@link #selfInfo}
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most
     *     recently supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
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

        internalBoard.init_Board();


        //Gets preferences
        Map<String, ?> preferences = PreferenceManager.getDefaultSharedPreferences(getBaseContext()).getAll();
        Log.i("Preferences", preferences.toString());


        String username = (baseApplication.isHost) ? "HOST" : "CLIENT";
        if (preferences.containsKey("displayName")) {username = (String) preferences.get("displayName");}
        boolean prefersWhite = true;
        if (preferences.containsKey("chosenColour")) {prefersWhite = Objects.equals(preferences.get("chosenColour"), "1");}
        Log.i("Preferred colour", (preferences.get("chosenColour") + ": " +prefersWhite));
        selfInfo = new String[] {
                username,                                               //Username
                String.valueOf(baseApplication.isHost),                 //isHost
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


    /** Method intended to be overridden, for non-shared code that is to be executed on first run*/
    protected void onFirstRun() {}

    /**
     * Detects whether window focus changed
     * <br>
     * Used to initialise some variables on {@link #firstRun}, such as {@link #boardSize} and {@link #boardXY}. Also calls {@link #onFirstRun}.
     * <br>
     * This is done here rather than in onCreate, because the layout has not properly inflated by that point.
     * @param hasFocus Whether the window of this activity has focus.
     *
     */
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



    /**
     * Overrides default touch event handling, and calculates whether the input event was within bounds of the {@link #boardDisplay}
     * <br>
     * If so, calculates which square of the board said input was on and calls {@link #boardInputEvent}
     * @param event The touch screen event being processed.
     *
     * @return Standard value returned by {@link android.app.Activity#onTouchEvent Super}
     */
    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (boardSize!=0 && squareSize!=0 && event.getAction()==MotionEvent.ACTION_DOWN){
            if (event.getY()<boardXY[1] || event.getY()>(boardXY[1]+boardSize)){return super.onTouchEvent(event);}
            int xSquare = (int) (event.getX()-boardXY[0])/squareSize;
            int ySquare = (int) (event.getY()-boardXY[1])/squareSize;

            boardInputEvent(xSquare, ySquare);
        }

        return super.onTouchEvent(event);
    }


    /**
     * Responsible for updating player information, setting appropriate profile images (Slightly different behaviour depending on game instance)
     * <br>
     * Calls {@link #displayBoard} and {@link #updateTurnDisplay} after updating information
     */
    @SuppressLint("SetTextI18n")
    protected void updateInfo() {

        if (this instanceof game_Bluetooth) {
            Log.i("Updating info", "Is opponent host: "+opponentInfo[1]);
            if (Objects.equals(opponentInfo[1], "true")){
                playingAsWhite = !Boolean.parseBoolean(opponentInfo[2]);
            } else {playingAsWhite = Boolean.parseBoolean(selfInfo[2]);}
            ((TextView) findViewById(R.id.game_OpponentName)).setText("Opponent - "+opponentInfo[0]);
            ((TextView) findViewById(R.id.game_SelfName)).setText("You - "+selfInfo[0]);
        } else if (this instanceof game_AI){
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

    /**
     * Updates the turn display indicator to indicate to the user which player's turn it is
     * @see #updateInfo
     * @see #boardInputEvent
     * @see #MakeMove
     */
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


    /**
     * Displays the current state of the {@link #internalBoard} object graphically from the correct perspective of the user
     * <br>
     * Called whenever the state of the board is updated
     * @see #boardXY
     * @see #boardSize
     * @see #boardPieces
     * @see #pastMoveHighlights
     */
    protected void displayBoard(){

        //Initialise piece icons
        if (boardPieces.isEmpty()){
            for (int i=0; i<32; i++){
                boardPieces.put(i, new ImageView(this));
                this.addContentView(boardPieces.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
            }
        }


        //Places piece icons (32 total)
        for (int i=0; i<32; i++){
            int x = internalBoard.pieceList_Get(i).getX();
            int y = internalBoard.pieceList_Get(i).getY();
            boolean isWhite = internalBoard.pieceList_Get(i).isWhite();


            ImageView im = boardPieces.get(i);

            //If piece has been taken or is null, hides icon and skips
            if (internalBoard.pieceList_Get(i)==null) {continue;}

            if (im!=null) {
                if (internalBoard.pieceList_Get(i).getX()==-1){im.setVisibility(View.GONE); continue;}

                //Allocates appropriate image resource for the piece type in question
                int resourceID = ResourceHandler.getPieceImage(internalBoard.pieceList_Get(i).getType(), isWhite);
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


    /**
     * Displays the list of {@link #possibleMoves} using {@link #possibleMoveIcons}
     * @see #boardXY
     * @see #boardSize
     * @see #boardInputEvent
     */
    protected void displayMoves() {

        //If arraylist of ImageViews is empty, initialises 32 new image views
        if (possibleMoveIcons.isEmpty()){
            for (int i=0; i<32; i++){
                possibleMoveIcons.add(new ImageView(this));
                this.addContentView(possibleMoveIcons.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
                possibleMoveIcons.get(i).setImageResource(R.drawable.possiblemove_0);
            }
        }

        //Hides each image view, just to be safe
        for (ImageView v : possibleMoveIcons){
            v.setVisibility(View.GONE);
        }

        //Checks player is not selecting themselves, then places ImageViews at correct locations and makes them visible
        if (!selectingSelf) {
            for (int i=0; i<possibleMoves.size(); i++){
                Move m = possibleMoves.get(i);
                possibleMoveIcons.get(i).setX(boardXY[0] + (squareSize * (m.end.x)));
                possibleMoveIcons.get(i).setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-m.end.y : m.end.y)));
                possibleMoveIcons.get(i).setVisibility(View.VISIBLE);
            }
        }

    }


    /**
     * Responsible for handling input within the board area of the screen
     * <br> <br>
     * Firstly {@link #selectingSelf} is true, allows the user to select a piece owned by themself, then displays available moves and sets {@link #selectingSelf} to false
     * <br>
     * Next, allows the user to selecting a move to make and either calls {@link #MakeMove} or sets {@link #selectingSelf} to true in the event of an invalid selection
     * @param xSquare The X-Coordinate of the input
     * @param ySquare The Y-Coordinate of the input
     * Note that input X&Y coordinates do not necessarily correspond to {@link Board} coordinates, as they depend on the perspective of the user
     * @see #MakeMove
     * @see #onTouchEvent
     * @see #boardSelectionHighlight
     * @see #displayMoves()
     */
    protected void boardInputEvent(int xSquare, int ySquare) {
        int y = (playingAsWhite || (this instanceof game_passandplay)) ? 7 - ySquare : ySquare;

        Point p = internalBoard.mailbox_Get(xSquare, y);
        boolean isSelfSelection = true;

        updateTurnDisplay();

        Log.i("Selection Highlight", "X: "+boardXY[0] + (squareSize * (xSquare)));
        Log.i("Selection Highlight", "Y: "+boardXY[1] + (squareSize * (ySquare)));


        if (this instanceof game_passandplay) {
            if (p == null || p.holding == null || p.holding.isWhite() != isWhiteTurn) {isSelfSelection=false;}
        } else {
            if (p == null || p.holding == null || p.holding.isWhite() != playingAsWhite) {isSelfSelection=false;}
        }


        if (isSelfSelection == selectingSelf || (move_start !=null && move_start.holding!=null && p!=null && p.holding!=null && move_start.holding.getType()==ChessType.KING && p.holding.getType()==ChessType.ROOK)) {

            boardSelectionHighlight.setX(boardXY[0] + (squareSize * (xSquare)));
            boardSelectionHighlight.setY(boardXY[1] + (squareSize * (ySquare)));
            boardSelectionHighlight.setVisibility(View.VISIBLE);

            if (selectingSelf) {
                move_start = p;
                possibleMoves = MoveGenerator.getPossibleLegalMoves(internalBoard, xSquare, y);
                if (!possibleMoves.isEmpty()) {
                    selectingSelf = false;
                }
            } else {
                int moveIndex = possibleMoves.indexOf(new Move(move_start, p));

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


    /**
     * Updates display of taken pieces next to each player's profile
     * @see #takenPieces
     * @see #MakeMove
     */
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


    /**
     * Makes a given move, always set to be originating from a user
     * @param m Move to be made
     * @see #MakeMove(boolean, Move)
     */
    protected void MakeMove(Move m) {
        MakeMove(true, m);
    }

    /**
     * <ul>
     *     <li>Makes a given {@link Move}</li>
     *     <li>Updates {@link #takenPieces} tracker</li>
     *     <li>Puts highlighted overlays over start and end position for UX</li>
     *     <li>Plays move sfx</li>
     *     <li>Checks for victory</li>
     *     <li>Checks for draw</li>
     *     <li>Toggles {@link #isWhiteTurn}</li>
     * </ul>
     * @param selfOriginating Whether the move originated from user input
     * @param m Move to be made
     */
    protected void MakeMove(boolean selfOriginating, Move m) {
        int x1 = m.start.x; int y1 = m.start.y;
        int x2 = m.end.x; int y2 = m.end.y;


        String taken = internalBoard.makeMove(x1, y1, x2, y2, m.moveType);
        if (!taken.isEmpty()){takenPieces.merge(taken, 1, Integer::sum); updateTakenDisplay();}


        //Highlights start position
        pastMoveHighlights[0].setX(boardXY[0] + (squareSize * (x1)));
        pastMoveHighlights[0].setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-y1 : y1)));
        pastMoveHighlights[0].setVisibility(View.VISIBLE);

        //Highlights end position
        pastMoveHighlights[1].setX(boardXY[0] + (squareSize * (x2)));
        pastMoveHighlights[1].setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-y2 : y2)));
        pastMoveHighlights[1].setVisibility(View.VISIBLE);



        sfx_move.start();


        if (MoveGenerator.isCheckMated(internalBoard, true)) {showEndDialogue(false);}
        if (MoveGenerator.isCheckMated(internalBoard, false)) {showEndDialogue(true);}

        if (internalBoard.n_half_moves>=50) {
            showEndDialogue("Game Draw", "Fifty moves have been played without capture or pawn movement", "The game has come to a draw");
        }


        isWhiteTurn = !isWhiteTurn;

        displayBoard();
        updateTakenDisplay();
        updateTurnDisplay();
    }


    /** onDestroy method, releases resources and interrupts any running threads*/
    @Override
    protected void onDestroy() {
        sfx_move.release();
        opponentThread.interrupt();
        super.onDestroy();
    }


    /**
     * This method is called if a move is to be made in which a {@link ChessType#PAWN Pawn} is to be promoted
     * <br>
     * Displays an overlay to the user, presenting them with options as to which {@link ChessType type} to promote to.
     * <br><br>
     * In the case of selection, then calls {@link #MakeMove}.
     * <br>
     * In the case of closing the dialogue, the user can choose to make a different move.
     * @param m Move to be made
     * @see #boardInputEvent
     * @see #MakeMove
     */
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


        dialog.setOnCancelListener(dialog1 -> {selectingSelf=true; Log.i("Dialogue Testing", "Cancelled");});

        dialog.show();
    }

    /**
     * Single parameter abstract version of {@link #showEndDialogue(String, String, String)}
     * <br>
     * Should be implemented to show an appropriate game end message
     * @param whiteWon Whether White won (true) or Black won (false)
     */
    protected abstract void showEndDialogue(boolean whiteWon);
    /**
     * Displays a 'game over' dialogue to the user, with given title and two messages
     * <br><br>
     * Upon exiting dialogue, finishes activity.
     * @param title Given title
     * @param msg1 Line 1
     * @param msg2 Line 2
     */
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