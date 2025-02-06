package com.example.multidevicechessapp.chessEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class BoardEvaluator {

    static Map<ChessType, Integer> pieceScores = Map.of(ChessType.PAWN, 1,
                                                ChessType.PASSANT, 1,
                                                ChessType.BISHOP, 3,
                                                ChessType.KNIGHT, 3,
                                                ChessType.ROOK, 5,
                                                ChessType.QUEEN, 9,
                                                ChessType.KING, 100);

    public static int EvaluateFEN(String fen) {
        return EvaluateBoard(new Board(fen));
    }

    public static int EvaluateBoard(Board b) {

        int result = evaluateMaterial(b);

        return result;
    }


    private static int evaluateMaterial(Board b) {
        int score = 0;
        for (Piece p : b.pieceList) {
            if (p==null || p.type==ChessType.PASSANT) {continue;}
            score += (p.isWhite()) ? pieceScores.get(p.type) : -pieceScores.get(p.type);
        }

        return score;
    }


    private static int evaluatePawns(Board b) {

        Piece[] pawns = b.pieceList.stream().filter(x->x.type==ChessType.PAWN).toArray(Piece[]::new);



        return 0;
    }

}
