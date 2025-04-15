package com.multidevicechessapp;

import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import androidx.preference.PreferenceManager;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import static com.multidevicechessapp.UITestHelpers.*;

import android.content.SharedPreferences;

import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.engine.ChessType;
import com.multidevicechessapp.engine.Piece;
import com.multidevicechessapp.engine.Point;
import com.multidevicechessapp.game.game_AI;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;


/**
 * Instrumented test, which will execute on an Android device.
 * <br>
 * Tests Singleplayer VS AI mode
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class SingleplayerAiInstrumentedTest {

    @Rule
    public ActivityScenarioRule<MainActivity> ActivityRule = new ActivityScenarioRule<>(MainActivity.class);

    /**
     * Enters appropriate Activity as given colour
     * @param isWhite Whether 'chosenColour' should be White instead of Black
     */
    public void enterGame(boolean isWhite) {
        ActivityRule.getScenario().onActivity(
        activity -> activity.getApplication().registerActivityLifecycleCallbacks(ActivityCallback())
        );

        //Set preferred colour to appropriate team via SharedPreferencesManager
        SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(getInstrumentation().getTargetContext()).edit();
        if (!isWhite) {
            editor.putString("chosenColour", "0");
        } else {
            editor.putString("chosenColour", "1");
        }
        editor.commit();

        //Gets singleplayer button and presses it
        onView(withText(R.string.home_singleplayer_button)).check(matches(isDisplayed()));
        onView(withId(R.id.home_SinglePlayerButton)).perform(ViewActions.click());

        //Asserts now on correct activity
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored){}
        assertEquals(game_AI.class.getSimpleName(), getCurrentActivity().getClass().getSimpleName());
    }

    /**
     * Tests playing starting as white
     * <br>
     * Makes a move and verifies board state, waits for AI to make move, then verifies AI in fact made move
     */
    @Test
    public void startAsWhite() throws InterruptedException {
        enterGame(true);

        final int[][] boardXY = new int[1][2];
        final int[] squareSize = new int[1];
        onView(withId(R.id.game_boardImage)).perform(executeWithView(v->{
            v.getLocationOnScreen(boardXY[0]);
            squareSize[0]=(v.getMeasuredWidth()/8);
            return null;
        }));


        //Gets internal board field (irritating workaround involving reflection, insert cursing here)
        Board board = getClassField(getCurrentActivity(), "internalBoard");

        //Asserts board in initial state
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w kqKQ - 0 0", board.toFEN());

        Thread.sleep(2000);

        //Makes move with White piece
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*1.5), (int) (squareSize[0]*7.5)));
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*2.5), (int) (squareSize[0]*5.5)));


        //Asserts FEN string as expected after making move
        assertEquals("rnbqkbnr/pppppppp/8/8/8/2N5/PPPPPPPP/R1BQKBNR b kqKQ - 1 0", board.toFEN());
        try {
            Thread.sleep(15000);
        } catch (InterruptedException ignored){}
        assertNotEquals("rnbqkbnr/pppppppp/8/8/8/2N5/PPPPPPPP/R1BQKBNR b kqKQ - 1 0", board.toFEN());

    }


    /**
     * Tests playing starting as black
     * <br>
     * Waits for AI to make move and verifies move was made, then makes a move and verifies board state
     */
    @Test
    public void startAsBlack() {
        enterGame(false);

        final int[][] boardXY = new int[1][2];
        final int[] squareSize = new int[1];
        onView(withId(R.id.game_boardImage)).perform(executeWithView(v->{
            v.getLocationOnScreen(boardXY[0]);
            squareSize[0]=(v.getMeasuredWidth()/8);
            return null;
        }));


        //Gets internal board field (irritating workaround involving reflection, insert cursing here)
        Board board = getClassField(getCurrentActivity(), "internalBoard");

        //Asserts board in initial state
        assertEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w kqKQ - 0 0", board.toFEN());

        //Wait for AI to make first move
        try {
            Thread.sleep(15000);
        } catch (InterruptedException ignored){}
        assertNotEquals("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w kqKQ - 0 0", board.toFEN());


        //Makes move with black piece
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*2.5), (int) (squareSize[0]*6.5)));
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*2.5), (int) (squareSize[0]*5.5)));


        //Asserts correct piece was moved
        assertEquals(new Point(2, 2, new Piece(1, 2, 2, ChessType.PAWN)), board.mailbox_Get(2, 2));
    }



}