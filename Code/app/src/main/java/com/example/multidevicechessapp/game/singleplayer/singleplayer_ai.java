package com.example.multidevicechessapp.game.singleplayer;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.engine.ArtificialOpponent;
import com.example.multidevicechessapp.engine.ChessType;
import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.MoveGenerator;
import com.example.multidevicechessapp.engine.Point;
import com.example.multidevicechessapp.game.GameActivity;
import com.example.multidevicechessapp.util.ResourceHandler;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

public class singleplayer_ai extends GameActivity {



    boolean isPlayerTurn = true;






    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        opponentThread = new Thread(new singleplayer_ai.AI_Thread());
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

        Log.i("inputEvent", "IsPlayerTurn: "+ isPlayerTurn);

        int x = xSquare;
        int y = (playingAsWhite) ? 7-ySquare : ySquare;

        Point p = b.mailbox_Get(x, y);
        boolean isSelfSelection = true;

        updateTurnDisplay();

        if (!isPlayerTurn){return;}

        if (p==null || p.holding == null || p.holding.isWhite()!= playingAsWhite){isSelfSelection=false;}


        if (isSelfSelection == selectingSelf || (start.holding!=null && p.holding!=null && start.holding.getType()== ChessType.KING && p.holding.getType()==ChessType.ROOK)) {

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
        isPlayerTurn = !selfOriginating;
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

        isPlayerTurn = playingAsWhite;
        Log.i("Updating info", "Status: "+ isPlayerTurn);
    }





    //Displays victory / loss message upon checkmate
    private void showEndDialogue(boolean whiteWon) {
        String msg1 = ((whiteWon) ? "White" : "Black")+" won!";
        String msg2 = (whiteWon==playingAsWhite) ? "Congratulations!" :"Better luck next time!";

        super.showEndDialogue("Game Over", msg1, msg2);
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
                    Move m = ai.search(b.toFEN());
                    if (m==null) {break;}
                    runOnUiThread(() -> MakeMove(false, m));
                    isPlayerTurn = true;
                }
            }
        }
    }

}