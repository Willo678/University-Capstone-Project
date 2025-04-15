package com.multidevicechessapp.game;

import android.util.Log;

import com.multidevicechessapp.engine.ArtificialOpponent;
import com.multidevicechessapp.engine.Move;

/**
 * Singleplayer VS AI mode derived from {@link GameActivity}
 */
public class game_AI extends GameActivity {

    /** Tracks whether it is the AIs turn*/
    protected boolean isAiTurn;

    /**
     * Contains code to be executed on first run
     * <br>
     * Initialises {@link #opponentThread}
     */
    @Override
    protected void onFirstRun() {
        isAiTurn = playingAsWhite!=isWhiteTurn;
        opponentThread = new Thread(new AI_Thread());
        super.onFirstRun();
        logTag = "AI Game";
    }


    /**
     * Returns without processing input if <code>playingAsWhite!=isWhiteTurn</code>
     * <br><br>
     * {@inheritDoc}
     */
    protected void boardInputEvent(int xSquare, int ySquare){
        if (playingAsWhite!=isWhiteTurn){return;}

        super.boardInputEvent(xSquare, ySquare);
    }



    /**
     * Shows an appropriate game end message
     * @param whiteWon Whether White won (true) or Black won (false)
     * @see #showEndDialogue(String, String, String)
     */
    @Override
    protected void showEndDialogue(boolean whiteWon) {
        String msg1 = ((whiteWon) ? "White" : "Black")+" won!";
        String msg2 = (whiteWon==playingAsWhite) ? "Congratulations!" :"Better luck next time!";

        super.showEndDialogue("Game Over", msg1, msg2);
    }

    @Override
    protected void MakeMove(boolean selfOriginating, Move m) {
        super.MakeMove(selfOriginating, m);
        if (selfOriginating) {isAiTurn=true;}
    }


    //Threads


    /**
     * Internal class responsible for handling {@link ArtificialOpponent}
     * <br>
     * Whenever it is the AI's turn, generates and explores a search space for the highest-evaluated {@link Move}, then makes said move
     */
    private class AI_Thread implements Runnable {
        private final ArtificialOpponent ai;

        /** Default constructor, initialises {@link ArtificialOpponent} with search depth of 2*/
        public AI_Thread() {ai = new ArtificialOpponent(2);}
        /** Alternate constructor, initialises {@link ArtificialOpponent} with provided search depth*/
        public AI_Thread(int depth) {
            ai = new ArtificialOpponent(depth);
        }

        @Override
        public void run() {
            Log.i("AI Opponent", "Thread started");
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    if (isAiTurn) {
                        Log.i("AI Opponent", "Searching for move");
                        Move m = ai.search(internalBoard.toFEN());
                        if (m == null) {
                            break;
                        }
                        if (!Thread.currentThread().isInterrupted()) {
                            runOnUiThread(() -> MakeMove(false, m));
                        }
                        isAiTurn = false;
                    }
                }
            } catch (NullPointerException e) {
                Log.i("AI Opponent", "Error - Unable to find valid move");
            }
        }
    }

}