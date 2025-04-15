package com.multidevicechessapp.engine;


import java.io.Serializable;
import java.util.Objects;

/**
 * Represents a piece within a chessboard
 * <br>
 * Contains fields such as '{@link #ID}', '{@link #x}', '{@link #y}', and '{@link #type}' along with corresponding helper methods
 * @see Board
 * @see Point
 */
public class Piece implements Serializable {

    /**
     * ID of piece: the range 0-15 correspond to white pieces; 16-31 correspond to black pieces
     * <br>
     * -1 and 32 correspond to passant
     */
    protected int ID = -1;

    /** {@link ChessType Type} of piece*/
    protected ChessType type;

    /**
     * X-coordinate of piece
     * <br>
     * Must be within range 0-7
     */
    protected int x;
    /**
     * Y-coordinate of piece
     * <br>
     * Must be within range 0-7
     */
    protected int y;

    /**
     * Constructs a new {@link Piece} object according to provided parameters
     * @param ID Integer corresponding to {@link #ID} of Piece
     * @param x Integer corresponding to {@link #x X-coordinate} of Piece
     * @param y Integer corresponding to {@link #y Y-coordinate} of Piece
     * @param type {@link ChessType Type} of piece
     */
    public Piece(int ID, int x, int y, ChessType type) {
        this.ID = ID;

        this.x = x;
        this.y = y;

        this.type = type;
    }


    /**
     * Copy constructor
     * <br>
     * Performs a deep copy of the provided Piece instance
     * @param p {@link Piece} to be copied
     */
    public Piece(Piece p) {
        this.ID = p.ID;

        this.x = p.x;
        this.y = p.y;

        this.type = p.type;
    }


    /**
     * Helper method for determining whether current piece is White
     * <br>
     * Checks to see if {@link #ID} less than 16
     * @return Boolean
     */
    public boolean isWhite(){
        return (ID<16);
    }


    /**
     * Helper method for displaying pieces when using text-based display
     * @return String containing name and coordinates
     */
    public String print(){
        return type.name() + " {"+(x+1)+","+(y+1)+"}";
    }


    @Override
    public String toString() {
        String team = (isWhite()) ? "W" : "B";
        return team + type.name();
    }


    /**
     * Sets the X&Y coordinates of the {@link Piece}
     * @param x X-coordinate
     * @param y Y-coordinate
     */
    public void setXY(int x, int y){this.x=x; this.y=y;}

    public int getX(){return x;}
    public int getY(){return y;}
    public ChessType getType(){return type;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece)) return false;
        Piece piece = (Piece) o;
        return isWhite() == piece.isWhite() && x == piece.x && y == piece.y && type == piece.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ID, type, x, y);
    }
}
