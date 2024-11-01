package chessEngine;

import java.util.ArrayList;
import java.util.Arrays;

public class MoveGenerator {
    public static ArrayList<Move> getPossibleMoves(Board b, int x, int y){
        Point p = b.mailbox_Get(x, y);
        if (p.holding == null) {return new ArrayList<>();}
        return switch (p.holding.type) {
            default -> new ArrayList<>();
            case PAWN -> getPawnMoves(b, p);
            case KNIGHT -> getKnightMoves(b, p);
            case BISHOP -> getBishopMoves(b, p);
            case ROOK -> getRookMoves(b, p);
            case QUEEN -> getQueenMoves(b, p);
            case KING -> getKingMoves(b, p);
        };
    }

    private static ArrayList<Move> getPawnMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;
        int modifier = (isWhite) ? 1 : -1;

        Point leftTake = b.mailbox_Get(p.x-1, p.y+modifier); if (leftTake!=null && leftTake.canTake(isWhite)){moves.add(new Move(p, leftTake));}
        Point rightTake = b.mailbox_Get(p.x+1, p.y+modifier); if (rightTake!=null && rightTake.canTake(isWhite)){moves.add(new Move(p, rightTake));}
        Point forward1 = b.mailbox_Get(p.x, p.y+modifier); if (forward1 != null &&forward1.canMoveTo(isWhite)){moves.add(new Move(p, forward1));}
        Point forward2 = b.mailbox_Get(p.x, p.y+(modifier*2)); if (forward2 != null && forward1.canMoveTo(isWhite) && forward2.canMoveTo(isWhite) && !p.holding.moved){moves.add(new Move(p, forward2, 1));}


        return moves;

    }

    private static ArrayList<Move> getKnightMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = (p.holding.ID<16) ? true : false;

        int toCheck[][] = new int[][] {
                {p.x-2, p.y+1}, {p.x-1, p.y+2},
                {p.x+1, p.y+2}, {p.x+2, p.y+1},
                {p.x-2, p.y-1}, {p.x-1, p.y-2},
                {p.x+1, p.y-2}, {p.x+2, p.y-1}
        };

        for (int[] move : toCheck){
            Point moveTo = validateMove(b, move[0], move[1], isWhite);
            if (moveTo!=null){moves.add(new Move(p, moveTo));}
        }

        return moves;

    }

    private static ArrayList<Move> getBishopMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int toCheck[][] = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1}
        };

        for (int[] vector : toCheck){
            int count = 1;
            Point checking = validateMove(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite);
            while (checking!=null) {
                checking = validateMove(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite);
                if (checking!=null){moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null)){};
        return moves;

    }


    private static ArrayList<Move> getRookMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int toCheck[][] = new int[][] {
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        for (int[] vector : toCheck){
            int count = 1;
            Point checking = validateMove(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite);
            while (checking!=null && checking.holding==null) {
                checking = validateMove(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite);
                if (checking!=null){moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null)){};
        return moves;

    }


    private static ArrayList<Move> getQueenMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int toCheck[][] = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1},
                {1, 0}, {-1, 0}, {0, 1}, {0, -1}
        };

        for (int[] vector : toCheck){
            int count = 1;
            Point checking = validateMove(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite);
            while (checking!=null) {
                checking = validateMove(b, (p.x+(vector[0]*count)), (p.y+(vector[1]*count)), isWhite);
                if (checking!=null){moves.add(new Move(p, checking));}
                count++;
            }
        }

        while(moves.remove(null)){};
        return moves;

    }


    private static ArrayList<Move> getKingMoves(Board b, Point p){

        ArrayList<Move> moves = new ArrayList<>();
        boolean isWhite = p.holding.ID < 16;

        int toCheck[][] = new int[][] {
                {p.x, p.y+1}, {p.x, p.y-1}, {p.x-1, p.y}, {p.x+1, p.y},
                {p.x-1, p.y+1}, {p.x+1, p.y+1}, {p.x-1, p.y-1}, {p.x+1, p.y-1}
        };

        for (int[] move : toCheck){
            Point moveTo = validateMove(b, move[0], move[1], isWhite);
            if (moveTo!=null){moves.add(new Move(p, moveTo));}
        }

        moves.addAll(Arrays.asList(canCastle(b, p)));

        while(moves.remove(null)){};
        return moves;

    }

    private static Point validateMove(Board b, int x, int y, boolean isWhite){
        Point p = b.mailbox_Get(x, y); if (p!=null && p.canMoveTo(isWhite)){return p;} else {return null;}
    }

    public static Move[] canCastle(Board b, Point p){
        boolean isWhite = p.holding.ID < 16;
        int row = (isWhite) ? 0 : 7;

        Move[] moves = new Move[2];

        if (p.holding.moved){return moves;}
        Point leftRook = b.mailbox_Get(0,row);
        if (leftRook.holding!=null && !leftRook.holding.moved){
            boolean valid = true;
            for (int i=1; i<p.x; i++){
                Piece piece = b.mailbox_Get(i, row).holding;
                if (piece != null && piece.type!=Type.PASSANT){valid=false; break;}
            }
            if (valid){moves[0]=new Move(p, leftRook, 2);}
        }
        Point rightRook = b.mailbox_Get(7,row);
        if (rightRook.holding!=null && !rightRook.holding.moved){
            boolean valid = true;
            for (int i=6; i>p.x; i--){
                if (b.mailbox_Get(i, row).holding != null){valid=false; break;}
            }
            if (valid){moves[1]=new Move(p, rightRook, 2);}
        }

        return moves;
    }


    public static boolean isLegal(Board b){
        return !(isWhiteChecked(b) || isBlackChecked(b));
    }

    private static boolean isWhiteChecked(Board b){
        return true;
    }

    private static boolean isBlackChecked(Board b){
        return true;
    }
}
