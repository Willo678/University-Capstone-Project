package com.multidevicechessapp;

import org.junit.Test;

import static org.junit.Assert.*;

import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.engine.ChessType;

/**
 * Unit tests focusing on {@link Board} class, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class EngineBoardUnitTest {

    /**
     * Tests {@link Board} initialisation
     */
    @Test
    public void boardInitialisationTest() {
        Board b = new Board();
        b.init_Board();

        ChessType[] rear = new ChessType[] {ChessType.ROOK, ChessType.KNIGHT, ChessType.BISHOP, ChessType.QUEEN, ChessType.KING, ChessType.BISHOP, ChessType.KNIGHT, ChessType.ROOK};

        for (int x=0; x<8; x++) {
            //White
            assertTrue(b.mailbox_Get(x, 0).holding(rear[x]));
            assertTrue(b.mailbox_Get(x, 1).holding(ChessType.PAWN));

            //Black
            assertTrue(b.mailbox_Get(x, 7).holding(rear[x]));
            assertTrue(b.mailbox_Get(x, 6).holding(ChessType.PAWN));
        }
    }

    /**
     * Tests {@link Board} FEN conversion
     */
    @Test
    public void FENConversionTest() {
        Board first = new Board();
        first.init_Board();

        String fen = first.toFEN();
        Board second = new Board(fen);

        assertEquals(fen, second.toFEN());
        assertEquals(first, second);
    }

    /**
     * Tests {@link Board} move making and FEN loading capabilities
     */
    @Test
    public void loadFEN_makeMove_Test() {
        Board b = new Board();
        b.init_Board();

        b.makeMove(0, 1, 0, 2, 0);
        b.makeMove(7, 6, 7, 4, 1);

        Board target = new Board("rnbqkbnr/ppppppp1/8/7p/8/P7/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");
        assertEquals(target, b);
    }

    /**
     * Tests {@link Board} check detection
     */
    @Test
    public void isCheckedTest() {
        Board neitherChecked = new Board("rnbqkbnr/ppppppp1/8/7p/8/P7/1PPPPPPP/RNBQKBNR w kqKQ 7:5 0 1");
        Board bChecked = new Board("rnbqkbnr/ppppp2p/5p2/6pQ/8/4P3/PPPP1PPP/RNB1KBNR b kqKQ - 2 1");
        Board wChecked = new Board("rnb1kbnr/pppp1ppp/4p3/8/6Pq/5P2/PPPPP2P/RNBQKBNR w kqKQ - 2 1");

        assertFalse(neitherChecked.isChecked(true));
        assertFalse(neitherChecked.isChecked(false));

        assertFalse(bChecked.isChecked(true));
        assertTrue(bChecked.isChecked(false));

        assertTrue(wChecked.isChecked(true));
        assertFalse(wChecked.isChecked(false));
    }
}