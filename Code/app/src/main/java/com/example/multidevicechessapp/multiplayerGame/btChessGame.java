package com.example.multidevicechessapp.multiplayerGame;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.chessEngine.Board;
import com.example.multidevicechessapp.chessEngine.Move;
import com.example.multidevicechessapp.chessEngine.Point;

import org.w3c.dom.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class btChessGame extends AppCompatActivity {

    btApplication app;
    BluetoothDevice device;




    TextView opponentInfo;
    LinearLayout selfInfo;
    ImageView boardDisplay;
    ImageView boardSelection;
    Map<Integer, ImageView> boardPieces = new HashMap<>(32);




    Board b = new Board();
    boolean isWhiteTurn = true;
    int boardSize = 0;
    int squareSize = 0;
    int[] boardXY = new int[2];
    int inputMode = 0;
    Point start;
    ArrayList<Move> possibleMoves;




    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_bt_chess_game);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        app = (btApplication) getApplication();
        device = app.btDevice;
        b.init_Board();


        opponentInfo = (TextView) findViewById(R.id.tmpOpponentInfo); opponentInfo.setText(device.getAddress());
        selfInfo = (LinearLayout) findViewById(R.id.selfInfo);


        boardDisplay = (ImageView) findViewById(R.id.boardImage);
        boardSelection = (ImageView) findViewById(R.id.boardSelection); boardSelection.setVisibility(View.VISIBLE);


        updateTurnDisplay();


    }


    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        boardSize = boardDisplay.getMeasuredWidth();
        boardDisplay.getLocationOnScreen(boardXY);
        squareSize = (int) ((boardSize/8));
        boardSelection.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));


        displayBoard();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Log.i("Touch Location", event.getX()+", "+event.getY());

        int xSquare;
        int ySquare;
        if (boardSize!=0 && squareSize!=0){
            if (event.getY()<boardXY[1] || event.getY()>(boardXY[1]+boardSize)){return super.onTouchEvent(event);}
            xSquare = (int) (event.getX()-boardXY[0])/squareSize;
            ySquare = (int) (event.getY()-boardXY[1])/squareSize;


            Log.i("Click Square", ("{"+xSquare+","+ySquare+"}"));


            inputEvent(xSquare, ySquare);
            displayBoard();
        }

        return super.onTouchEvent(event);
    }

    private void updateTurnDisplay(){
        TextView opponentIndicator = (TextView) findViewById(R.id.opponent_turnIndicator);
        TextView selfIndicator = (TextView) findViewById(R.id.self_turnIndicator);

        int g = View.GONE;
        int v = View.VISIBLE;

        opponentIndicator.setVisibility((isWhiteTurn) ? g : v);
        selfIndicator.setVisibility((isWhiteTurn) ? v : g);

    }


    private void displayBoard(){

        //Initialise board
        if (boardPieces.isEmpty()){
            for (int i=0; i<32; i++){
                boardPieces.put(i, new ImageView(this));
                this.addContentView(boardPieces.get(i), new ViewGroup.LayoutParams(squareSize, squareSize));
            }
        }



        for (int i=0; i<32; i++){
            int x = b.pieceList_Get(i).getX();
            int y = b.pieceList_Get(i).getY();
            boolean isWhite = b.pieceList_Get(i).isWhite();

            if (b.pieceList_Get(i).getX()==-1){boardPieces.get(i).setVisibility(View.GONE); continue;}

            int resourceID;
            switch (b.pieceList_Get(i).getType()) {
                case KING:
                    resourceID = (isWhite) ? R.drawable.piece_wking : R.drawable.piece_bking;
                    break;
                case QUEEN:
                    resourceID = (isWhite) ? R.drawable.piece_wqueen : R.drawable.piece_bqueen;
                    break;
                case BISHOP:
                    resourceID = (isWhite) ? R.drawable.piece_wbishop : R.drawable.piece_bbishop;
                    break;
                case KNIGHT:
                    resourceID = (isWhite) ? R.drawable.piece_wknight : R.drawable.piece_bknight;
                    break;
                case ROOK:
                    resourceID = (isWhite) ? R.drawable.piece_wrook : R.drawable.piece_brook;
                    break;
                case PAWN:
                    resourceID = (isWhite) ? R.drawable.piece_wpawn : R.drawable.piece_bpawn;
                    break;
                default:
                    continue;
            }
            boardPieces.get(i).setImageResource(resourceID);


            boardPieces.get(i).setX(boardXY[0]+(squareSize*(x)));
            boardPieces.get(i).setY(boardXY[1]+(squareSize*(7-y)));
            boardPieces.get(i).bringToFront();
            boardPieces.get(i).setVisibility(View.VISIBLE);

        }

    }


    private void inputEvent(int xSquare, int ySquare){
        boardSelection.setX(boardXY[0]+(squareSize*(xSquare)));
        boardSelection.setY(boardXY[1]+(squareSize*(ySquare)));
    }

}