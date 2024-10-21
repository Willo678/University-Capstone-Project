package com.example.multidevicechessapp.chessEngine;

public class Point {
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

    public void setType(Type t){
        if (holding==null){holding = new Piece(-1, x, y, t.ordinal());}
        else {holding.type = t;}
    }

    public boolean equals(Point p){
        return (this.x == p.x) && (this.y == p.y);
    }

}
