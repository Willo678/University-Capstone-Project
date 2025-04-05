package com.example.multidevicechessapp.engine;

import androidx.annotation.NonNull;

import java.io.Serializable;

/**
 * A class representing a move within chess
 * <br>
 * Stores information corresponding to start and end coordinates, and type of move
 * @see Board
 * @see MoveGenerator
 */
public class Move implements Serializable {
    /**
     * Start {@link Point} of the move
     */
    public Point start;
    /**
     * End {@link Point} of the move
     */
    public Point end;

    /**
     * Values correspond to moves of type:
     *  0 = normal, 1 = passant, 2 = castling,
     *  3-6 = Promotion (Queen, Knight, Rook, Bishop respectively)
     */
    public int moveType;

    /**
     * Constructs a new {@link Move} object of normal move type
     * @param p1 Start {@link Point}
     * @param p2 End {@link Point}
     */
    public Move(Point p1, Point p2){
        start = p1;
        end = p2;
        moveType = 0;
    }

    /**
     * Constructs a new {@link Move} object of provided move type
     * @param p1 Start {@link Point}
     * @param p2 End {@link Point}
     * @param type Move type, e.g. normal, passant, etc.
     * @see #moveType
     */
    public Move(Point p1, Point p2, int type){
        start = p1;
        end = p2;
        moveType = type;
    }

    /**
     * Overridden equals method, returns True if {@link #end} is the same
     */
    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Move) {return (this.end.equals(((Move) obj).end));}
        return super.equals(obj);
    }

    @NonNull
    @Override
    public String toString(){
        if (moveType==2) {return "Castling: "+end.toString();}
        if (moveType>=3 && moveType<=6) {return "Promoting: "+end.toString();}
        return end.toString();
    }

    /**
     * Used for printing both start and end move
     * @return String containing representation of both start and end move
     */
    public String print(){
        return "["+start.toString()+"->"+end.toString()+"]";
    }
}
