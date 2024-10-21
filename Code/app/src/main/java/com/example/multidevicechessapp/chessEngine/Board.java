package com.example.multidevicechessapp.chessEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Formatter;
import java.util.List;


public class Board {

    /*
    white index: 0-15, black index: 16-31

        King:   0     / 16
        Queen:  1     / 17
        Bishop: 2, 3  / 18, 19
        Knight: 4, 5  / 20, 21
        Rook:   6, 7  / 22, 23
        Pawns:  8-15  / 24-31

    */
    List<Piece> pieceList = new ArrayList<>(32); //List of each piece, with location and other info

    //0-7 first row, 8-15 second row, etc.
    List<Point> mailbox = new ArrayList<>(Collections.nCopies(64, null)); //Array of board

    public Board(){
        for (int y=0; y<8; y++){
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                mailbox.set(index, new Point(x, y));
            }
        }
        for (int i=0; i<32; i++){
            pieceList.add(null);
        }
    }

    //Getters and setters for mailbox
    public Point mailbox_Get(int x, int y){return mailbox.get(x + (8*y));}
    public void mailbox_Set(int x, int y, Point p){mailbox.set((x+(8*y)), p);}
    public void mailbox_SetPiece(int x, int y, Piece p){mailbox_Get(x, y).holding = p;}
    public void mailbox_SetPiece(Piece p){mailbox_Get(p.x, p.y).holding = p;}
    public void mailbox_SetType(int x, int y, Type t){mailbox_Get(x,y).setType(t);}

    //Getters and setters for piece list
    public Piece pieceList_Get(int index){return pieceList.get(index);}
    public void pieceList_Set(int index, Piece p){pieceList.set(index, p);}
    public void pieceList_SetType(int index, Type t){pieceList_Get(index).type = t;}



    public void init_Board(){
        //Clear board
        for (int y=0; y<8; y++){
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                mailbox.set(index, new Point(x, y));
            }
        }

        //Kings
        pieceList_Set(0, new Piece(0, 4, 0, Type.KING)); mailbox_SetPiece(pieceList_Get(0));
        pieceList_Set(16, new Piece(16, 4, 7, Type.KING)); mailbox_SetPiece(pieceList_Get(16));

        //Queens
        pieceList_Set(1, new Piece(1, 3, 0, Type.QUEEN)); mailbox_SetPiece(pieceList_Get(1));
        pieceList_Set(17, new Piece(17, 3, 7, Type.QUEEN)); mailbox_SetPiece(pieceList_Get(17));

        //Bishops
        pieceList_Set(2, new Piece(2, 2, 0, Type.BISHOP)); mailbox_SetPiece(pieceList_Get(2));
        pieceList_Set(3, new Piece(5, 5, 0, Type.BISHOP)); mailbox_SetPiece(pieceList_Get(3));
        pieceList_Set(18, new Piece(18, 2, 7, Type.BISHOP)); mailbox_SetPiece(pieceList_Get(18));
        pieceList_Set(19, new Piece(19, 5, 7, Type.BISHOP)); mailbox_SetPiece(pieceList_Get(19));

        //Knights
        pieceList_Set(4, new Piece(4, 1, 0, Type.KNIGHT)); mailbox_SetPiece(pieceList_Get(4));
        pieceList_Set(5, new Piece(5, 6, 0, Type.KNIGHT)); mailbox_SetPiece(pieceList_Get(5));
        pieceList_Set(20, new Piece(20, 1, 7, Type.KNIGHT)); mailbox_SetPiece(pieceList_Get(20));
        pieceList_Set(21, new Piece(21, 6, 7, Type.KNIGHT)); mailbox_SetPiece(pieceList_Get(21));

        //Rooks
        pieceList_Set(6, new Piece(6, 0, 0, Type.ROOK)); mailbox_SetPiece(pieceList_Get(6));
        pieceList_Set(7, new Piece(7, 7, 0, Type.ROOK)); mailbox_SetPiece(pieceList_Get(7));
        pieceList_Set(22, new Piece(22, 0, 7, Type.ROOK)); mailbox_SetPiece(pieceList_Get(22));
        pieceList_Set(23, new Piece(23, 7, 7, Type.ROOK)); mailbox_SetPiece(pieceList_Get(23));

        //Pawns
        for (int x=8; x<16; x++){pieceList_Set(x, new Piece(x, x-8, 1, Type.PAWN)); mailbox_SetPiece(pieceList_Get(x));}
        for (int x=24; x<32; x++){pieceList_Set(x, new Piece(x, x-24, 6, Type.PAWN)); mailbox_SetPiece(pieceList_Get(x));}
    }


    @Override
    public String toString(){
        String out = "";
        for (int y=7; y>=0; y--){
            for (int x=0; x<8; x++){
                int index = x + (8*y);
                Piece val = mailbox.get(index).holding;
                String entry = "NULL";
                if (val!=null){entry= val.toString();}
                entry = new Formatter().format("%6s", entry).toString();
                out += entry + "   ";
            }
            out += "\n\n\n";
        }
        return out;
    }
}
