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
    Map<Integer, ImageButton> boardPieces = new HashMap<>(32);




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
        displayBoard();

    }


    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);

        boardSize = boardDisplay.getMeasuredWidth();
        boardDisplay.getLocationOnScreen(boardXY);
        squareSize = (int) ((boardSize/8));
        boardSelection.setLayoutParams(new ViewGroup.LayoutParams(squareSize, squareSize));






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


    }


    private void inputEvent(int xSquare, int ySquare){
        boardSelection.setX(boardXY[0]+(squareSize*(xSquare)));
        boardSelection.setY(boardXY[1]+(squareSize*(ySquare)));
    }

}