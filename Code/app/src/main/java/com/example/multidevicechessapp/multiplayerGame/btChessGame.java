package com.example.multidevicechessapp.multiplayerGame;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.multidevicechessapp.MainActivity;
import com.example.multidevicechessapp.R;
import com.example.multidevicechessapp.btApplication;
import com.example.multidevicechessapp.chessEngine.Board;
import com.example.multidevicechessapp.chessEngine.Move;
import com.example.multidevicechessapp.chessEngine.MoveGenerator;
import com.example.multidevicechessapp.chessEngine.Point;

import org.w3c.dom.Text;

import java.util.ArrayList;

public class btChessGame extends AppCompatActivity {

    btApplication app;
    BluetoothDevice device;



    Board b = new Board();
    TextView opponentInfo;
    TableLayout chessDisplay;
    Button makeMoveButton;
    EditText inputField;
    TextView movePreview;

    boolean isWhiteTurn = true;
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

        opponentInfo = (TextView) findViewById(R.id.tmpOpponentInfo);
        opponentInfo.setText(device.getAddress());

        chessDisplay = (TableLayout) findViewById(R.id.ChessView);

        displayBoard();

        makeMoveButton = (Button) findViewById(R.id.tmpMoveSubmit);
        inputField = (EditText) findViewById(R.id.tmpMoveInput2);
        movePreview = (TextView) findViewById(R.id.movePreview);

        makeMoveButton.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v){
                submitInput();
            }
        });
    }


    @SuppressLint("SetTextI18n")
    private void submitInput(){

        String input = inputField.getText().toString();
        inputField.setText("");
        Log.i("Chess Input", input);
        try {
            assert(input.length()==2);
            String c1 = input.substring(0, 1); String c2 = input.substring(1);
            int i1 = Integer.parseInt(c1); int i2 = Integer.parseInt(c2);
            Log.i("Chess Input Values", (i1 + ", " + i2));
            assert(i1>0 && i1<9 && i2>0 && i2<9);
        } catch (AssertionError e){
            displayError("Error: input must be a two digit number, with each digit in range 1-8");
            return;
        }

        if (inputMode==0) {
            start = b.mailbox_Get(Integer.parseInt(input.substring(0,1)) - 1, Integer.valueOf(input.substring(1)) - 1);
            if (start.holding==null || start.holding.isWhite()!=isWhiteTurn){
                displayError("Error: select a piece of your colour");
                return;
            }
            possibleMoves = MoveGenerator.getPossibleMoves(b, start);
            if (possibleMoves.isEmpty()){
                displayError("Error: No possible moves; enter another move");
                return;
            }
            movePreview.setText("Available moves: " + possibleMoves);
            inputMode = 1;
        }
        else if (inputMode==1) {
            Point end = b.mailbox_Get(Integer.parseInt(input.substring(0,1)) - 1, Integer.valueOf(input.substring(1)) - 1);
            int moveIndex = possibleMoves.indexOf(new Move(start, end));
            if (moveIndex==-1){
                displayError("Error: chosen destination is not within possible moves");
                return;
            }
            Move m = possibleMoves.get(moveIndex);
            if (!b.checkMoveLegal(m)){
                b.makeMove(m);
                isWhiteTurn=!isWhiteTurn;
                inputField.setText((isWhiteTurn ? "White" : "Black") + " turn, enter start move");
                displayBoard();
            } else {
                displayError("Error: illegal move");
            }

        }





    }

    private void displayError(String message){
        inputMode = 0;
        movePreview.setText(message);
        inputField.setText((isWhiteTurn ? "White" : "Black") + " turn, enter start move");
    }


    private void displayBoard(){

        int textSize = 8;

        chessDisplay.removeAllViews();

        for (int y=0; y<8; y++){
            TableRow row = new TableRow(this);
            for (int x=0; x<9; x++){
                String t = "";
                TextView text = new TextView(this);
                if (x==0){t = (8-y) + " |   ";}
                else {
                    t = b.mailbox_Get(x-1, 7-y).printPiece();
                    t = String.format("%10s", t);
                }
                text.setText(t);
                text.setTextSize(textSize);
                row.addView(text);
            }
            chessDisplay.addView(row);
        }

        TableRow headerRow = new TableRow(this);
        for (int i=0; i<9; i++) {
            String t = "";
            TextView text = new TextView(this);
            if (i>0){
                t = (Integer.toString(i));
                while (t.length()<10){t = " "+t+" ";}
            }
            text.setText(t);
            text.setTextSize(textSize);
            headerRow.addView(text);
        }
        chessDisplay.addView(headerRow);

    }

}