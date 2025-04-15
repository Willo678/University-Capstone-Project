package com.multidevicechessapp;

import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import static com.multidevicechessapp.TestHelpers.*;

import android.util.Log;

import com.multidevicechessapp.engine.Board;
import com.multidevicechessapp.game.game_passandplay;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;


/**
 * Instrumented test, which will execute on an Android device.
 * <br>
 * Tests pass and play mode
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class PassandplayInstrumentedTest {

    @Rule
    public ActivityScenarioRule<MainActivity> ActivityRule = new ActivityScenarioRule<>(MainActivity.class);


    /** Enters appropriate Activity*/
    @Before
    public void enterGame() {
        ActivityRule.getScenario().onActivity(
                activity -> activity.getApplication().registerActivityLifecycleCallbacks(ActivityCallback())
        );

        //Gets singleplayer button and presses it
        onView(withText(R.string.home_passandplay_button)).check(matches(isDisplayed()));
        onView(withId(R.id.home_PassplayButton)).perform(ViewActions.click());

        //Asserts now on correct activity
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored){}
        assertEquals(game_passandplay.class.getSimpleName(), getCurrentActivity().getClass().getSimpleName());
    }

    /**
     * Tests playing starting as white
     * <br>
     * Makes a move and verifies board state, waits for AI to make move, then verifies AI in fact made move
     */
    @Test
    public void makeMoves() {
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


        //Makes move with White piece
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*1.5), (int) (squareSize[0]*7.5)));
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*2.5), (int) (squareSize[0]*5.5)));

        //Asserts FEN string as expected after making move
        assertEquals("rnbqkbnr/pppppppp/8/8/8/2N5/PPPPPPPP/R1BQKBNR b kqKQ - 1 0", board.toFEN());


        //Makes move with Black piece
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*4.5), (int) (squareSize[0]*1.5)));
        onView(withId(R.id.game_boardImage)).perform(relativeClick((int) (squareSize[0]*4.5), (int) (squareSize[0]*3.5)));

        //Asserts FEN string as expected after making move
        assertEquals("rnbqkbnr/pppp1ppp/8/4p3/8/2N5/PPPPPPPP/R1BQKBNR w kqKQ 4:5 0 1", board.toFEN());

    }

}