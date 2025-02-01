package com.example.multidevicechessapp.chessEngine;

import java.util.ArrayList;

public class PERFT {

    public static void main(String[] args) {

        ArrayList<Board> boards = new ArrayList<>();
        int depth = 4;
        int n_moves = 0;

        Board b = new Board();
        b.init_Board();
        boards.add(b);

        boolean isWhite = true;
        for (int i=0; i<depth; i++) {
            ArrayList<Board> results = new ArrayList<>();
            for (Board board : boards) {
                ArrayList<Move> moves = MoveGenerator.getAllPossibleLegalMoves(board, isWhite);
                n_moves+=moves.size();
                for (Move move : moves) {
                    Board tmpBoard = new Board(board);
                    tmpBoard.makeMove(move);
                    results.add(tmpBoard);
                }
            }
            isWhite=!isWhite;
            boards = new ArrayList<>(results);
            System.out.println("Iteration "+(i+1)+": "+n_moves);
            n_moves = 0;
        }

    }
/* Expected Results:
    1) 20
    2) 400
    3) 8902
    4) 197,281
    5) 4,865,609
    6) 119,060,324
 */


}
