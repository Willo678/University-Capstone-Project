package com.example.multidevicechessapp.game;

/**
 * Pass and Play mode derived from {@link GameActivity}
 */
public class game_passandplay extends GameActivity {


    /**
     * Contains code to be executed on first run
     * <br>
     * Unlike super method, ensures that {@link #playingAsWhite} is set to true
     */
    @Override
    protected void onFirstRun() {
        playingAsWhite = true;
        logTag = "Pass and Play Game";
    }


    /**
     * Shows an appropriate game end message
     * @param whiteWon Whether White won (true) or Black won (false)
     * @see #showEndDialogue(String, String, String)
     */
    @Override
    protected void showEndDialogue(boolean whiteWon) {
        String msg1 = ((whiteWon) ? "White" : "Black")+" won!";
        String msg2 = "Well Played!";

        super.showEndDialogue("Game Over", msg1, msg2);
    }


}