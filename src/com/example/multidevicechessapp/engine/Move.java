package com.example.multidevicechessapp.engine;

import androidx.annotation.NonNull;

import java.io.Serializable;

public class Move implements Serializable {
    public Point start;
    public Point end;

    public int moveType; //0=normal, 1=passant, 2=castling, 3=Queen_Promotion, 4=Knight_Promotion, 5=Rook_Promotion, 6=Bishop_Promotion

    public Move(Point p1, Point p2){
        start = p1;
        end = p2;
        moveType = 0;
    }

    public Move(Point p1, Point p2, int type){
        start = p1;
        end = p2;
        moveType = type;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Move) {return (this.end.equals(((Move) obj).end));}
        return super.equals(obj);
    }

    @NonNull
    @Override
    public String toString(){
        if (moveType==2) {return "Castling: "+end.toString();}
        return end.toString();
    }

    public String print(){
        return "["+start.toString()+"->"+end.toString()+"]";
    }
}
