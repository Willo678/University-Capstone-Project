package com.multidevicechessapp.engine;


import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Class used to generate valid moves
 * <br>
 * Methods include:
 * <ul>
 *     <li>{@link #getPossibleLegalMoves(Board, int, int) Generating legal moves for given point}</li>
 *     <li>{@link #getAllPossibleLegalMoves(Board, boolean)}  Generating all legal moves for given colour}</li>
 *     <li>Generating defensive moves for given point / colour</li>
 * </ul>
 * @see Board
 * @see Move
 * @see Evaluator
 * @see ArtificialOpponent
 */
public class MoveGenerator {

    private MoveGenerator(){}

    /**
     * Gets all possible legal moves for a specific colour, given a FEN string
     * <br>
     * Legal moves are those which are semi-legal and do not leave the current player's king in check
     * @param b FEN String
     * @param isWhite Boolean indicating the colour to generate all legal moves for
     * @return ArrayList of all possible legal {@link Move}s
     * @see #getAllPossibleLegalMoves(Board, boolean)
     */
    public static ArrayList<Move> getAllPossibleLegalMoves(String b, boolean isWhite) {return getAllPossibleLegalMoves(new Board(b), isWhite);}

    /**
     * Gets all possible legal moves for a specific colour, given a board object
     * <br>
     * Legal moves are those which are semi-legal and do not leave the current player's king in check
     * @param b {@link Board} object to check
     * @param isWhite Boolean indicating the colour to generate all legal moves for
     * @return ArrayList of all possible legal {@link Move}s for given colour
     * @see Move
     * @see #getPossibleLegalMoves
     */
    public static ArrayList<Move> getAllPossibleLegalMoves(Board b, boolean isWhite) {
        ArrayList<Move> moves = new ArrayList<>();

        int startIndex = (isWhite) ? 0 : 16;
        for (int i=startIndex; i<(startIndex+16); i++) {
            Piece p = b.pieceList_Get(i);
            if (p==null) {continue;}
            moves.addAll(getPossibleLegalMoves(b, p.x, p.y));
        }

        return moves;
    }

    /**
     * Gets all moves which would defend a friendly piece and not leave the king in check
     * @param b FEN string representing the target {@link Board}
     * @param isWhite Boolean, whether we are analysing from the perspective of White or Black
     * @return An {@link ArrayList} of all valid defending {@link Move}s
     * @see #getAllLegalDefendingMoves(Board, boolean)
     */
    public static ArrayList<Move> getAllLegalDefendingMoves(String b, boolean isWhite) {return getAllLegalDefendingMoves(new Board(b), isWhite);}

    /**
     * Gets all moves which would defend a friendly piece and not leave the king in check
     * @param b Target {@link Board}
     * @param isWhite Boolean, whether we are analysing from the perspective of White or Black
     * @return An {@link ArrayList} of all valid defending {@link Move}s
     */
    public static ArrayList<Move> getAllLegalDefendingMoves(Board b, boolean isWhite) {
        ArrayList<Move> moves = new ArrayList<>();

        int startIndex = (isWhite) ? 0 : 16;
        for (int i=startIndex; i<(startIndex+16); i++) {
            Piece p = b.pieceList_Get(i);
            if (p==null) {continue;}
            moves.addAll(getPossibleLegalDefence(b, p.x, p.y));
        }

        //moves = moves.stream().filter(x->x.end.holding!=null).collect(Collectors.toCollection(ArrayList::new));
        return moves;
    }


    /**
     * Gets all possible semi-legal moves starting from a given coordinate from a FEN string representation
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b FEN string representation of the board
     * @param x X-Coordinate
     * @param y Y-Coordinate
     * @param findDefence Boolean, whether we are analysing to find the defending moves
     * @return An {@link ArrayList} containing semi-legal {@link Move}s
     * @see #getPossibleMoves(Board, int, int, boolean)
     */
    public static ArrayList<Move> getPossibleMoves(String b, int x, int y, boolean findDefence) {return getPossibleMoves(new Board(b), x, y, findDefence);}

    /**
     * Gets all possible semi-legal moves starting from a given coordinate on the board
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b Target {@link Board}
     * @param x X-Coordinate
     * @param y Y-Coordinate
     * @param findDefence Boolean, whether we are analysing to find the defending moves
     * @return An {@link ArrayList} containing semi-legal {@link Move}s
     */
    public static ArrayList<Move> getPossibleMoves(Board b, int x, int y, boolean findDefence){
        Point p = b.mailbox_Get(x, y);
        if (p==null || p.holding == null) {return new ArrayList<>();}
        switch (p.holding.type) {
            case PAWN:
                if (findDefence) {return getDefendingPawnMoves(b, p);}
                else {return getLegalPawnMoves(b, p);}
            case KNIGHT:
                return getAllKnightMoves(b, p);
            case BISHOP:
                return getAllBishopMoves(b, p);
            case ROOK:
                return getAllRookMoves(b, p);
            case QUEEN:
                return getAllQueenMoves(b, p);
            case KING:
                return getAllKingMoves(b, p);
            default:
                return new ArrayList<>();
        }
    }

    /**
     * Helper method for {@link ChessType#PAWN Pawns},
     * which detects whether a pawn has reached the opposite side of the board and is eligible for promotion
     * @param p Target {@link Point} containing a Pawn piece
     * @return Boolean, whether this Pawn is eligible for promotion
     */
    private static boolean couldPromote(Point p) {if (p.holding==null) {return false;}
        else {
            return p.y+((p.holding.isWhite()) ? 1 : -1) == ((p.holding.isWhite()) ? 7 : 0);
        }
    }

    /**
     * Gets all possible legal moves a pawn piece could make at the given point
     * <br>
     * Legal moves are those which are semi-legal and do not leave the player's king in check
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of legal {@link Move}s
     */
    private static ArrayList<Move> getLegalPawnMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;
        int modifier = (isWhite) ? 1 : -1;

        Point leftTake = b.mailbox_Get(p.x-1, p.y+modifier);
        if (leftTake!=null && leftTake.canTake(isWhite)) {
            if (couldPromote(p)) {for (int i=3; i<7; i++) {moves.add(new Move(p, leftTake, i));}}
            else {moves.add(new Move(p, leftTake));}
        }

        Point rightTake = b.mailbox_Get(p.x+1, p.y+modifier);
        if (rightTake!=null && rightTake.canTake(isWhite)) {
            if (couldPromote(p)) {for (int i=3; i<7; i++) {moves.add(new Move(p, rightTake, i));}}
            else {moves.add(new Move(p, rightTake));}
        }


        Point forward1 = b.mailbox_Get(p.x, p.y+modifier);
        if (forward1 != null && !forward1.blocking()) {
            if (couldPromote(p)) {for (int i=3; i<7; i++) {moves.add(new Move(p, forward1, i));}}
            else {moves.add(new Move(p, forward1));}
        }

        int startRank = (isWhite) ? 1 : 6;
        Point forward2 = b.mailbox_Get(p.x, p.y+(modifier*2));
        if (forward1 != null && forward2 != null && !forward1.blocking() && !forward2.blocking() && p.holding.y == startRank){moves.add(new Move(p, forward2, 1));}


        return moves;

    }
    /**
     * Gets all possible defending moves a pawn piece could make at the given point
     * <br>
     * Defending moves are moves which cannot be made, but target a point occupied by a friendly piece
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of defending {@link Move}s
     */
    private static ArrayList<Move> getDefendingPawnMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;
        int modifier = (isWhite) ? 1 : -1;

        Point leftTake = b.mailbox_Get(p.x-1, p.y+modifier);
        if (leftTake!=null) {
            if (couldPromote(p)) {for (int i=3; i<7; i++) {moves.add(new Move(p, leftTake, i));}}
            else {moves.add(new Move(p, leftTake));}
        }

        Point rightTake = b.mailbox_Get(p.x+1, p.y+modifier);
        if (rightTake!=null) {
            if (couldPromote(p)) {for (int i=3; i<7; i++) {moves.add(new Move(p, rightTake, i));}}
            else {moves.add(new Move(p, rightTake));}
        }


        return moves;

    }


    /**
     * Gets all possible semi-legal moves a knight piece could make at the given point
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of semi-legal {@link Move}s
     */
    private static ArrayList<Move> getAllKnightMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();

        int[][] toCheck = new int[][] {
                {-2, 1}, {-1, 2},
                {1, 2}, {2, 1},
                {-2, -1}, {-1, -2},
                {1, -2}, {2, -1}
        };

        for (int[] move : toCheck){
            Point moveTo = b.mailbox_Get(p.x+move[0], p.y+move[1]);
            if (moveTo!=null){moves.add(new Move(p, moveTo));}
        }

        return moves;

    }


    /**
     * Gets all possible semi-legal moves a bishop piece could make at the given point
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of semi-legal {@link Move}s
     */
    private static ArrayList<Move> getAllBishopMoves(Board b, Point p){
        int[][] toCheck = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1}
        };

        return checkVectors(b, p, toCheck);

    }


    /**
     * Gets all possible semi-legal moves a rook piece could make at the given point
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of semi-legal {@link Move}s
     */
    private static ArrayList<Move> getAllRookMoves(Board b, Point p){
        int[][] toCheck = new int[][] {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        return checkVectors(b, p, toCheck);

    }


    /**
     * Gets all possible semi-legal moves a queen piece could make at the given point
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of semi-legal {@link Move}s
     */
    private static ArrayList<Move> getAllQueenMoves(Board b, Point p){
        int[][] toCheck = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1},
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        return checkVectors(b, p, toCheck);

    }


    /**
     * Gets all possible semi-legal moves a king piece could make at the given point
     * <br>
     * Semi-legal moves do not validate whether a king is left in check after making such a move
     * @param b Target {@link Board}
     * @param p Origin {@link Point}
     * @return An {@link ArrayList} of semi-legal {@link Move}s
     */
    private static ArrayList<Move> getAllKingMoves(Board b, Point p) {
        ArrayList<Move> moves = new ArrayList<>();

        int[][] toCheck = new int[][] {
                {p.x, p.y+1}, {p.x, p.y-1}, {p.x-1, p.y}, {p.x+1, p.y},
                {p.x-1, p.y+1}, {p.x+1, p.y+1}, {p.x-1, p.y-1}, {p.x+1, p.y-1}
        };

        for (int[] move : toCheck){
            Point moveTo = b.mailbox_Get(move[0], move[1]);
            if (moveTo!=null){moves.add(new Move(p, moveTo));}
        }

        for (Move m : canCastle(b, p)) {
            if (m!=null) {moves.add(m);}
        }

        while(moves.remove(null));
        return moves;
    }


    /**
     * Checks each point along multiple vectors, originating from the provided {@link Point}
     * @param b Target {@link Board}
     * @param p Starting {@link Point}
     * @param toCheck 2D array containing vectors (1D arrays) to check
     * @return An {@link ArrayList} of all possible {@link Move}s along the given vectors
     */
    private static ArrayList<Move> checkVectors(Board b, Point p, int[][] toCheck) {
        ArrayList<Move> moves = new ArrayList<>();
        for (int[] vector : toCheck){
            int count = 1;
            Point checking = p;
            while (checking!=null && (checking.holding==null||checking==p)) {
                checking = b.mailbox_Get((p.x+(vector[0]*count)), (p.y+(vector[1]*count)));
                if (checking!=null) {moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null));
        return moves;
    }


    /**
     * Checks whether given colour could move to the provided point on the board
     * @param b Target {@link Board}
     * @param p Target {@link Point}
     * @param isWhite Boolean indicating whether to analyse from White or Black perspective
     * @return Validated {@link Point} or null
     * @see #canMoveToSpace(Board, int, int, boolean) 
     */
    private static Point canMoveToSpace(Board b, Point p, boolean isWhite){
        return canMoveToSpace(b, p.x, p.y, isWhite);
    }

    /**
     * Checks whether given colour could move to the provided point on the board
     * @param b Target {@link Board}
     * @param x X-Coordinate
     * @param y Y-Coordinate
     * @param isWhite Boolean indicating whether to analyse from White or Black perspective
     * @return Validated {@link Point} or null
     */
    private static Point canMoveToSpace(Board b, int x, int y, boolean isWhite){
        Point p = b.mailbox_Get(x, y);
        if (p!=null && p.canMoveTo(isWhite)){return p;} else {return null;}
    }

    /**
     * Checks whether a king is able to perform castling. This is where the king moves two points horizontally, either Queenside or Kingside, then the rook of that side moves over the king.
     * <br> <br>
     * In order to castle, the king and respective rook must not have moved previously; there must be not pieces between them; and the king must not pass through or end upon a square attacked by an opposing piece
     * @param b Target {@link Board}
     * @param p Target {@link Point} containing a King
     * @return An two-element array, with each element either a validated castling move or null
     * @see Board#castlingTracker
     */
    private static Move[] canCastle(Board b, Point p){
        boolean isWhite = p.holding.ID < 16;
        int row = (isWhite) ? 0 : 7;
        int mod = (isWhite) ? 2 : 0;

        Move[] moves = new Move[2];

        if (!(b.castlingTracker[mod] || b.castlingTracker[mod+1])){return moves;}
        Point leftRook = b.mailbox_Get(0,row);
        if (leftRook.holding!=null && leftRook.holding.type == ChessType.ROOK && leftRook.holding.isWhite()==isWhite && b.castlingTracker[mod+1]){
            boolean valid = true;
            for (int i=1; i<p.x; i++){
                if (b.mailbox_Get(i, row).holding != null){valid=false; break;}
            }
            if (valid){
                moves[0]=new Move(p, leftRook, 2);
            }
        }
        Point rightRook = b.mailbox_Get(7,row);
        if (rightRook.holding!=null && rightRook.holding.type == ChessType.ROOK && rightRook.holding.isWhite()==isWhite && b.castlingTracker[mod]){
            boolean valid = true;
            for (int i=6; i>p.x; i--){
                if (b.mailbox_Get(i, row).holding != null){valid=false; break;}
            }
            if (valid){moves[1]=new Move(p, rightRook, 2);}
        }

        return moves;
    }


    /**
     * Gets all possible legal moves for a given board and set of coordinates
     * @param b Target {@link Board}
     * @param x X-Coordinate
     * @param y Y-Coordinate
     * @return {@link ArrayList} of all possible legal {@link Move}s for given coordinates
     * @see #getPossibleMoves
     * @see Move
     * @see Board#checkMoveLegal 
     */
    public static ArrayList<Move> getPossibleLegalMoves(Board b, int x, int y) {
        ArrayList<Move> legalMoves = new ArrayList<>();

        ArrayList<Move> possibleMoves = getPossibleMoves(b, x, y, false);
        possibleMoves = possibleMoves.stream().filter(i->(canMoveToSpace(b, i.end, i.start.holding.isWhite())!=null)||i.moveType==2).collect(Collectors.toCollection(ArrayList::new));

        for (Move m : possibleMoves){
            if (b.checkMoveLegal(m)){
                legalMoves.add(m);
            }
        }
        return legalMoves;
    }

    /**
     * Gets all possible moves which defend a piece of the same colour
     * @param b Target {@link Board}
     * @param x X-Coordinate
     * @param y Y-Coordinate
     * @return {@link ArrayList} of all possible legal defending {@link Move}s for given coordinates
     * @see Move
     * @see #getPossibleMoves(Board, int, int, boolean)
     * @see Board#checkMoveLegal
     */
    public static ArrayList<Move> getPossibleLegalDefence(Board b, int x, int y) {
        ArrayList<Move> legalMoves = new ArrayList<>();

        ArrayList<Move> possibleMoves = getPossibleMoves(b, x, y, true);

        for (Move m : possibleMoves){
            if (b.checkMoveLegal(m)){
                legalMoves.add(m);
            }
        }
        return legalMoves;
    }

    /**
     * Simple helper method which checks whether a specific colour is checkmated
     * <br>
     * Checkmate means that a side can make no move which does not leave their king in check
     * @param b Target {@link Board}
     * @param isWhite Boolean indicating whether to check White or Black
     * @return Boolean indicating whether given colour is checkmated
     * @see #getAllPossibleLegalMoves
     */
    public static boolean isCheckMated(Board b, boolean isWhite) {
        return getAllPossibleLegalMoves(b, isWhite).isEmpty();
    }

}
