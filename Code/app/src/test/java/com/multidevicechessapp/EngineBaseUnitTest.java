package com.multidevicechessapp;

import org.junit.Test;

import static org.junit.Assert.*;

import com.multidevicechessapp.engine.ChessType;
import com.multidevicechessapp.engine.Move;
import com.multidevicechessapp.engine.Piece;
import com.multidevicechessapp.engine.Point;

/**
 * Unit tests focusing on {@link Piece}, {@link Point}, and {@link Move} classes, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class EngineBaseUnitTest {

    /**
     * Tests {@link Piece} class
     */
    @Test
    public void pieceTest() {
        Piece wPawn = new Piece(0, 1, 1, ChessType.PAWN);
        Piece bKing = new Piece(17, 5, 1, ChessType.KING);

        //isWhite method
        assertTrue(wPawn.isWhite());
        assertFalse(bKing.isWhite());

        //Equals method
        assertEquals(new Piece(0, 1, 1, ChessType.PAWN), wPawn);
        assertNotEquals(bKing, wPawn);

        //toString method
        assertEquals("WPAWN", wPawn.toString());
        assertEquals("BKING", bKing.toString());

        //Copy constructor
        assertEquals(wPawn, new Piece(wPawn));
    }


    /**
     * Tests {@link Point} class
     */
    @Test
    public void pointTest() {
        Piece wPiece = new Piece(0, 1, 1, ChessType.PAWN);
        Piece bPiece = new Piece(17, 5, 1, ChessType.KING);


        //Testing constructors
        Point empty = new Point(0, 0);
        Point replace = new Point(4, 4);
        replace.holding = new Piece(2, 4, 4, ChessType.KNIGHT);
        Point passant = new Point(3, 3);
        passant.setType(ChessType.PASSANT);
        Point wPoint = new Point(1, 1, wPiece);
        Point bPoint = new Point(3, 7, bPiece);


        //Testing 'canMoveTo' methods
        assertTrue(empty.canMoveTo(true));
        assertTrue(empty.canMoveTo(false));
        assertFalse(replace.canMoveTo(true));
        assertTrue(replace.canMoveTo(false));
        assertTrue(passant.canMoveTo(true));
        assertTrue(passant.canMoveTo(false));
        assertFalse(wPoint.canMoveTo(true));
        assertTrue(wPoint.canMoveTo(false));
        assertTrue(bPoint.canMoveTo(true));
        assertFalse(bPoint.canMoveTo(false));


        //Testing 'canTake' methods
        assertFalse(empty.canTake(true));
        assertFalse(empty.canTake(false));
        assertFalse(replace.canTake(true));
        assertTrue(replace.canTake(false));
        assertFalse(passant.canTake(true));
        assertTrue(passant.canTake(false));
        assertFalse(wPoint.canTake(true));
        assertTrue(wPoint.canTake(false));
        assertTrue(bPoint.canTake(true));
        assertFalse(bPoint.canTake(false));


        //Testing 'blocking' methods
        assertFalse(empty.blocking());
        assertTrue(replace.blocking());
        assertFalse(passant.blocking());
        assertTrue(wPoint.blocking());
        assertTrue(bPoint.blocking());


        //Testing 'holding' methods
        assertFalse(empty.holding(ChessType.PAWN));
        assertFalse(replace.holding(ChessType.PAWN));
        assertTrue(replace.holding(ChessType.KNIGHT));
        assertTrue(replace.holding(ChessType.KNIGHT, false));
        assertFalse(replace.holding(ChessType.KNIGHT, true));


        //Test Clone method
        assertEquals(wPoint, new Point(wPoint));
    }


    /**
     * Tests {@link Move} class
     */
    @Test
    public void moveTest() {
        Point p1 = new Point(0, 0);
        Point p2 = new Point(7, 7);
        Point p3 = new Point(3, 3);

        Move m1 = new Move(p1, p2);
        Move m2 = new Move(p2, p3);
        Move m3 = new Move(p1, p3, 2);
        Move m4 = new Move(p1, p3, 4);


        //Test Equals method
        assertNotEquals(m1, m2);
        assertEquals(m2, m3);
        assertEquals(m3, m4);


        //Test toString method
        assertEquals("{8,8}", m1.toString());
        assertEquals("Castling: {4,4}", m3.toString());
        assertEquals("Promoting: {4,4}", m4.toString());

        //Test 'print' method
        assertEquals("[{1,1}->{8,8}]", m1.print());
        assertEquals("[{1,1}->{4,4}]", m3.print());
    }


}