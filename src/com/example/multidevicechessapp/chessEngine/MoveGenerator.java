package com.example.multidevicechessapp.chessEngine;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.stream.Collectors;

public class MoveGenerator {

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

    public static ArrayList<Move> getAllLegalDefendingMoves(Board b, boolean isWhite) {
        ArrayList<Move> moves = new ArrayList<>();

        int startIndex = (isWhite) ? 0 : 16;
        for (int i=startIndex; i<(startIndex+16); i++) {
            Piece p = b.pieceList_Get(i);
            if (p==null) {continue;}
            moves.addAll(getPossibleLegalDefence(b, p.x, p.y));
        }

        moves = moves.stream().filter(x->x.end.holding!=null).collect(Collectors.toCollection(ArrayList::new));
        return moves;
    }

    public static ArrayList<Move> getPossibleMoves(Board b, int x, int y){return getPossibleMoves(b, x, y, false);}
    public static ArrayList<Move> getPossibleMoves(Board b, int x, int y, boolean findDefence){
        Point p = b.mailbox_Get(x, y);
        if (p==null || p.holding == null) {return new ArrayList<>();}
        switch (p.holding.type) {
            default:
                return new ArrayList<>();
            case PAWN:
                return getPawnMoves(b, p, findDefence);
            case KNIGHT:
                return getKnightMoves(b, p, findDefence);
            case BISHOP:
                return getBishopMoves(b, p, findDefence);
            case ROOK:
                return getRookMoves(b, p, findDefence);
            case QUEEN:
                return getQueenMoves(b, p, findDefence);
            case KING:
                return getKingMoves(b, p, findDefence);
        }
    }

    private static boolean couldPromote(Point p) {if (p.holding==null) {return false;}
        else {
            return p.y+((p.holding.isWhite()) ? 1 : -1) == ((p.holding.isWhite()) ? 7 : 0);
        }
    }
    private static ArrayList<Move> getPawnMoves(Board b, Point p){return getPawnMoves(b, p, false);}
    private static ArrayList<Move> getPawnMoves(Board b, Point p, boolean findDefence){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;
        int modifier = (isWhite) ? 1 : -1;

        Point leftTake = b.mailbox_Get(p.x-1, p.y+modifier);
        if (leftTake!=null && leftTake.canTake(isWhite^findDefence)) {
            if (couldPromote(p)) {for (int i=3; i<7; i++) {moves.add(new Move(p, leftTake, i));}}
            else {moves.add(new Move(p, leftTake));}
        }

        Point rightTake = b.mailbox_Get(p.x+1, p.y+modifier);
        if (rightTake!=null && rightTake.canTake(isWhite^findDefence)) {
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

    private static ArrayList<Move> getKnightMoves(Board b, Point p){return getKnightMoves(b, p, false);}
    private static ArrayList<Move> getKnightMoves(Board b, Point p, boolean findDefence){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int[][] toCheck = new int[][] {
                {p.x-2, p.y+1}, {p.x-1, p.y+2},
                {p.x+1, p.y+2}, {p.x+2, p.y+1},
                {p.x-2, p.y-1}, {p.x-1, p.y-2},
                {p.x+1, p.y-2}, {p.x+2, p.y-1}
        };

        for (int[] move : toCheck){
            Point moveTo = validateSpace(b, move[0], move[1], isWhite^findDefence);
            if (moveTo!=null){moves.add(new Move(p, moveTo));}
        }

        return moves;

    }

    private static ArrayList<Move> getBishopMoves(Board b, Point p){return getBishopMoves(b, p, false);}
    private static ArrayList<Move> getBishopMoves(Board b, Point p, boolean findDefence){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int[][] toCheck = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1}
        };

        for (int[] vector : toCheck){
            int count = 1;
            Point checking = p;
            while (checking!=null && (checking.holding==null||checking==p)) {
                checking = validateSpace(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite^findDefence);
                if (checking!=null){moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null));
        return moves;

    }

    private static ArrayList<Move> getRookMoves(Board b, Point p){return getRookMoves(b, p, false);}
    private static ArrayList<Move> getRookMoves(Board b, Point p, boolean findDefence){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int[][] toCheck = new int[][] {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        for (int[] vector : toCheck){
            int count = 1;
            Point checking = p;
            while (checking!=null && (checking.holding==null||checking==p)) {
                checking = validateSpace(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite^findDefence);
                if (checking!=null){moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null));
        return moves;

    }

    private static ArrayList<Move> getQueenMoves(Board b, Point p) {return getQueenMoves(b, p, false);}
    private static ArrayList<Move> getQueenMoves(Board b, Point p, boolean findDefence){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int[][] toCheck = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1},
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        for (int[] vector : toCheck){
            int count = 1;
            Point checking = p;
            while (checking!=null && (checking.holding==null||checking==p)) {
                checking = validateSpace(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite^findDefence);
                if (checking!=null){moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null));
        return moves;

    }

    private static ArrayList<Move> getKingMoves(Board b, Point p){return getKingMoves(b, p, false);}
    private static ArrayList<Move> getKingMoves(Board b, Point p, boolean findDefence){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int[][] toCheck = new int[][] {
                {p.x, p.y+1}, {p.x, p.y-1}, {p.x-1, p.y}, {p.x+1, p.y},
                {p.x-1, p.y+1}, {p.x+1, p.y+1}, {p.x-1, p.y-1}, {p.x+1, p.y-1}
        };

        for (int[] move : toCheck){
            Point moveTo = validateSpace(b, move[0], move[1], isWhite^findDefence);
            if (moveTo!=null){moves.add(new Move(p, moveTo));}
        }

        if (!findDefence) {
            moves.addAll(Arrays.asList(canCastle(b, p)));
        }

        while(moves.remove(null));
        return moves;

    }

    private static Point validateSpace(Board b, int x, int y, boolean isWhite){
        Point p = b.mailbox_Get(x, y); if (p!=null && p.canMoveTo(isWhite)){return p;} else {return null;}
    }

    public static Move[] canCastle(Board b, Point p){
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


    public static ArrayList<Move> getPossibleMoves(Board b, Point p) {
        return getPossibleMoves(b, p.x, p.y);
    }

    public static ArrayList<Move> getPossibleLegalMoves(Board b, int x, int y) {
        ArrayList<Move> legalMoves = new ArrayList<>();
        for (Move m : getPossibleMoves(b, x, y)){
            if (b.checkMoveLegal(m)){
                legalMoves.add(m);
            }
        }
        return legalMoves;
    }

    public static ArrayList<Move> getPossibleLegalDefence(Board b, int x, int y) {
        ArrayList<Move> legalMoves = new ArrayList<>();
        for (Move m : getPossibleMoves(b, x, y, true)){
            if (b.checkMoveLegal(m)){
                legalMoves.add(m);
            }
        }
        return legalMoves;
    }

    public static ArrayList<Move> getPossibleLegalMoves(Board b, Point p) {
        ArrayList<Move> legalMoves = new ArrayList<>();
        for (Move m : getPossibleMoves(b, p.x, p.y)){
            if (b.checkMoveLegal(m)){
                legalMoves.add(m);
            }
        }
        return legalMoves;
    }
}
