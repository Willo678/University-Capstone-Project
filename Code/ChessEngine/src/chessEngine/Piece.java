package chessEngine;

public class Piece {

    int ID = -1; //White = 0-15, black 16-31

    Type type;

    boolean moved = false;
    protected int x;
    protected int y;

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

    public Piece(Piece p) { //Copy constructor
        this.ID = p.ID;

        this.x = p.x;
        this.y = p.y;

        this.type = p.type;
        this.moved = p.moved;
    }


    public boolean isWhite(){
        return (ID<16);
    }


    public String print(){
        return type.name() + " {"+(x+1)+","+(y+1)+"}";
    }

    public String toString() {
        String team = (isWhite()) ? "W" : "B";
        return team + type.name();
    }


    public void setXY(int x, int y){this.x=x; this.y=y;}


}
