package com.multidevicechessapp;

import com.multidevicechessapp.engine.*;

import java.util.ArrayList;
import java.util.Scanner;

/** Text-based chess game vs {@link ArtificialOpponent} for testing purposes*/
public class PlayVsAI {
    /** @see PlayVsAI*/
    public static void main(String[] args) {
        Board b = new Board();
        b.init_Board();



        Scanner scanner = new Scanner(System.in);




        String input;
        String tmpMessage = "";
        boolean whiteTurn = true;
        ArtificialOpponent opponent = new ArtificialOpponent(3);

        while (true) {
            System.out.println(b);
            String turnColour = (whiteTurn) ? "White" : "Black";
            System.out.println(turnColour+" turn:");

            if (whiteTurn) {
                input = scanner.nextLine();


                System.out.println(tmpMessage);
                if (!input.isEmpty()) {
                    int x1 = Integer.parseInt(input.substring(0, 1)) - 1;
                    int y1 = Integer.parseInt(input.substring(1, 2)) - 1;

                    Point start = b.mailbox_Get(x1, y1);
                    if (start.holding == null || start.holding.isWhite() != whiteTurn) {
                        tmpMessage = "Must move a " + turnColour + " piece";
                        continue;
                    }
                    ArrayList<Move> possibleMoves = MoveGenerator.getPossibleLegalMoves(b, x1, y1);
                    System.out.println(b.mailbox_Get(x1, y1).print() + " Possible moves: " + possibleMoves);
                    if (possibleMoves.isEmpty()) {
                        tmpMessage = "No possible moves, enter another move";
                        continue;
                    }

                    System.out.print("Enter the destination move - ");
                    input = scanner.nextLine();
                    if (!input.isEmpty()) {
                        int x2 = Integer.parseInt(input.substring(0, 1)) - 1;
                        int y2 = Integer.parseInt(input.substring(1, 2)) - 1;

                        int moveIndex = possibleMoves.indexOf(new Move(new Point(0,0), new Point(x2, y2)));
                        if (moveIndex == -1) {
                            tmpMessage = "Invalid move, enter another move";
                            continue;
                        }
                        Move m = possibleMoves.get(moveIndex);
                        if (b.checkMoveLegal(m)){
                            b.makeMove(m);
                            tmpMessage = "Is a king checked: " + (b.isChecked(true) || b.isChecked(false));
                            whiteTurn = !whiteTurn;
                        } else {
                            tmpMessage = "Invalid move - would place king in Check; enter another move";
                        }
                    }
                }
            } else {
                b.makeMove(opponent.search(b.toFEN()));
                whiteTurn = true;
            }
        }
    }
}
