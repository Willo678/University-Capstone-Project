package com.example.multidevicechessapp.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ArtificialOpponent {

    private static class Pair <G1, G2> {
        public G1 a;
        public G2 b;
        public Pair(G1 a, G2 b) {
            this.a = a; this.b = b;
        }
    }

    private List<Pair<Move, Float>> rootsChildrenScores;
    private boolean playingAsWhite;
    public int maxDepth;

    public ArtificialOpponent() {this.maxDepth=5;}
    public ArtificialOpponent(int maxDepth) {this.maxDepth = maxDepth;}


    public Move search(String b) {
        playingAsWhite = Objects.equals(b.split(" ")[1], "w");

        rootsChildrenScores = new ArrayList<>();
        minimax(0, playingAsWhite, b, -Float.MAX_VALUE, Float.MAX_VALUE);
        return getBestMove();
    }

    private Move getBestMove() {
        float MAX = -Float.MAX_VALUE;
        int best = -1;

        for (int i=0; i<rootsChildrenScores.size(); i++) {
            if (MAX < rootsChildrenScores.get(i).b) {
                MAX = rootsChildrenScores.get(i).b;
                best = i;
            }
        }

        return (best!=-1) ? rootsChildrenScores.get(best).a : null;
    }


    private float minimax(int depth, boolean whiteTurn, String board, float alpha, float beta) {

        boolean maximising = (whiteTurn==playingAsWhite);
        //If 'turn' is True, playing as White

        Board b = new Board(board);

        if (b.isChecked(!whiteTurn)) return 100;
        if (b.isChecked(whiteTurn)) return -100;

        //Gets all available points
        ArrayList<Move> movesAvailable = MoveGenerator.getAllPossibleLegalMoves(b, whiteTurn);
        //If no points available, or has reached max depth, returns the heuristic evaluation of the board
        if (movesAvailable.isEmpty() || depth>maxDepth) return ( ((whiteTurn) ? 1 : -1) *Evaluator.EvaluateBoard(b));

        float score;

        //Iterates through each available point
        for (Move move : movesAvailable) {

            Board tmp = new Board(b);

            if (maximising) { //If it is the AI's turn, maximises
                tmp.makeMove(move); //Places a temporary move for the current point
                score = minimax(depth + 1, !whiteTurn, tmp.toFEN(), alpha, beta); //Recurses with the new board state and player's turn
                if (depth == 0) {
                    rootsChildrenScores.add(new Pair<>(move, score));
                }
                if (score > alpha) {alpha = score;}

            } else { //Player's turn; minimises
                tmp.makeMove(move); //Places a temporary move for the current point
                score = minimax(depth + 1, !whiteTurn, tmp.toFEN(), alpha, beta); //Recurses with the new board state and AI's turn
                if (score<beta) {beta= score;}
            }
            if (alpha >= beta){
                break;} //This is the pruning
        }
        return (maximising) ? alpha : beta;
    }

}
