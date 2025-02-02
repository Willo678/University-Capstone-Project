import com.example.multidevicechessapp.chessEngine.Board;

public class tmp {
    public static void main(String[] args) {
        Board b = new Board("rnbqkbnr/pppppppp/8/8/8/P7/1PPPPPPP/RNBQKBNR b kqKQ - 0 1");
        Board b2 = new Board("r1bqkbnr/pppppppp/n7/8/8/N7/P8PPPPPPP/RNBQKBNR w kqKQ - 1 2");
        System.out.println(b2);
        System.out.println(b2.toFEN());
    }
}
