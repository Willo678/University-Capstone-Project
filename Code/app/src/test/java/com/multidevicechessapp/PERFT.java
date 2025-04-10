package com.multidevicechessapp;

import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.engine.Move;
import com.multidevicechessapp.engine.MoveGenerator;

import java.util.ArrayList;

/** PERFT function for chess engine testing*/
public class PERFT {

    /** @see PERFT*/
    public static void main(String[] args) {

        ArrayList<String> boards = new ArrayList<>();
        int depth = 5;
        int n_moves = 0;

        Board b = new Board();
        b.init_Board();
        boards.add(b.toFEN());

        boolean isWhite = true;
        for (int i=0; i<depth; i++) {
            ArrayList<String> results = new ArrayList<>();
            for (String board : boards) {
                Board tmpBoard = new Board(board);
                ArrayList<Move> moves = MoveGenerator.getAllPossibleLegalMoves(tmpBoard, isWhite);
                n_moves+=moves.size();
                for (Move move : moves) {
                    tmpBoard = new Board(board);
                    tmpBoard.makeMove(move);
                    results.add(tmpBoard.toFEN());
                }
            }
            isWhite=!isWhite;
            boards = new ArrayList<>(results);
            System.out.println("Iteration "+(i+1)+": "+n_moves);
            n_moves = 0;
        }

    }
/*
  Expected Results:
    1) 20
    2) 400
    3) 8902
    4) 197,281
    5) 4,865,609
    6) 119,060,324
 */


}
