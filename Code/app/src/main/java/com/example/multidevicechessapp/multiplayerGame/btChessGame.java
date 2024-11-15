package com.example.multidevicechessapp.multiplayerGame;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothSocket;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.chessEngine.Board;
import com.example.multidevicechessapp.chessEngine.Move;
import com.example.multidevicechessapp.chessEngine.MoveGenerator;
import com.example.multidevicechessapp.chessEngine.Point;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

public class btChessGame extends AppCompatActivity {

    btApplication app;
    BluetoothSocket socket;
    Thread commThread = new Thread(new btThread());



    // Info follows format:
    // Name, isHost, isWhite, etc.
    boolean playingAsWhite = true;
    String[] selfInfo = new String[10];
    String[] opponentInfo = new String[10];



    TextView opponentInfoView;
    LinearLayout selfInfoView;
    ImageView boardDisplay;
    ImageView boardSelection;
    Map<Integer, ImageView> boardPieces = new HashMap<>(32);
    ArrayList<ImageView> boardMoves = new ArrayList<>();





    Board b = new Board();
    boolean isWhiteTurn = true;
    int boardSize = 0;
    int squareSize = 0;
    int[] boardXY = new int[2];
    boolean selectingSelf = true;
    Point start;
    ArrayList<Move> possibleMoves;




    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bt_chess_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        app = (btApplication) getApplication();
        socket = app.getBtConnection();
        b.init_Board();

        selfInfo = new String[] {
                app.username,
                String.valueOf(app.isHost),
                String.valueOf(app.isHost)
        };



        opponentInfoView = (TextView) findViewById(R.id.tmpOpponentInfo); opponentInfoView.setText(socket.getRemoteDevice().getAddress());
        selfInfoView = (LinearLayout) findViewById(R.id.selfInfo);


