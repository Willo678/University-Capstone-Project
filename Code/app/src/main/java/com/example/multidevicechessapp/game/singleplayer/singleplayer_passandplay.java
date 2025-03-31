package com.example.multidevicechessapp.game.singleplayer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;

import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.MoveGenerator;
import com.example.multidevicechessapp.game.GameActivity;

public class singleplayer_passandplay extends GameActivity {


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        playingAsWhite = true;
    }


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
        super.inputEvent(xSquare, ySquare);
    }

    @Override
    protected void MakeMove(Move m){
        MakeMove(true, m);
    }

    @Override
    protected void MakeMove(boolean selfOriginating, Move m){

        int x1 = m.start.x; int y1 = m.start.y;
        int x2 = m.end.x; int y2 = m.end.y;
        String taken = b.makeMove(x1, y1, x2, y2, m.moveType);
        if (!taken.isEmpty()){takenPieces.merge(taken, 1, Integer::sum); updateTakenDisplay();}


        //Highlights start position
        pastMoveHighlights[0].setX(boardXY[0] + (squareSize * (x1)));
        pastMoveHighlights[0].setY(boardXY[1] + (squareSize * (7-y1)));
        pastMoveHighlights[0].setVisibility(View.VISIBLE);

        //Highlights end position
        pastMoveHighlights[1].setX(boardXY[0] + (squareSize * (x2)));
        pastMoveHighlights[1].setY(boardXY[1] + (squareSize * (7-y2)));
        pastMoveHighlights[1].setVisibility(View.VISIBLE);


        if (MoveGenerator.isCheckMated(b, true)) {showEndDialogue(false);}
        if (MoveGenerator.isCheckMated(b, false)) {showEndDialogue(true);}


        displayBoard();
        updateTakenDisplay();
        updateTurnDisplay();

        sfx_move.start();
        isWhiteTurn = !isWhiteTurn;
    }


    //Responsible for displaying a list of taken pieces by each user's profile
    protected void updateTakenDisplay(){
        super.updateTakenDisplay();
    }


    @SuppressLint("MissingPermission")
    public void updateInfo(){
        super.updateInfo();
    }


    //Handles promotion of pieces
    protected void showPromotionDialogue(Move m) {
        super.showPromotionDialogue(m);
    }


    //Displays victory / loss message upon checkmate
    private void showEndDialogue(boolean whiteWon) {
        String msg1 = ((whiteWon) ? "White" : "Black")+" won!";
        String msg2 = "Well Played!";

        super.showEndDialogue("Game Over", msg1, msg2);
    }


}