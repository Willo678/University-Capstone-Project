package com.example.multidevicechessapp.game;

import android.bluetooth.BluetoothSocket;
import android.util.Log;

import com.example.multidevicechessapp.baseApplication;
import com.example.multidevicechessapp.engine.Move;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Arrays;
import java.util.Objects;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * Multiplayer over Bluetooth mode derived from {@link GameActivity}
 */
public class game_Bluetooth extends GameActivity {

    /**
     * Internal helper class, used for passing outgoing command:data pairs to communication threads
     * <br> e.g.
     * <ul>
     *     <li>"MAKEMOVE"  :  {@link Move}</li>
     *     <li>"INFO       :  {@link #selfInfo}</li>
     *     <li>"QUIT"      :  null</li>
     * </ul>
     * @see outThread
     */
    private static class TransmissionPair {
        /** Command to be sent through output socket*/
        public String command;
        /** Optional payload to be sent through output socket*/
        public Object payload;

        public TransmissionPair(String a, Object b) {
            command = a; payload = b;
        }
    }

    /** Reference to bluetooth communication socket*/
    BluetoothSocket socket;
    /** Queue data structure used to pass {@link TransmissionPair}s to {@link outThread outgoing thread}*/
    volatile Queue<TransmissionPair> outgoing = new ConcurrentLinkedDeque<>();


    /**
     * Contains code to be executed on first run
     * <br>
     * Sets {@link #socket} value, initialises {@link #opponentThread}, and transmits self info
     */
    @Override
    protected void onFirstRun() {
        socket = baseApplication.getBtConnection();
        opponentThread = new Thread(new btThread());
        outgoing.add(new TransmissionPair("INFO", selfInfo));
        logTag = "Bluetooth Game";
    }


    /**
     * Returns without processing input if <code>playingAsWhite!=isWhiteTurn</code>
     * <br><br>
     * {@inheritDoc}
     */
    protected void boardInputEvent(int xSquare, int ySquare){
        if (playingAsWhite!=isWhiteTurn){return;}

        super.boardInputEvent(xSquare, ySquare);
    }


    /**
     * If move was originated from this device, broadcasts it to opponent
     * <br><br>
     * {@inheritDoc}
     * @see outThread
     * @see inThread
     */
    @Override
    protected void MakeMove(boolean selfOriginating, Move m){
        if (selfOriginating){
            outgoing.add(new TransmissionPair("MAKEMOVE", m));
        }

        super.MakeMove(selfOriginating, m);
    }


    /**
     * Shows an appropriate game end message
     * @param whiteWon Whether White won (true) or Black won (false)
     * @see #showEndDialogue(String, String, String)
     */
    @Override
    protected void showEndDialogue(boolean whiteWon) {
        String msg1 = (((whiteWon) ? "White" : "Black")+" won!");
        String msg2 = (whiteWon==playingAsWhite) ? ("Congratulations!") : "Better luck next time!";

        super.showEndDialogue("Game Over", msg1, msg2);
    }


    @Override
    protected void onDestroy() {
        baseApplication.setBtConnection(null);
        super.onDestroy();
    }


    //Threads


    /**
     * Internal class responsible for handling both {@link inThread inThread} and {@link outThread outThread}
     * <br>
     * Upon receiving interrupt, immediately interrupts both child Threads.
     */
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

    /**
     * Internal class responsible for handling outgoing communication. Designed with extensibility in mind.
     * <br>
     * Always broadcasts the first item in the queue, sending command and then payload if applicable.
     * Upon interrupt, broadcasts "QUIT" command.
     * @see btThread
     */
    private class outThread implements Runnable {

        @Override
        public void run() {
            try (ObjectOutputStream writer = new ObjectOutputStream(socket.getOutputStream())){
                while (!Thread.currentThread().isInterrupted()) {
                    if (!outgoing.isEmpty()) {
                        TransmissionPair out = outgoing.poll();
                        Log.i("Outgoing Bluetooth Thread", "Broadcasting Command: '"+ Objects.requireNonNull(out).command +"'");
                        writer.writeObject(out.command);

                        if (out.payload !=null) {
                            Log.i("Outgoing Bluetooth Thread", "Writing Payload: '"+ out.payload +"'");
                            writer.writeObject(out.payload);
                        } else {
                            Log.i("Outgoing Bluetooth Thread", "No Payload Attached");
                        }
                    }
                }
                writer.writeObject("QUIT");
                Log.i("Outgoing Bluetooth Thread", "Interrupted, shutting down");
            } catch (Exception e){
                Log.e("Outgoing Bluetooth Thread", "Error", e);
                runOnUiThread(()->showEndDialogue("Disconnect", "Connection Error!", "Ah well, you were probably going to win anyway ;)"));
            }
        }
    }

    /**
     * Internal class responsible for handling incoming communication. Designed with extensibility in mind.
     * <br>
     * Awaits incoming communication, then switches behaviour appropriately.
     * Handles:
     * <ul>
     *     <li>INFO command - awaits for expected payload, decodes it, then assigns {@link #opponentInfo}</li>
     *     <li>MAKEMOVE command - awaits for expected payload, decodes it, then makes the move</li>
     *     <li>QUIT command - interrupts, and shows appropriately titled {@link #showEndDialogue endDialogue}</li>
     *     <li>Unexpected input - ignores and writes a message to the log</li>
     * </ul>
     * @see btThread
     */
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
                Log.e("Incoming Bluetooth Thread", "Error", e);
                runOnUiThread(()->showEndDialogue("Disconnect", "Connection Error!", "Ah well, you were probably going to win anyway ;)"));
            }
        }
    }





}

