package com.example.multidevicechessapp.game.multiplayer;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothSocket;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.engine.ChessType;
import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.MoveGenerator;
import com.example.multidevicechessapp.engine.Point;
import com.example.multidevicechessapp.game.GameActivity;
import com.example.multidevicechessapp.util.ResourceHandler;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;

public class multiplayer_game extends GameActivity {


    BluetoothSocket socket;



    volatile int status = 2; //0=waiting for opponent, 1=waiting for user, 2=sending move
    volatile int[] move_broadcast = new int[]{};











    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        socket = app.getBtConnection();
        opponentThread = new Thread(new btThread());
    }



    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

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
    protected void updateTurnDisplay(){
        super.updateTurnDisplay();

    }


    //Displays the pieces on the correct areas of the screen
    protected void displayBoard(){
        super.displayBoard();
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

    @Override
    protected void MakeMove(Move m){
        MakeMove(true, m);
        isWhiteTurn = !isWhiteTurn;
    }

    @Override
    protected void MakeMove(boolean selfOriginating, Move m){
        int x1 = m.start.x; int y1 = m.start.y;
        int x2 = m.end.x; int y2 = m.end.y;

        if (selfOriginating){
            move_broadcast = new int[] {
                    x1, y1,
                    x2, y2,
                    m.moveType
            };
            status = 2;
        } else {
            status = 1;
        }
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


        if (MoveGenerator.isCheckMated(b, true)) {showEndDialogue(false);}
        if (MoveGenerator.isCheckMated(b, false)) {showEndDialogue(true);}

        displayBoard();
        updateTakenDisplay();
        updateTurnDisplay();

        sfx_move.start();
    }


    //Responsible for displaying a list of taken pieces by each user's profile
    private void updateTakenDisplay(){

        LinearLayout whiteTakenPieces = findViewById(R.id.game_selfInfoTakenPieces);
        LinearLayout blackTakenPieces = findViewById(R.id.game_opponentInfoTakenPieces);

        //Removes, then re-adds all views
        whiteTakenPieces.removeAllViews();
        blackTakenPieces.removeAllViews();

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
                    blackTakenPieces.addView(takenPiece);
                } else {whiteTakenPieces.addView(takenPiece);}
            }
        }
    }


    @SuppressLint("MissingPermission")
    protected void updateInfo(){
        super.updateInfo();

        status = playingAsWhite ? 1 : 0;
        Log.i("Updating info", "Status: "+status);
    }


    //Handles promotion of pieces
    protected void showPromotionDialogue(Move m) {
        super.showPromotionDialogue(m);
    }



    //Displays victory / loss message upon checkmate
    private void showEndDialogue(boolean whiteWon) {
        String msg1 = (((whiteWon) ? "White" : "Black")+" won!");
        String msg2 = (whiteWon==playingAsWhite) ? ("Congratulations!") : "Better luck next time!";

        super.showEndDialogue("Game Over", msg1, msg2);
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


                    runOnUiThread(() -> {
                        opponentInfo = tmpInfo.toArray(new String[0]);
                        updateInfo();
                        updateTurnDisplay();
                        displayBoard();
                    });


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
                                runOnUiThread(()->move_broadcast=new int[]{});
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

                                    runOnUiThread(() -> MakeMove(false, new Move(new Point(coords[0], coords[1]), new Point(coords[2], coords[3]), coords[4])));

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

