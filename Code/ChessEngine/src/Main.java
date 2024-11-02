import chessEngine.*;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Board b = new Board();
        b.init_Board();




        Scanner scanner = new Scanner(System.in);

        System.out.println(b);


        System.out.print("Enter your start move - ");
        String input = scanner.nextLine();

        while (input!=""){
            int x1 = Integer.valueOf(input.substring(0,1))-1; int y1 = Integer.valueOf(input.substring(1,2))-1;
            ArrayList<Move> possibleMoves =  MoveGenerator.getPossibleMoves(b, x1, y1);
            System.out.println(b.mailbox_Get(x1, y1).print() + " Possible moves: " + possibleMoves);
            if (possibleMoves.isEmpty()){
                System.out.println("No possible moves");
                System.out.print("Enter another start move - ");
                input = scanner.nextLine();
                continue;
            }

            System.out.print("Enter the destination move - ");
            input = scanner.nextLine();
            int x2 = Integer.valueOf(input.substring(0,1))-1; int y2 = Integer.valueOf(input.substring(1,2))-1;

            int moveIndex = possibleMoves.indexOf(new Move(new Point(0,0), new Point(x2, y2)));
            if (moveIndex == -1) {
                System.out.println("Invalid move");
                System.out.println("\n\n\n");
                System.out.println(b);
                System.out.print("Enter your next start move - ");
                input = scanner.nextLine();
                continue;
            }
            Move m = possibleMoves.get(moveIndex);
            if (!b.checkMoveLegal(m)){
                b.makeMove(m);
                System.out.println("\n\n\n");
                System.out.println(b);
                System.out.println("Is a king checked: " + !b.isLegalState());
                System.out.print("Enter your next start move - ");
                input = scanner.nextLine();
            } else {
                System.out.println("Invalid move - would place king in Check");
                System.out.println("\n\n\n");
                System.out.println(b);
                System.out.print("Enter your next start move - ");
                input = scanner.nextLine();
                continue;
            }
        }




    }
}