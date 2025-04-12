package com.multidevicechessapp;


import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.engine.Evaluator;
import com.multidevicechessapp.engine.Move;

import org.junit.Test;
import static org.junit.Assert.*;


/**
 * Unit tests focusing on {@link Evaluator} class, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class EngineEvaluatorUnitTest {

    /**
     * Tests {@link Evaluator} on a new, balanced board
     */
    @Test
    public void balancedTest() {
        Board b = new Board();
        b.init_Board();

        float score = Evaluator.EvaluateBoard(b);
        assertEquals(0.0, score, Double.MIN_VALUE);
    }


    /**
     * Tests {@link Evaluator} on a unbalanced boards
     */
    @Test
    public void unbalancedTest() {
        Board whiteAdvantage = new Board("rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1");
        Board blackAdvantage = new Board("rnb1kbnr/pppp1ppp/4p3/8/6Pq/5P2/PPPPP2P/RNBQKBNR w kqKQ - 2 1");

        float wScore = Evaluator.EvaluateBoard(whiteAdvantage);
        float bScore = Evaluator.EvaluateBoard(blackAdvantage);

        assertTrue(wScore>0);
        assertTrue(bScore<0);
    }


    /**
     * Tests {@link Evaluator#EvaluateBoard} method
     */
    @Test
    public void EvaluateFENTest() {
        String even = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR b kqKQ - 2 1";
        String whiteAdvantage = "rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1";
        String blackAdvantage = "rnb1kbnr/pppp1ppp/4p3/8/6Pq/5P2/PPPPP2P/RNBQKBNR w kqKQ - 2 1";

        float score = Evaluator.EvaluateBoard(even);
        float wScore = Evaluator.EvaluateBoard(whiteAdvantage);
        float bScore = Evaluator.EvaluateBoard(blackAdvantage);


        assertEquals(0, score, Double.MIN_VALUE);
        assertTrue(wScore>0);
        assertTrue(bScore<0);
    }


    /**
     * Tests {@link Evaluator#EvaluateMove} method
     */
    @Test
    public void EvaluateMoveTest() {
        Board b = new Board("rnbqkbnr/pp3pp1/8/7p/2ppp3/1P6/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");

        //White Moves
        float goodWhiteMove = Evaluator.EvaluateMove(b, new Move(b.mailbox_Get(1, 2), b.mailbox_Get(2, 3)));
        float poorWhiteMove = Evaluator.EvaluateMove(b, new Move(b.mailbox_Get(0, 0), b.mailbox_Get(0, 5)));
        //Black Moves
        float goodBlackMove = Evaluator.EvaluateMove(b, new Move(b.mailbox_Get(3, 7), b.mailbox_Get(5, 5)));
        float poorBlackMove = Evaluator.EvaluateMove(b, new Move(b.mailbox_Get(2, 7), b.mailbox_Get(7, 2)));


        //White Moves
        assertTrue(goodWhiteMove>0);
        assertTrue(poorWhiteMove<0);
        //Black Moves
        assertTrue(goodBlackMove>0);
        assertTrue(poorBlackMove<0);
    }


}
