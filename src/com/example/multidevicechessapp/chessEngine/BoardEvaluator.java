package com.example.multidevicechessapp.chessEngine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class BoardEvaluator {

    static Map<ChessType, Integer> pieceScores = Map.of(ChessType.PAWN, 1,
                                                ChessType.PASSANT, 1,
                                                ChessType.BISHOP, 3,
                                                ChessType.KNIGHT, 3,
                                                ChessType.ROOK, 5,
                                                ChessType.QUEEN, 9,
                                                ChessType.KING, 100);

    public static float EvaluateFEN(String fen) {
        return EvaluateBoard(new Board(fen));
    }

    public static float EvaluateBoard(Board b) {

        //int result = evaluateMaterial(b);
        float result = (float) (
                        (1.0 * evaluateMaterial(b)) +
                        (0.5 * evaluateRisk(b)) +
                        (0.5 * evaluateDefence(b))
        );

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


    private static int evaluateRisk(Board b) {

        ArrayList<Piece> wMoves = MoveGenerator.getAllPossibleLegalMoves(b, true).stream().map(x->x.end.holding).filter(x->x!=null).collect(Collectors.toCollection(ArrayList::new));
        ArrayList<Piece> bMoves = MoveGenerator.getAllPossibleLegalMoves(b, false).stream().map(x->x.end.holding).filter(x->x!=null).collect(Collectors.toCollection(ArrayList::new));

        int score = 0;
        for (Piece p : b.pieceList) {
            if (p==null) {continue;}

            if (p.isWhite()) {
                if (bMoves.contains(p)) {score-=pieceScores.get(p.type);}
            } else {
                if (wMoves.contains(p)) {score+=pieceScores.get(p.type);}
            }
        }

        return score;
    }


    private static int evaluateDefence(Board b) {
        int score = 0;

        ArrayList<Move> wDefence = MoveGenerator.getAllLegalDefendingMoves(b, true);
        ArrayList<Move> bDefence = MoveGenerator.getAllLegalDefendingMoves(b, false);

        score = wDefence.size() - bDefence.size();
        return score;
    }


    private static int evaluatePawns(Board b) {

        Piece[] pawns = b.pieceList.stream().filter(x->x.type==ChessType.PAWN).toArray(Piece[]::new);



        return 0;
    }

}
