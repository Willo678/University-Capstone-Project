package com.example.multidevicechessapp.chessEngine;

import java.util.*;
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
        float result;
        result = (float) (
                        (1.0 * evaluateMaterial(b))
                        + (0.5 * evaluateRisk(b))
                        + (0.5 * evaluateDefence(b)) //Invalid result on control set
                        + (1.0 * evaluateKings(b))
                        + (0.25 * evaluateRooks(b))
                        + (1.0 * evaluateKnights(b))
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

        ArrayList<Piece> wMoves = MoveGenerator.getAllPossibleLegalMoves(b, true).stream().map(x->x.end.holding).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
        ArrayList<Piece> bMoves = MoveGenerator.getAllPossibleLegalMoves(b, false).stream().map(x->x.end.holding).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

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

        Piece[] pawns = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.PAWN).toArray(Piece[]::new);

        //Pawn structure
        //Center control

        return 0;
    }

    private static int evaluateBishops(Board b) {

        Piece[] bishops = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.BISHOP).toArray(Piece[]::new);
        int score = 0;

        int[][] toCheck = new int[][] {
                {1, 1}, {-1, 1}, {1, -1}, {-1, -1}
        };

        //Minor bonus if a side has two bishops
        if (Arrays.stream(bishops).filter(Piece::isWhite).count()==2) {score+=2;}
        if (Arrays.stream(bishops).filter(x->!x.isWhite()).count()==2) {score-=2;}


        for (Piece bishop : bishops) {
            //Penalty if blocked by own pawns
            for (int[] vector : toCheck) {
                boolean selfBlocked = false;

                int counter = 1;
                Point checking = b.mailbox_Get((bishop.x + (counter * vector[0])), (bishop.y + (counter * vector[1])));
                while (checking != null && counter<3) {
                    if (checking.holding != null) {
                        if (checking.holding.isWhite() == bishop.isWhite()) {
                            selfBlocked = true;
                        }

                    }
                    counter++;
                    checking = b.mailbox_Get((bishop.x + (counter * vector[0])), (bishop.y + (counter * vector[1])));
                }

                //Penalty if bishop blocked by own pieces
                if (selfBlocked) {
                    score+= (bishop.isWhite() ? -1 : 1) * 5;
                }
            }
        }

        return score;
    }


    private static int evaluateKnights(Board b) {

        Piece[] knights = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.KNIGHT).toArray(Piece[]::new);

        int score = 0;


        int[][] vectors = new int[][] {
                {-2, 1}, {-1, 2},
                {1, 2}, {2, 1},
                {-2, -1}, {-1, -2},
                {1, -2}, {2, -1}
        };
        for (Piece knight : knights) {

            //Decreasing value as pawns disappear
            score += (int) ((knight.isWhite() ? 0.5 : -0.5) * b.pieceList.stream().filter(x->x!=null && x.type==ChessType.PAWN && x.isWhite()!=knight.isWhite()).count());

            int modifier = (knight.isWhite()) ? 1 : -1;

            //Is current space defended by pawn?
            Point p1 = b.mailbox_Get(knight.x-1, knight.y-modifier);
            Point p2 = b.mailbox_Get(knight.x+1, knight.y-modifier);
            if ((p1!=null && p1.holding!=null && p1.holding.isWhite()==knight.isWhite()) || (p2!=null && p2.holding!=null && p2.holding.isWhite()==knight.isWhite())) {
                score+= (knight.isWhite() ? 1 : -1) * 5;
                //Is knight halfway or more across the board?
                if ((knight.y<=4) ^ (knight.isWhite())) {
                    score+= (knight.isWhite() ? 1 : -1) * 5;
                }
            }

            for (int[] vector : vectors) {

                //Is target space controlled by opponent?
                p1 = b.mailbox_Get(knight.x+vector[0]-1, knight.y+vector[1]+modifier);
                p2 = b.mailbox_Get(knight.x+vector[0]+1, knight.y+vector[1]+modifier);
                if ((p1!=null && p1.holding!=null && p1.holding.isWhite()!=knight.isWhite()) || (p2!=null && p2.holding!=null && p2.holding.isWhite()!=knight.isWhite())) {
                    score+= (knight.isWhite() ? -1 : 1) * pieceScores.get(ChessType.KNIGHT);
                }


            }

        }


        return 0;
    }


    private static int evaluateRooks(Board b) {

        Piece[] rooks = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.ROOK).toArray(Piece[]::new);

        int[][] vectors = {{1,0}, {-1, 0}, {0, 1}, {0, -1}};

        int score = 0;

        for (Piece rook : rooks) {

            for (int[] vector : vectors) {
                boolean open = true;
                boolean semiOpen = true;

                int counter = 1;
                Point checking = b.mailbox_Get((rook.x+(counter*vector[0])), (rook.y+(counter*vector[1])));
                while (checking!=null) {
                    if (checking.holding!=null) {
                        open = false;
                        if (checking.holding.isWhite()!=rook.isWhite()) {
                            if (checking.holding.type==ChessType.QUEEN) {
                                score+= (rook.isWhite() ? 5 : -5);
                            }
                        } else {
                            if (semiOpen && checking.holding.type==ChessType.ROOK) {
                                score += (rook.isWhite() ? 5 : -5);
                            }
                            semiOpen = false;


                        }

                    }
                    //Do stuff here

                    counter++;
                    checking = b.mailbox_Get((rook.x+(counter*vector[0])), (rook.y+(counter*vector[1])));
                }

                //Open and semi-open file checking
                if (open && vector[1]!=0) {score+= (rook.isWhite() ? 10 : -10);}
                else if (semiOpen && vector[1]!=0) {score+= (rook.isWhite() ? 5 : -5);}

                //Rank checking
                if (rook.y == (rook.isWhite() ? 6 : 1) && semiOpen) {
                    score+= (rook.isWhite() ? 5 : -5);
                }
            }

            //Check if rook is on open file - y
            //Check if rook on semi-open file - y
            //Check if rook on 7th rank - y
            //Small bonus for rook with enemy queen on same file (open or not) - y
            //Bonus for rooks defending each other - y
        }

        return score;
    }


    private static int evaluateQueens(Board b) {

        Piece[] queens = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.QUEEN).toArray(Piece[]::new);



        return 0;
    }


    //Currently only evaluates whether kings are checked
    private static int evaluateKings(Board b) {

        int score = 0;

        if (b.isChecked(b.expectedWhiteTurn)) {
            score += (b.expectedWhiteTurn) ? -50 : 50;
        }

        //Check distance of nearby attacking pieces, weight by piecevalue

        return score;
    }


}