        boardDisplay = (ImageView) findViewById(R.id.boardImage);
        boardSelection = (ImageView) findViewById(R.id.boardSelection);


    }


    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        boardSize = boardDisplay.getMeasuredWidth();
        boardDisplay.getLocationOnScreen(boardXY);
        squareSize = (int) ((boardSize/8));
        boardSelection.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));

        Log.i("Starting Thread", "Starting");
        commThread.start();
        Log.i("Starting Thread", "Started");


        updateTurnDisplay();
        displayBoard();
    }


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

    private void updateTurnDisplay(){
        TextView opponentIndicator = (TextView) findViewById(R.id.opponent_turnIndicator);
        TextView selfIndicator = (TextView) findViewById(R.id.self_turnIndicator);

        int g = View.GONE;
        int v = View.VISIBLE;

        opponentIndicator.setVisibility((isWhiteTurn==playingAsWhite) ? g : v);
        selfIndicator.setVisibility((isWhiteTurn==playingAsWhite) ? v : g);

    }


    private void displayBoard(){

        //Initialise board
        if (boardPieces.isEmpty()){
            for (int i=0; i<32; i++){
                boardPieces.put(i, new ImageView(this));
                this.addContentView(boardPieces.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
            }
        }



        for (int i=0; i<32; i++){
            int x = b.pieceList_Get(i).getX();
            int y = b.pieceList_Get(i).getY();
            boolean isWhite = b.pieceList_Get(i).isWhite();

            if (b.pieceList_Get(i).getX()==-1){boardPieces.get(i).setVisibility(View.GONE); continue;}

            int resourceID;
            switch (b.pieceList_Get(i).getType()) {
                case KING:
                    resourceID = (isWhite) ? R.drawable.piece_wking : R.drawable.piece_bking;
                    break;
                case QUEEN:
                    resourceID = (isWhite) ? R.drawable.piece_wqueen : R.drawable.piece_bqueen;
                    break;
                case BISHOP:
                    resourceID = (isWhite) ? R.drawable.piece_wbishop : R.drawable.piece_bbishop;
                    break;
                case KNIGHT:
                    resourceID = (isWhite) ? R.drawable.piece_wknight : R.drawable.piece_bknight;
                    break;
                case ROOK:
                    resourceID = (isWhite) ? R.drawable.piece_wrook : R.drawable.piece_brook;
                    break;
                case PAWN:
                    resourceID = (isWhite) ? R.drawable.piece_wpawn : R.drawable.piece_bpawn;
                    break;
                default:
                    continue;
            }
            boardPieces.get(i).setImageResource(resourceID);


            boardPieces.get(i).setX(boardXY[0]+(squareSize*(x)));
            boardPieces.get(i).setY(boardXY[1]+(squareSize*((playingAsWhite) ? 7-y : y)));
            boardPieces.get(i).bringToFront();
            boardPieces.get(i).setVisibility(View.VISIBLE);

        }

    }



    private void displayMoves(){

        if (boardMoves.isEmpty()){
            for (int i=0; i<32; i++){
                boardMoves.add(new ImageView(this));
                this.addContentView(boardMoves.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
                boardMoves.get(i).setImageResource(R.drawable.possiblemove_0);
            }
        }

        for (ImageView v : boardMoves){
            v.setVisibility(View.GONE);
        }

        if (!selectingSelf) {
            for (int i=0; i<possibleMoves.size(); i++){

                Move m = possibleMoves.get(i);
                boardMoves.get(i).setX(boardXY[0] + (squareSize * (m.end.x)));
                boardMoves.get(i).setY(boardXY[1] + (squareSize * ((playingAsWhite) ? 7-m.end.y : m.end.y)));
                boardMoves.get(i).setVisibility(View.VISIBLE);
            }
        }


    }


    private void inputEvent(int xSquare, int ySquare){


        int x = xSquare;
        int y = (playingAsWhite) ? 7-ySquare : ySquare;

        Point p = b.mailbox_Get(x, y);
        boolean isSelfSelection = true;
        if (p.holding == null || p.holding.isWhite()!= isWhiteTurn){isSelfSelection=false;}

            if (isSelfSelection == selectingSelf) {

                boardSelection.setX(boardXY[0] + (squareSize * (xSquare)));
                boardSelection.setY(boardXY[1] + (squareSize * (ySquare)));
                boardSelection.setVisibility(View.VISIBLE);

                if (selectingSelf) {
                    start = p;
                    possibleMoves = MoveGenerator.getPossibleLegalMoves(b, x, y);
                    if (!possibleMoves.isEmpty()) {
                        selectingSelf = false;
                    }
                } else {
                    int moveIndex = possibleMoves.indexOf(new Move(start, p));
                    if (moveIndex!=-1){
                        b.makeMove(possibleMoves.get(moveIndex));
                        isWhiteTurn = !isWhiteTurn;
                    }
                    selectingSelf = true;
                }
            } else {
                boardSelection.setVisibility(View.GONE);
                selectingSelf = true;
                possibleMoves = new ArrayList<>();
            }
        displayMoves();


        updateTurnDisplay();
        displayBoard();
    }

    public void updateInfo(){
        Log.i("Updating info", opponentInfo[1]);
        if (Objects.equals(opponentInfo[1], String.valueOf(true))){
            Log.i("Updating info", "Changed playingAsWhite to: " + opponentInfo[2]);
            playingAsWhite = !Boolean.parseBoolean(opponentInfo[2]);
        }
    }



    private class btThread implements Runnable{

        public btThread(){}


        public void run() {

            Log.i("Debugging", "1");

            try (Scanner reader = new Scanner(socket.getInputStream());
                 PrintWriter writer = new PrintWriter(socket.getOutputStream(), true))
            {
                Log.i("Debugging", "2");
                try {
                    Log.i("Debugging", "3");
                    for (String s : selfInfo){
                        writer.println(s);
                        Log.i("Debugging", "3.05");
                    }
                    Log.i("Debugging", "3.1");
                    ArrayList<String> tmpInfo = new ArrayList<>();
                    for (String s : selfInfo) {
                        tmpInfo.add(reader.nextLine());
                    }
                    Log.i("Debugging", "3.2");
                    opponentInfo = tmpInfo.toArray(new String[0]);


                    updateInfo();
                    displayBoard();

                    Log.i("Debugging", "4");
                    while (!Thread.currentThread().isInterrupted()){






                    }
                    Log.i("Debugging", "5");
                } catch (Exception e) {
                    writer.println("ERROR "+ e.getMessage());
                }
            } catch (Exception e){
                Log.e("Bluetooth Thread", e.toString());}
            finally {
                Log.i("Bluetooth Thread", "Thread ended");
            }
        }


    }





}

