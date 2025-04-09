package com.multidevicechessapp;

import static org.junit.Assert.*;
import org.junit.Test;

import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.engine.Move;
import com.multidevicechessapp.engine.MoveGenerator;

import java.util.ArrayList;


/**
 * Unit tests focusing on {@link MoveGenerator} class, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class EngineMoveGeneratorUnitTest {

    /**
     * Tests {@link MoveGenerator#getAllPossibleLegalMoves}
     */
    @Test
    public void getAllLegalMovesTest() {
        Board b;
        ArrayList<Move> moves;

        //Fresh Board
        b = new Board();
        b.init_Board();
        moves = MoveGenerator.getAllPossibleLegalMoves(b, true);
        assertEquals(20, moves.size());

        //Mid game Board
        b = new Board("rnbqkbnr/pp3pp1/8/7p/2ppp3/P7/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");
        moves = MoveGenerator.getAllPossibleLegalMoves(b, false);
        assertEquals(42, moves.size());

        //Checkmate Board
        b = new Board("rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1");
        moves = MoveGenerator.getAllPossibleLegalMoves(b, false);
        assertEquals(0, moves.size());
    }

    /**
     * Tests {@link MoveGenerator#getPossibleLegalMoves(Board, int, int)}
     */
    @Test
    public void getPossibleLegalMovesTest() {
        Board b;
        ArrayList<Move> moves;

        //Fresh Board (Pawn)
        b = new Board();
        b.init_Board();
        moves = MoveGenerator.getPossibleLegalMoves(b, 1, 0);
        assertEquals(2, moves.size());

        //Mid game Board (Queen)
        b = new Board("rnbqkbnr/pp3pp1/8/7p/2ppp3/P7/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");
        moves = MoveGenerator.getPossibleLegalMoves(b, 3, 7);
        System.out.println(moves.size());
        assertEquals(10, moves.size());

        //Checkmate Board (King)
        b = new Board("rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1");
        moves = MoveGenerator.getPossibleLegalMoves(b, 4, 7);
        assertEquals(0, moves.size());
    }


    /**
     * Tests {@link MoveGenerator#getPossibleMoves(Board, int, int, boolean)}
     */
    @Test
    public void getPossibleMovesTest() {
        Board b;
        ArrayList<Move> moves;

        //Fresh Board (Pawn)
        b = new Board();
        b.init_Board();
        moves = MoveGenerator.getPossibleMoves(b, 1, 0, true);
        assertEquals(3, moves.size());

        //Mid game Board (Queen)
        b = new Board("rnbqkbnr/pp3pp1/8/7p/2ppp3/P7/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");
        moves = MoveGenerator.getPossibleMoves(b, 3, 7, false);
        System.out.println(moves.size());
        assertEquals(13, moves.size());

        //Checkmate Board (King)
        b = new Board("rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1");
        moves = MoveGenerator.getPossibleMoves(b, 4, 7, false);
        assertEquals(5, moves.size());
    }


    /**
     * Tests {@link MoveGenerator#getAllLegalDefendingMoves(Board, boolean)}
     */
    @Test
    public void getAllLegalDefendingMovesTest() {
        Board b;
        ArrayList<Move> moves;

        //Fresh Board
        b = new Board();
        b.init_Board();
        moves = MoveGenerator.getAllLegalDefendingMoves(b, true);
        assertEquals(37, moves.size());

        //Mid game Board
        b = new Board("rnbqkbnr/pp3pp1/8/7p/2ppp3/P7/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");
        moves = MoveGenerator.getAllLegalDefendingMoves(b, false);
        assertEquals(55, moves.size());

        //Checkmate Board
        b = new Board("rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1");
        moves = MoveGenerator.getAllLegalDefendingMoves(b, false);
        assertEquals(5, moves.size());
    }
}
