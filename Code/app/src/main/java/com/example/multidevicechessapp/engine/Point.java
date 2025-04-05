package com.example.multidevicechessapp.engine;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a point within a chess board
 * Contains fields such as '{@link #x}', '{@link #y}', and '{@link #holding}' along with corresponding helper methods
 * @see Board
 * @see Move
 * @see Piece
 */
public class Point implements Serializable {
    /**
     * X-coordinate of current Point
     */
    public int x;
    /**
     * Y-coordinate of current point
     */
    public int y;

    /**
     * The {@link Piece} held at this point (may be null)
     */
    public Piece holding = null;


    /**
     * Constructor for an empty point
     * @param x {@link #x X-coordinate}
     * @param y {@link #y Y-coordinate}
     */
    public Point(int x, int y){
        this.x = x; this.y = y;
    }

    /**
     * Constructor for a point containing a {@link Piece}
     * @param x {@link #x X-coordinate}
     * @param y {@link #y Y-coordinate}
     * @param holding Held {@link Piece}
     */
    public Point(int x, int y, Piece holding){
        this.holding = holding;
        this.holding.x = x; this.holding.y = y;
        this.x = x; this.y = y;
    }

    /**
     * Copy constructor
     * <br>
     * Performs a deep copy of the provided Point instance
     * @param p {@link Point} to be copied
     */
    public Point(Point p){ //Copy constructor
        this.x = p.x; this.y = p.y;
        if (p.holding!=null) {
            this.holding = new Piece(p.holding);
        }
    }

    /**
     * Sets the type of the {@link Piece} currently {@link #holding held} at this point
     * <br>
     * If not currently holding a piece, creates a new piece with ID -1 of the target type
     * @param t Target {@link ChessType type}
     */
    public void setType(ChessType t){
        if (holding==null){holding = new Piece(-1, x, y, t);}
        else {holding.type = t;}
    }

    /**
     * Equals method, ignores currently holding and only compares coordinates
     * @param obj Object, expected {@link Point}, to be compared
     * @return Boolean
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Point) {return (this.x == ((Point) obj).x) && (this.y == ((Point) obj).y);}
        return super.equals(obj);
    }


    /**
     * Helper method, indicates whether a White or Black piece could move to this point
     * @param onWhiteTeam Whether the aforementioned piece is White
     * @return Boolean
     */
    public boolean canMoveTo(boolean onWhiteTeam){
        if (holding == null || holding.type==ChessType.PASSANT){
            return true;
        } else {
            return (onWhiteTeam ^ holding.isWhite());
        }
    }

    /**
     * Helper method, indicates whether a White or Black piece could take a piece at this point
     * <br>
     * Returns false if {@link #holding} is empty
     * @param onWhiteTeam Whether the aforementioned piece is White
     * @return Boolean
     */
    public boolean canTake(boolean onWhiteTeam){
        if (holding == null){
            return false;
        } else {
            return (onWhiteTeam ^ holding.isWhite());
        }

    }

    /**
     * Helper method, indicates whether this point would block a piece from travelling past
     * @return Boolean
     */
    public boolean blocking() {
        return holding != null && holding.type != ChessType.PASSANT;
    }

    /**
     * Helper method, indicates whether this point is holding a piece of specified type
     * @param type Target {@link ChessType type}
     * @return Boolean
     */
    public boolean holding(ChessType type) {
        return holding!=null && holding.type==type;
    }
    /**
     * Helper method, indicates whether this point is holding a piece of specified type and colour
     * @param type Target {@link ChessType type}
     * @param isWhite Whether the currently held piece is White
     * @return Boolean
     */
    public boolean holding(ChessType type, boolean isWhite) {
        return holding!=null && holding.type==type && holding.isWhite()==isWhite;
    }



    @NonNull
    @Override
    public String toString(){
        return "{"+(x+1)+","+(y+1)+"}";
    }

    /**
     * Prints a representation of this {@link Point} for text-based displays
     * @return String
     */
    public String print(){
        String h = (holding==null) ? "Empty" : holding.toString();
        return h + " at: " + "{"+(x+1)+","+(y+1)+"}";
    }

    /**
     * Prints a representation of the held {@link Piece} at this {@link Point} for text-based displays
     * @return String
     */
    public String printPiece(){
        String h = (holding==null) ? "Empty" : holding.toString();
        return String.format("%6s", h);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, holding);
    }
}
