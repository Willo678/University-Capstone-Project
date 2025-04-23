package com.multidevicechessapp.engine;

import static java.lang.Math.abs;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Aims to generate optimal moves given {@link Board} states, exploring the search space of possible moves using minimax and alpha-beta pruning
 * @see Board
 * @see Move
 * @see MoveGenerator
 * @see Evaluator
 */
public class ArtificialOpponent {

    /** Internal helper class, stores a [{@link Move}:score] pair*/
    private static class Pair {
        public Move move;
        public Float score;
        public Pair(Move move, Float score) {
            this.move = move; this.score = score;
        }
    }

    /** A list of {@link Pair Pairs} for each available move of the initial board state*/
    private List<Pair> rootsChildrenScores;
    /** Tracks whether the AI is playing as White or Black*/
    private boolean playingAsWhite;
    /** Limits the maximum search depth*/
    public int maxDepth;

    /** Default constructor, sets {@link #maxDepth} to 5*/
    public ArtificialOpponent() {this.maxDepth=5;}

    /**
     * Alternate constructor with configurable {@link #maxDepth}
     * @param maxDepth Initial {@link #maxDepth}
     */
    public ArtificialOpponent(int maxDepth) {this.maxDepth = maxDepth;}


    /**
     * Explores a search space based upon available moves of a given {@link Board} state
     * @param b FEN string representation of Board
     * @return {@link Move} Best found move
     */
    public Move search(String b) {
        playingAsWhite = Objects.equals(b.split(" ")[1], "w");

        rootsChildrenScores = new ArrayList<>();
        minimax(0, playingAsWhite, b, -Float.MAX_VALUE, Float.MAX_VALUE);
        return getBestMove();
    }

    /**
     * Finds the {@link Pair} within {@link #rootsChildrenScores} with the best score
     * @return {@link Move} with the highest score
     */
    private Move getBestMove() {
        float MAX = -Float.MAX_VALUE;
        int best = -1;

        for (int i=0; i<rootsChildrenScores.size(); i++) {
            if (MAX < rootsChildrenScores.get(i).score) {
                MAX = rootsChildrenScores.get(i).score;
                best = i;
            }
        }

        return (best!=-1) ? rootsChildrenScores.get(best).move : null;
    }


    /**
     * Minimax algorithm, implements alpha-beta pruning
     * <br> <br>
     * Explores the search tree recursively:
     * <ul>
     *     <li>Recursive case (<code>depth!={@link #maxDepth}</code>): Recurses on each possible move for the current turn, returning the best score; maximises if AI's turn, minimises if opponent's turn</li>
     *     <li>Base case (<code>depth=={@link #maxDepth}</code>): Returns the relative value of the board state</li>
     * </ul>
     * @param depth Current recursion depth
     * @param whiteTurn Whether it is White or Black's turn - depending on {@link #playingAsWhite}, affects whether we maximise or minimise
     * @param board FEN representation of the current state of the Board
     * @param alpha Best found maximising score
     * @param beta Best found minimising score
     * @return Best score found
     *
     * @see <a href="https://en.wikipedia.org/wiki/Alpha%E2%80%93beta_pruning">Wikipedia: Alpha-Beta Pruning</a>
     */
    private float minimax(int depth, boolean whiteTurn, String board, float alpha, float beta) {

        boolean maximising = (whiteTurn==playingAsWhite);
        //If 'whiteTurn' is True, playing as White

        Board b = new Board(board);

        if (MoveGenerator.isCheckMated(b, !maximising)) return 1000;
        if (MoveGenerator.isCheckMated(b, maximising)) return -1000;

        //Gets all available points
        ArrayList<Move> movesAvailable = MoveGenerator.getAllPossibleLegalMoves(b, whiteTurn);
        //If no points available, or has reached max depth, returns the heuristic evaluation of the board
        // If it is not white's turn, negates the evaluated score
        if (movesAvailable.isEmpty() || depth>maxDepth) return ( ((playingAsWhite) ? 1 : -1) * (Evaluator.EvaluateBoard(b)));

        //Stores best found move
        float bestScore = (maximising) ? -Float.MAX_VALUE : Float.MAX_VALUE;

        //Iterates through each available point
        for (Move move : movesAvailable) {
            float score;
            Board tmp = new Board(b);

            if (maximising) { //If it is the AI's turn, maximises
                tmp.makeMove(move); //Places a temporary move for the current point
                score = minimax(depth + 1, !whiteTurn, tmp.toFEN(), alpha, beta); //Recurses with the new board state and player's turn

                if (depth == 0) { //If root node
                    rootsChildrenScores.add(new Pair(move, score));
                }

                if (score > alpha) {alpha = score;}
                if (score > bestScore) {bestScore = score;}

            } else { //Player's turn; minimises
                tmp.makeMove(move); //Places a temporary move for the current point
                score = minimax(depth + 1, !whiteTurn, tmp.toFEN(), alpha, beta); //Recurses with the new board state and AI's turn

                if (score < beta) {beta = score;}
                if (score < bestScore) {bestScore = score;}
            }

            if (alpha >= beta){break;} //This is the pruning
        }
        return bestScore;
    }

}
