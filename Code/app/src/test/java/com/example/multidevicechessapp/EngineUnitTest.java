package com.example.multidevicechessapp;

import org.junit.Test;

import static org.junit.Assert.*;

import com.example.multidevicechessapp.engine.*;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class EngineUnitTest {

    @Test
    public void boardInitialisationTest() {
        Board b = new Board();
        b.init_Board();

        ChessType[] rear = new ChessType[] {ChessType.ROOK, ChessType.KNIGHT, ChessType.BISHOP, ChessType.KING, ChessType.QUEEN, ChessType.BISHOP, ChessType.KNIGHT, ChessType.ROOK};

        for (int x=0; x<8; x++) {
            //White
            assertTrue(b.mailbox_Get(x, 0).holding(rear[x]));
            assertTrue(b.mailbox_Get(x, 1).holding(ChessType.PAWN));

            //Black
            assertTrue(b.mailbox_Get(x, 6).holding(rear[x]));
            assertTrue(b.mailbox_Get(x, 7).holding(ChessType.PAWN));
        }
    }


    @Test
    public void addition_isCorrect() {
        assertEquals(4, 2 + 2);
    }
}