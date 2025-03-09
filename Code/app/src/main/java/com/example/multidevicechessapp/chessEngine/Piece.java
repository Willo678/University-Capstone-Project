package com.example.multidevicechessapp.chessEngine;


import androidx.annotation.NonNull;

import java.util.Objects;

public class Piece {

    int ID = -1; //White = 0-15, black 16-31

    ChessType type;

    protected int x;
    protected int y;

    public Piece(int ID, int x, int y, ChessType type) {
        this.ID = ID;

        this.x = x;
        this.y = y;

        this.type = type;
    }

    public Piece(int ID, int x, int y, int type){
        this.ID = ID;

        this.x = x; this.y = y;

        switch (type){
            case 0: this.type = ChessType.PAWN; break;
            case 1: this.type = ChessType.ROOK; break;
            case 2: this.type = ChessType.KNIGHT; break;
            case 3: this.type = ChessType.BISHOP; break;
            case 4: this.type = ChessType.QUEEN; break;
            case 5: this.type = ChessType.KING; break;
            default:
                break;
        }
    }

    public Piece(Piece p) { //Copy constructor
        this.ID = p.ID;

        this.x = p.x;
        this.y = p.y;

        this.type = p.type;
    }

    public Piece(int x, int y, ChessType type) {
        this.x = x; this.y = y;

        this.type = type;
    }


    public boolean isWhite(){
        return (ID<16);
    }


    public String print(){
        return type.name() + " {"+(x+1)+","+(y+1)+"}";
    }


    @NonNull
    @Override
    public String toString() {
        String team = (isWhite()) ? "W" : "B";
        return team + type.name();
    }


    public void setXY(int x, int y){this.x=x; this.y=y;}

    public int getX(){return x;}
    public int getY(){return y;}
    public ChessType getType(){return type;}

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piece)) return false;
        Piece piece = (Piece) o;
        return ID == piece.ID && x == piece.x && y == piece.y && type == piece.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ID, type, x, y);
    }
}
