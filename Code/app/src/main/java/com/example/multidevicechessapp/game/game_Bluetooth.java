package com.example.multidevicechessapp.game;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothSocket;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.example.multidevicechessapp.baseApplication;
import com.example.multidevicechessapp.engine.Move;
import com.example.multidevicechessapp.engine.MoveGenerator;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

public class game_Bluetooth extends GameActivity {

    private static class TransmissionPair {
        public String left;
        public Object right;
        public TransmissionPair(String l, Object r) {
            left = l; right = r;
        }
    }

    BluetoothSocket socket;
    volatile Queue<TransmissionPair> outgoing = new ConcurrentLinkedDeque<>();


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }


    @Override
    protected void onFirstRun() {
        socket = baseApplication.getBtConnection();
        opponentThread = new Thread(new btThread());
        outgoing.add(new TransmissionPair("INFO", selfInfo));
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
    }


    //Overrides default touch event handling, detects if touch was within bounds of board
    //If so, calculates which square of the board the input was on
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        return super.onTouchEvent(event);
    }


    //Responsible for displaying the turn indicator above respective player's profile
    protected void updateTurnDisplay(){
        super.updateTurnDisplay();

    }


    //Displays the pieces on the correct areas of the screen
    protected void displayBoard(){
        super.displayBoard();
    }



    //Displays a 'dot' overlay above available moves upon move selection
    protected void displayMoves(){
        super.displayMoves();
    }


    //Handles input events within the board area of the screen
    protected void boardInputEvent(int xSquare, int ySquare){
        if (playingAsWhite!=isWhiteTurn){return;}

        super.boardInputEvent(xSquare, ySquare);
    }

    @Override
    protected void MakeMove(Move m){
        MakeMove(true, m);
    }

    @Override
    protected void MakeMove(boolean selfOriginating, Move m){

        if (selfOriginating){
            outgoing.add(new TransmissionPair("MAKEMOVE", m));
        }

        super.MakeMove(selfOriginating, m);

        if (MoveGenerator.isCheckMated(internalBoard, true)) {showEndDialogue(false);}
        if (MoveGenerator.isCheckMated(internalBoard, false)) {showEndDialogue(true);}
    }


    //Responsible for displaying a list of taken pieces by each user's profile
    protected void updateTakenDisplay(){
        super.updateTakenDisplay();
    }


    @SuppressLint("MissingPermission")
    protected void updateInfo(){
        super.updateInfo();
    }


    //Handles promotion of pieces
    protected void showPromotionDialogue(Move m) {
        super.showPromotionDialogue(m);
    }



    //Displays victory / loss message upon checkmate
    private void showEndDialogue(boolean whiteWon) {
        String msg1 = (((whiteWon) ? "White" : "Black")+" won!");
        String msg2 = (whiteWon==playingAsWhite) ? ("Congratulations!") : "Better luck next time!";

        super.showEndDialogue("Game Over", msg1, msg2);
    }



    @Override
    protected void onDestroy() {
        opponentThread.interrupt();
        baseApplication.setBtConnection(null);
        super.onDestroy();
    }


    private class btThread implements Runnable {

        @Override
        public void run() {
            Thread in = new Thread(new inThread());
            Thread out = new Thread(new outThread());

            Log.i("Bluetooth Control Thread", "Starting communication threads");
            in.start(); out.start();

            while (true) {
                if (Thread.currentThread().isInterrupted()) {
                    Log.i("Bluetooth Control Thread", "Interrupted, shutting down communication threads");
                    in.interrupt();
                    out.interrupt();
                    break;
                }
            }
        }
    }

    private class outThread implements Runnable {

        @Override
        public void run() {
            try (ObjectOutputStream writer = new ObjectOutputStream(socket.getOutputStream())){
                while (!Thread.currentThread().isInterrupted()) {
                    if (!outgoing.isEmpty()) {
                        TransmissionPair out = outgoing.poll();
                        Log.i("Outgoing Bluetooth Thread", "Broadcasting Command: '"+ Objects.requireNonNull(out).left+"'");
                        writer.writeObject(out.left);

                        if (out.right!=null) {
                            Log.i("Outgoing Bluetooth Thread", "Writing Payload: '"+ out.right+"'");
                            writer.writeObject(out.right);
                        } else {
                            Log.i("Outgoing Bluetooth Thread", "No Payload Attached");
                        }
                    }
                }
                writer.writeObject("QUIT");
                Log.i("Outgoing Bluetooth Thread", "Interrupted, shutting down");
            } catch (Exception e){
                Log.e("Outgoing Bluetooth Thread", e.toString());
            }
        }
    }

    private class inThread implements Runnable {

        @Override
        public void run() {
            try (ObjectInputStream reader = new ObjectInputStream(socket.getInputStream())) {
                while (!Thread.currentThread().isInterrupted()) {
                    String line = (String) reader.readObject();
                    Log.i("Incoming Bluetooth Thread", "Command: '"+line+"'");

                    switch (line) {
                        case "INFO":
                            String[] tmpInfo = (String[]) reader.readObject();
                            Log.i("Incoming Bluetooth Thread", "Received Opponent Info: '"+ Arrays.toString(tmpInfo)+"'");

                            runOnUiThread(() -> {
                                opponentInfo = tmpInfo;
                                updateInfo();
                                updateTurnDisplay();
                                displayBoard();
                            });
                            break;

                        case "MAKEMOVE":
                            Move received = (Move) reader.readObject();
                            Log.i("Incoming Bluetooth Thread", "Received Move: '"+ received.print()+"'");
                            runOnUiThread(() -> MakeMove(false, received));
                            break;

                        case "QUIT":
                            Log.i("Incoming Bluetooth Thread", "Received Quit Signal");
                            runOnUiThread(()->opponentThread.interrupt());
                            runOnUiThread(()->showEndDialogue("Disconnect", "Your Opponent Disconnected!", "Ah well, you were probably going to win anyway ;)"));
                            break;

                        default:
                            Log.w("Incoming Bluetooth Thread", "Unrecognised communication: '"+line+"'");
                    }

                } Log.i("Incoming Bluetooth Thread", "Interrupted, shutting down");
            } catch (Exception e){
                Log.e("Incoming Bluetooth Thread", e.toString());
            }
        }
    }





}

