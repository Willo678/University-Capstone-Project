package com.example.multidevicechessapp.multiplayerGame;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.bluetooth.BluetoothSocket;
import android.graphics.Color;
import android.graphics.LightingColorFilter;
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

import com.example.multidevicechessapp.BaseActivity;
import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.chessEngine.Board;
import com.example.multidevicechessapp.chessEngine.ChessType;
import com.example.multidevicechessapp.chessEngine.Move;
import com.example.multidevicechessapp.chessEngine.MoveGenerator;
import com.example.multidevicechessapp.chessEngine.Point;
import com.example.multidevicechessapp.util.ChessImageResourceHandler;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

import androidx.preference.PreferenceManager;

public class multiplayer_game extends BaseActivity {

    final multiplayer_game self = this;

    btApplication app;
    BluetoothSocket socket;
    Thread opponentThread = new Thread(new btThread());

    boolean firstRun = true;


    // Info follows format:
    // Name, isHost, isWhite, etc.
    boolean playingAsWhite = true;
    String[] selfInfo = new String[10];
    String[] opponentInfo = new String[10];
    volatile int status = 2; //0=waiting for opponent, 1=waiting for user, 2=sending move
    volatile int[] move_broadcast = new int[]{};



    ImageView boardDisplay;
    ImageView boardSelectionHighlight;
    int pastMoveHighlightColour = Color.argb(100, 255, 255, 0);
    int boardColor;
    ImageView[] pastMoveHighlights = new ImageView[2];
    Map<Integer, ImageView> boardPieces = new HashMap<>(32);
    ArrayList<ImageView> boardMoves = new ArrayList<>();



    ConstraintLayout opponentInfoView;
    ConstraintLayout selfInfoView;
    ImageView opponentImage;
    ImageView selfImage;
    Map<String, Integer> takenPieces = new HashMap<>();




    Board b = new Board();
    int boardSize = 0;
    int squareSize = 0;




    boolean isWhiteTurn = true;
    int[] boardXY = new int[2];
    boolean selectingSelf = true;
    Point start;
    ArrayList<Move> possibleMoves;




    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_multiplayer_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TypedValue val = new TypedValue(); getTheme().resolveAttribute(com.google.android.material.R.attr.colorSecondary, val, true);
        boardColor = val.data;


        app = (btApplication) getApplication();
        socket = app.getBtConnection();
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






        opponentInfoView = findViewById(R.id.multiplayer_opponentInfo);
        selfInfoView = findViewById(R.id.multiplayer_selfInfo);
        opponentImage = findViewById(R.id.multiplayer_OpponentImage);
        selfImage = findViewById(R.id.multiplayer_SelfImage);



