package com.example.multidevicechessapp.game.singleplayer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.example.multidevicechessapp.engine.ArtificialOpponent;
import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.MoveGenerator;
import com.example.multidevicechessapp.game.GameActivity;

public class singleplayer_game extends GameActivity {



    boolean isPlayerTurn = true;






    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        opponentThread = new Thread(new singleplayer_game.AI_Thread());
    }


    @Override
    protected void onFirstRun() {}

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
    }


    //Overrides default touch event handling, detects if touch was within bounds of board
    //If so, calculates which square of the board the input was on
    @Override
    public boolean onTouchEvent(MotionEvent event) {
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
    protected void displayMoves(){
        super.displayMoves();
    }


    //Handles input events within the board area of the screen
    protected void inputEvent(int xSquare, int ySquare){
        if (!isPlayerTurn){return;}

        super.inputEvent(xSquare, ySquare);
    }

    @Override
    protected void MakeMove(Move m){
        MakeMove(true, m);
        isWhiteTurn = !isWhiteTurn;
    }

    @Override
    protected void MakeMove(boolean selfOriginating, Move m){
        super.MakeMove(selfOriginating, m);

        if (MoveGenerator.isCheckMated(b, true)) {showEndDialogue(false);}
        if (MoveGenerator.isCheckMated(b, false)) {showEndDialogue(true);}

        isPlayerTurn = !selfOriginating;
    }


    //Responsible for displaying a list of taken pieces by each user's profile
    protected void updateTakenDisplay(){
        super.updateTakenDisplay();
    }


    @SuppressLint("MissingPermission")
    protected void updateInfo(){
        super.updateInfo();

        isPlayerTurn = playingAsWhite;
        Log.i("Updating info", "Status: "+ isPlayerTurn);
    }


    //Displays victory / loss message upon checkmate
    private void showEndDialogue(boolean whiteWon) {
        String msg1 = ((whiteWon) ? "White" : "Black")+" won!";
        String msg2 = (whiteWon==playingAsWhite) ? "Congratulations!" :"Better luck next time!";

        super.showEndDialogue("Game Over", msg1, msg2);
    }


    @Override
    protected void onDestroy() {
        opponentThread.interrupt();
        super.onDestroy();
    }


    private class AI_Thread implements Runnable {
        private final ArtificialOpponent ai;

        public AI_Thread() {ai = new ArtificialOpponent(2);}
        public AI_Thread(int depth) {
            ai = new ArtificialOpponent(depth);
        }

        @Override
        public void run() {
            while (true) {
                if (!isPlayerTurn) {
                    Log.i("AI Opponent", "Searching for move");
                    Move m = ai.search(b.toFEN());
                    if (m==null) {break;}
                    runOnUiThread(() -> MakeMove(false, m));
                    isPlayerTurn = true;
                }
            }
            Log.i("AI Opponent", "Unable to find valid move");
        }
    }

}