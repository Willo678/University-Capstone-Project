package com.example.multidevicechessapp.engine;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 
 */
public class Evaluator {

    /** How the score returned from {@link #evaluateMaterial} is weighed in final calculation*/
    public static double materialWeight = 1.5;
    /** How the score returned from {@link #evaluateMaterial} is weighed in final calculation*/
    public static double mobilityWeight = 0.3;
    /** How the score returned from {@link #evaluateMobility} is weighed in final calculation*/
    public static double riskWeight = 1.1;
    /** How the score returned from {@link #evaluateDefence} is weighed in final calculation*/
    public static double defenceWeight = 0.4; //0.5;
    /** How the score returned from {@link #evaluateKings} is weighed in final calculation*/
    public static double kingWeight = 1.0;
    /** How the score returned from {@link #evaluateRooks} is weighed in final calculation*/
    public static double rookWeight = 0.4;
    /** How the score returned from {@link #evaluateKnights} is weighed in final calculation*/
    public static double knightWeight = 1.0;
    /** How the score returned from {@link #evaluateBishops} is weighed in final calculation*/
    public static double bishopWeight = 1.0;
    /** How the score returned from {@link #evaluatePawns} is weighed in final calculation*/
    public static double pawnWeight = 0.2;




    public static Map<ChessType, Integer> pieceScores = Map.of(ChessType.PAWN, 1,
                                                ChessType.PASSANT, 1,
                                                ChessType.BISHOP, 3,
                                                ChessType.KNIGHT, 3,
                                                ChessType.ROOK, 5,
                                                ChessType.QUEEN, 9,
                                                ChessType.KING, 100);






    private static ArrayList<Point> wDefending = new ArrayList<>();
    private static ArrayList<Point> bDefending = new ArrayList<>();


    public static float EvaluateFEN(String fen) {
        return EvaluateBoard(new Board(fen));
    }

    public static float EvaluateBoard(Board b) {

        //int result = evaluateMaterial(b);
        float result;
        result = (float) (
                        (materialWeight * evaluateMaterial(b))
                        + (mobilityWeight * evaluateMobility(b))
                        + (riskWeight * evaluateRisk(b))
                        + (defenceWeight * evaluateDefence(b))
                        + (kingWeight * evaluateKings(b))
                        + (rookWeight * evaluateRooks(b))
                        + (knightWeight * evaluateKnights(b))
                        + (bishopWeight * evaluateBishops(b))
                        + (pawnWeight * evaluatePawns(b))
        );

        return result;
    }

    public static float EvaluateMove(String board, Move m) {return EvaluateMove(new Board(board), m);}
    public static float EvaluateMove(Board board, Move m) {
        Board b = new Board(board);
        boolean isWhite = m.start.holding.isWhite();
        float startScore = EvaluateBoard(b);
        b.makeMove(m);
        float endScore = EvaluateBoard(b);
        return (isWhite) ? endScore - startScore : startScore - endScore;
    }



    private static int evaluateMaterial(Board b) {
        int score = 0;
        for (Piece p : b.pieceList) {
            if (p==null || p.type==ChessType.PASSANT) {continue;}
            score += (p.isWhite()) ? pieceScores.get(p.type) : -pieceScores.get(p.type);
        }

        return score;
    }


    private static int evaluateMobility(Board b) {

        ArrayList<Move> wMoves = MoveGenerator.getAllPossibleLegalMoves(b, true);
        ArrayList<Move> bMoves = MoveGenerator.getAllPossibleLegalMoves(b, false);


        return wMoves.size()-bMoves.size();
    }

    private static int evaluateRisk(Board b) {

        ArrayList<Piece> wMoves = MoveGenerator.getAllLegalDefendingMoves(b, true).stream().map(x->x.end.holding).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));
        ArrayList<Piece> bMoves = MoveGenerator.getAllLegalDefendingMoves(b, false).stream().map(x->x.end.holding).filter(Objects::nonNull).collect(Collectors.toCollection(ArrayList::new));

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


        wDefending = wDefence.stream().map(x->x.end).collect(Collectors.toCollection(ArrayList::new));
        bDefending = bDefence.stream().map(x->x.end).collect(Collectors.toCollection(ArrayList::new));


        score = wDefence.size() - bDefence.size();
        return score;
    }


    private static int evaluatePawns(Board b) {
        Piece[] pawns = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.PAWN).toArray(Piece[]::new);
        int score = 0;

        for (Piece pawn : pawns) {
            int mod = (pawn.isWhite() ? 1 : -1);

            Point left = b.mailbox_Get(pawn.x-1, pawn.y); Point right = b.mailbox_Get(pawn.x+1, pawn.y);
            if (left!=null && left.holding(ChessType.PAWN, pawn.isWhite()) || right!=null && right.holding(ChessType.PAWN, pawn.isWhite())) {
                //Connected pawn, minor bonus
                score += mod * 3;

            }
            //Bonus for each pawn that is defended
            score += (int) (mod * 4 * MoveGenerator.getPossibleLegalDefence(b, pawn.x, pawn.y).stream().filter(x-> x.end.holding(ChessType.PAWN, pawn.isWhite())).count());

            //Bonus for center pawns
            if (pawn.x >= 3 && pawn.x <=5 && pawn.y >= 3 && pawn.y <= 5) {
                score += mod * 2;
            }

            boolean passedPawn = true;
            boolean doubledPawn = false;
            int counter = pawn.y;
            while (counter>=0 && counter<8) {
                Point p = b.mailbox_Get(pawn.x, counter);
                if (p!=null && p.holding(ChessType.PAWN)) {
                    if (p.holding.isWhite()==pawn.isWhite()) {
                        doubledPawn = true;
                    } else {
                        passedPawn = false;
                    }
                }
                counter+=mod;
            }

            if (passedPawn) {
                score+= mod*7;}
            if (doubledPawn) {score+= mod*1;}



        }
        //Pawn structure
            //Connected pawns - y
            //Passed pawns - y
            //Doubled pawns - y
        //Center control - y

        return score;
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
                    score+= (bishop.isWhite() ? -1 : 1) * 2;
                }
            }
        }

        return score;
    }


    private static int evaluateKnights(Board b) {

        Piece[] knights = b.pieceList.stream().filter(x->x!=null && x.type==ChessType.KNIGHT).toArray(Piece[]::new);

        int score = 0;


        for (Piece knight : knights) {

            //Decreasing value as pawns disappear
            score += (int) ((knight.isWhite() ? 0.5 : -0.5) * b.pieceList.stream().filter(x->x!=null && x.type==ChessType.PAWN && x.isWhite()!=knight.isWhite()).count());


            //Is current space defended by pawn?
            if (knight.isWhite()) {
                if (wDefending.contains(new Point(knight.x, knight.y, knight))) {
                    score += 5;
                    if (knight.y > 4) {
                        score += 5;
                    }
                }
            }
            else
                if (bDefending.contains(new Point(knight.x, knight.y, knight))) {
                    score -= 5;
                    if (knight.y<5) {
                        score -= 5;
                    }
            }

            for (Move m : MoveGenerator.getPossibleLegalMoves(b, knight.x, knight.y)) {

                //Is target space controlled by opponent?
                if (knight.isWhite()) {
                    if (bDefending.stream().anyMatch(x-> Objects.equals(x.toString(), m.end.toString()))) {
                        score -= pieceScores.get(ChessType.KNIGHT);
                    }
                } else {
                    if (wDefending.contains(m.end)) {
                        score += pieceScores.get(ChessType.KNIGHT);
                    }
                }

            }

        }


        return score;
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
