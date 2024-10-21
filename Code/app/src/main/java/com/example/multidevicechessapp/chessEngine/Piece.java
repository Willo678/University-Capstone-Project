package com.example.multidevicechessapp.chessEngine;

public class Piece {

    int ID;

    Type type;

    int x;
    int y;

    public Piece(int ID, int x, int y, Type type) {
        this.ID = ID;

        this.x = x;
        this.y = y;

        this.type = type;
    }

    public Piece(int ID, int x, int y, int type){
        this.ID = ID;

        this.x = x; this.y = y;

        switch (type){
            default:
            case 0: this.type = Type.PAWN; break;
            case 1: this.type = Type.ROOK; break;
            case 2: this.type = Type.KNIGHT; break;
            case 3: this.type = Type.BISHOP; break;
            case 4: this.type = Type.QUEEN; break;
            case 5: this.type = Type.KING; break;
        }
    }

    @Override
    public String toString() {
        return type.name();
    }

    public int getY() {return y;}

    public void setY(int y) {this.y = y;}

    public int getX() {return x;}

    public void setX(int x) {this.x = x;}

    public void setXY(int x, int y){setX(x); setY(y);}
}
