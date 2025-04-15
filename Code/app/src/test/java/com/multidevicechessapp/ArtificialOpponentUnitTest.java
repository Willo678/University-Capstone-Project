package com.multidevicechessapp;

import com.multidevicechessapp.engine.ArtificialOpponent;
import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.engine.Move;

import org.junit.Test;
import static org.junit.Assert.*;


/**
 * Unit tests focusing on {@link ArtificialOpponent} class which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ArtificialOpponentUnitTest {


    /**
     * Tests {@link ArtificialOpponent} to ensure generated move is not null
     */
    @Test
    public void startBoardStateTest() {
        Board b = new Board();
        b.init_Board();
        String startFEN = b.toFEN();

        ArtificialOpponent lowAI = new ArtificialOpponent(1);
        Move m1 = lowAI.search(startFEN);

        ArtificialOpponent highAI = new ArtificialOpponent(4);
        Move m2 = highAI.search(startFEN);

        assertNotNull(m1);
        assertNotNull(m2);
    }


    /**
     * Tests {@link ArtificialOpponent} to ensure it can play for either colour
     */
    @Test
    public void playWhiteAndBlackTest() {
        Board b = new Board();
        b.init_Board();

        ArtificialOpponent AI = new ArtificialOpponent(2);

        //Makes White move
        Move m1 = AI.search(b.toFEN());
        b.makeMove(m1);

        //Makes Black move
        Move m2 = AI.search(b.toFEN());
        b.makeMove(m2);


        assertNotNull(b);
        assertNotNull(m1);
        assertNotNull(m2);
    }

}