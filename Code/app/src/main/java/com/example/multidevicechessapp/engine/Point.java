package com.example.multidevicechessapp.engine;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Objects;

public class Point implements Serializable {
    public int x;
    public int y;

    public Piece holding = null;



    public Point(int x, int y){
        this.x = x; this.y = y;
    }

    public Point(int x, int y, Piece holding){
        this.holding = holding;
        this.x = x; this.y = y;
    }

    public Point(Point p){ //Copy constructor
        this.x = p.x; this.y = p.y;
        if (p.holding!=null) {
            this.holding = new Piece(p.holding);
        }
    }

    public void setType(ChessType t){
        if (holding==null){holding = new Piece(-1, x, y, t.ordinal());}
        else {holding.type = t;}
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Point) {return (this.x == ((Point) obj).x) && (this.y == ((Point) obj).y);}
        return super.equals(obj);
    }


    public boolean canMoveTo(boolean onWhiteTeam){
        if (holding == null || holding.type==ChessType.PASSANT){
            return true;
        } else {
            return (onWhiteTeam ^ holding.isWhite());
        }
    }

    public boolean canTake(boolean onWhiteTeam){
        if (holding == null){
            return false;
        } else {
            return (onWhiteTeam ^ holding.isWhite());
        }

    }

    public boolean blocking() {
        return holding != null && holding.type != ChessType.PASSANT;
    }


    public boolean holding(ChessType type) {
        return holding!=null && holding.type==type;
    }
    public boolean holding(ChessType type, boolean isWhite) {
        return holding!=null && holding.type==type && holding.isWhite()==isWhite;
    }



    @NonNull
    @Override
    public String toString(){
        return "{"+(x+1)+","+(y+1)+"}";
    }

    public String print(){
        String h = (holding==null) ? "Empty" : holding.toString();
        return h + " at: " + "{"+(x+1)+","+(y+1)+"}";
    }

    public String printPiece(){
        String h = (holding==null) ? "Empty" : holding.toString();
        return String.format("%6s", h);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y, holding);
    }
}