        boardDisplay = findViewById(R.id.multiplayer_boardImage);
        boardDisplay.setColorFilter(new LightingColorFilter(boardColor, 0));
        boardSelectionHighlight = findViewById(R.id.multiplayer_boardSelectionHighlight);
        pastMoveHighlights[0] = findViewById(R.id.multiplayer_pastMoveHighlight1);
        pastMoveHighlights[1] = findViewById(R.id.multiplayer_pastMoveHighlight2);



    }



    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        if (firstRun) {
            boardSize = boardDisplay.getMeasuredWidth();
            boardDisplay.getLocationOnScreen(boardXY);
            squareSize = (boardSize / 8);

            boardSelectionHighlight.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));
            boardSelectionHighlight.setVisibility(View.GONE);

            for (ImageView pastMove : pastMoveHighlights) {
                pastMove.setImageResource(R.drawable.board_selection4);
                pastMove.setColorFilter(new LightingColorFilter(1, pastMoveHighlightColour));
                pastMove.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));
                pastMove.setVisibility(View.GONE);
            }


            opponentThread.start();


            updateTurnDisplay();
            displayBoard();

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


    //Responsible for displaying the turn indicator above respective player's profile
    private void updateTurnDisplay(){
        TextView opponentIndicator = findViewById(R.id.multiplayer_opponent_turnIndicator);
        TextView selfIndicator = findViewById(R.id.multiplayer_self_turnIndicator);

        int g = View.GONE;
        int v = View.VISIBLE;


        boolean isMyTurn = status!=0;

        Log.i("Turn", "isWhiteTurn: "+isWhiteTurn+" , playingAsWhite:"+playingAsWhite+" , isMyTurn:"+isMyTurn);

        opponentIndicator.setVisibility((isMyTurn) ? g : v);
        selfIndicator.setVisibility((isMyTurn) ? v : g);

    }


    //Displays the pieces on the correct areas of the screen
    private void displayBoard(){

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


            //If piece has been taken or is null, hides icon and skips
            if (boardPieces.get(i) == null) {continue;}
            if (b.pieceList_Get(i).getX()==-1){boardPieces.get(i).setVisibility(View.GONE); continue;}

            //Allocates appropriate image resource for the piece type in question
            int resourceID = ChessImageResourceHandler.getPieceImage(b.pieceList_Get(i).getType(), isWhite);
            boardPieces.get(i).setImageResource(resourceID);

            //Sets appropriate image location on the board
            boardPieces.get(i).setX(boardXY[0]+(squareSize*(x)));
            boardPieces.get(i).setY(boardXY[1]+(squareSize*((playingAsWhite) ? 7-y : y)));
            boardPieces.get(i).bringToFront();
            boardPieces.get(i).setVisibility(View.VISIBLE);


        }
        //Brings past move highlights to front
        for (ImageView pastMove : pastMoveHighlights) {pastMove.bringToFront();}
    }



    //Displays a 'dot' overlay above available moves upon move selection
    private void displayMoves(){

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


    //Handles input events within the board area of the screen
    private void inputEvent(int xSquare, int ySquare){

        Log.i("inputEvent", "status: "+status);
        Log.i("inputEvent", "broadcast length: "+move_broadcast.length);

        int x = xSquare;
        int y = (playingAsWhite) ? 7-ySquare : ySquare;

        Point p = b.mailbox_Get(x, y);
        boolean isSelfSelection = true;

        updateTurnDisplay();

        if (status!=1){return;}

        if (p.holding == null || p.holding.isWhite()!= playingAsWhite){isSelfSelection=false;}


            if (isSelfSelection == selectingSelf || (start.holding!=null && p.holding!=null && start.holding.getType()==ChessType.KING && p.holding.getType()==ChessType.ROOK)) {

                boardSelectionHighlight.setX(boardXY[0] + (squareSize * (xSquare)));
                boardSelectionHighlight.setY(boardXY[1] + (squareSize * (ySquare)));
                boardSelectionHighlight.setVisibility(View.VISIBLE);

                if (selectingSelf) {
                    start = p;
                    possibleMoves = MoveGenerator.getPossibleLegalMoves(b, x, y);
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

    public void MakeMove(Move m){
        MakeMove(true, m.start.x, m.start.y, m.end.x, m.end.y, m.moveType);
        isWhiteTurn = !isWhiteTurn;
    }

    public void MakeMove(boolean selfOriginating, int x1, int y1, int x2, int y2, int type){
        if (selfOriginating){
            move_broadcast = new int[] {
                    x1, y1,
                    x2, y2,
                    type
            };
            status = 2;
        } else {
            status = 1;
        }
        String taken = b.makeMove(x1, y1, x2, y2, type);
        if (!taken.isEmpty()){takenPieces.merge(taken, 1, Integer::sum); updateTakenDisplay();}


        //Highlights start position
        pastMoveHighlights[0].setX(boardXY[0] + (squareSize * (x1)));
        pastMoveHighlights[0].setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-y1 : y1)));
        pastMoveHighlights[0].setVisibility(View.VISIBLE);

        //Highlights end position
        pastMoveHighlights[1].setX(boardXY[0] + (squareSize * (x2)));
        pastMoveHighlights[1].setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-y2 : y2)));
        pastMoveHighlights[1].setVisibility(View.VISIBLE);


        if (MoveGenerator.isCheckMated(b, true)) {showEndDialogue(false);}
        if (MoveGenerator.isCheckMated(b, false)) {showEndDialogue(true);}

        displayBoard();
        updateTakenDisplay();
        updateTurnDisplay();
    }


    //Responsible for displaying a list of taken pieces by each user's profile
    private void updateTakenDisplay(){

        LinearLayout whiteTakenPieces = findViewById(R.id.multiplayer_selfInfoTakenPieces);
        LinearLayout blackTakenPieces = findViewById(R.id.multiplayer_opponentInfoTakenPieces);

        //Removes, then re-adds all views
        whiteTakenPieces.removeAllViews();
        blackTakenPieces.removeAllViews();

        //Iterates through map of taken pieces and amounts,
        for (Map.Entry<String, Integer> e : takenPieces.entrySet()){
            String[] splitPiece = e.getKey().split(" ");
            boolean isWhite = Objects.equals(splitPiece[0], "W");

            //Gets appropriate image resource for taken piece
            int resourceID = ChessImageResourceHandler.getPieceImage(ChessType.valueOf(splitPiece[1]), isWhite);

            //Creates 'x' images and adds them to the display, where 'x' is number of taken pieces of that type
            for (int i=0; i<e.getValue(); i++){
                ImageView takenPiece = new ImageView(this);
                takenPiece.setImageResource(resourceID);
                takenPiece.setAdjustViewBounds(true);
                if (isWhite==playingAsWhite){
                    blackTakenPieces.addView(takenPiece);
                } else {whiteTakenPieces.addView(takenPiece);}
            }
        }
    }


    @SuppressLint("MissingPermission")
    public void updateInfo(){


        Log.i("Updating info", "Is opponent host: "+opponentInfo[1]);
        if (Objects.equals(opponentInfo[1], "true")){
            playingAsWhite = !Boolean.parseBoolean(opponentInfo[2]);
        } else {playingAsWhite = Boolean.parseBoolean(selfInfo[2]);}
        Log.i("Updating info", "Changed playingAsWhite to: " + playingAsWhite);

        status = playingAsWhite ? 1 : 0;
        Log.i("Updating info", "Status: "+status);

        int bPawn = R.drawable.piece_bpawn;
        int wPawn = R.drawable.piece_wpawn;

        selfImage.setImageResource((playingAsWhite) ? wPawn : bPawn);
        opponentImage.setImageResource((!playingAsWhite) ? wPawn : bPawn);
        ((TextView) findViewById(R.id.multiplayer_OpponentName)).setText("Opponent - "+opponentInfo[0]);
        ((TextView) findViewById(R.id.multiplayer_SelfName)).setText("You - "+selfInfo[0]);

        displayBoard();
        updateTurnDisplay();
    }


    //Handles promotion of pieces
    private void showPromotionDialogue(Move m) {
        //Creates new dialogue and gives it the appropriate layout
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialogue_promotion);

        //Gets respective ImageButtons
        ImageButton btnPromoteQueen = dialog.findViewById(R.id.promote_btn_queen);
        ImageButton btnPromoteKnight = dialog.findViewById(R.id.promote_btn_knight);
        ImageButton btnPromoteRook = dialog.findViewById(R.id.promote_btn_rook);
        ImageButton btnPromoteBishop = dialog.findViewById(R.id.promote_btn_bishop);

        //Sets appropriate images depending on which colour player is promoting
        btnPromoteQueen.setImageResource(ChessImageResourceHandler.getPieceImage(ChessType.QUEEN, playingAsWhite));
        btnPromoteKnight.setImageResource(ChessImageResourceHandler.getPieceImage(ChessType.KNIGHT, playingAsWhite));
        btnPromoteRook.setImageResource(ChessImageResourceHandler.getPieceImage(ChessType.ROOK, playingAsWhite));
        btnPromoteBishop.setImageResource(ChessImageResourceHandler.getPieceImage(ChessType.BISHOP, playingAsWhite));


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



    //Displays victory / loss message upon checkmate
    private void showEndDialogue(boolean whiteWon) {
        //Creates new dialogue and gives it the appropriate layout
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialogue_end);
        Objects.requireNonNull(dialog.getWindow()).setBackgroundDrawableResource(R.color.transparent);

        //Gets and sets message labels
        TextView msg1 = dialog.findViewById(R.id.endDialogue_message1);
        TextView msg2 = dialog.findViewById(R.id.endDialogue_message2);

        msg1.setText(((whiteWon) ? "White" : "Black")+" won!");
        if (whiteWon==playingAsWhite) {
            msg2.setText("Congratulations!");
        } else {
            msg2.setText("Better luck next time!");
        }


        //Sets button and cancel listeners to exit activity
        Button btnExit = dialog.findViewById(R.id.endDialogue_exit);
        btnExit.setOnClickListener(dialogX -> {
            opponentThread.interrupt(); finish();});
        dialog.setOnCancelListener(dialogX -> {
            opponentThread.interrupt(); finish();});


        dialog.show();
    }



    private class btThread implements Runnable{

        public btThread(){}


        public void run() {

            try (Scanner reader = new Scanner(socket.getInputStream());
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true))
            {
                try {
                    for (String s : selfInfo){
                        writer.println(s);
                    }

                    ArrayList<String> tmpInfo = new ArrayList<>();
                    for (String ignored : selfInfo) {
                        tmpInfo.add(reader.nextLine());
                    }

                    Log.i("Info", "SelfInfo: "+ Arrays.toString(selfInfo));
                    Log.i("Info", "OppInfo: "+tmpInfo);


                    synchronized (self){
                        runOnUiThread(() -> {
                            opponentInfo = tmpInfo.toArray(new String[0]);
                            self.updateInfo();
                            self.updateTurnDisplay();
                            self.displayBoard();
                        });
                    }


                    while (!Thread.currentThread().isInterrupted()){
                        try {
                            if (status == 2 && move_broadcast.length==5) {
                                String outLine = "MAKEMOVE "
                                        + move_broadcast[0] + ","
                                        + move_broadcast[1] + ","
                                        + move_broadcast[2] + ","
                                        + move_broadcast[3] + ","
                                        + move_broadcast[4];
                                writer.println(outLine);
                                self.move_broadcast = new int[]{};
                                status = 0;
                                Log.i("Sending", outLine);
                            }
                            if (status == 0) {
                                String line = reader.nextLine();
                                Log.i("Recieving", line);
                                String[] splitLine = line.split(" ");

                                if (Objects.equals(splitLine[0], "MAKEMOVE")) {
                                    status = 1;
                                    int[] coords = Arrays.stream(splitLine[1].split(",")).mapToInt(Integer::parseInt).toArray();

                                    runOnUiThread(() -> self.MakeMove(false, coords[0], coords[1], coords[2], coords[3], coords[4]));

                                }
                            }

                        } catch (Exception ignored){}
                    }
                    Log.i("Bluetooth Thread", "Thread Interrupted");
                } catch (Exception e) {
                    Log.e("Bluetooth Thread", e.getMessage());
                    writer.println("ERROR "+ e.getMessage());
                }
            } catch (Exception e){
                Log.e("Bluetooth Thread", e.toString());}
            finally {
                Log.i("Bluetooth Thread", "Thread ended");
                Log.i("Bluetooth Thread", socket.toString());
            }
        }


    }





}

