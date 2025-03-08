import com.example.multidevicechessapp.chessEngine.ArtificialOpponent;
import com.example.multidevicechessapp.chessEngine.Board;
import com.example.multidevicechessapp.chessEngine.Evaluator;

public class tmp {
    public static void main(String[] args) {
        Board b = new Board(); b.init_Board();
        Board b2 = new Board("r1bqkbnr/pppppppp/n7/8/8/N7/PPPPPPPP/2BQKBNR w kqKQ - 1 2");
        Board b3 = new Board("r1bqkbnr/pppppp1p/n7/1p6/8/N7/PPPPPPPP/R1BQKBNR w kqKQ - 1 2");
        System.out.println(b3);
        System.out.println(b3.toFEN());


        System.out.println("Above Evaluation Score: "+ Evaluator.EvaluateBoard(b3));
        System.out.println("Control Score: "+ Evaluator.EvaluateBoard(b));

        ArtificialOpponent op = new ArtificialOpponent(2);
        System.out.println(op.search(b3.toFEN(), true));
    }
}
