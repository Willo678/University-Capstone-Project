package com.multidevicechessapp;

import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.content.Context;

import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.*;

import static com.multidevicechessapp.UITestHelpers.*;
import com.multidevicechessapp.util.SettingsWheelView;

/**
 * Instrumented test, which will execute on an Android device.
 * <br>
 * Tests MainActivity and Settings functionality
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class MainActivityInstrumentedTest {

    @Rule
    public ActivityScenarioRule<MainActivity> MainActivityRule = new ActivityScenarioRule<>(MainActivity.class);

    /** Tests that every view on the homepage displays correctly*/
    @Test
    public void layoutTest() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.multidevicechessapp", appContext.getPackageName());

        //Check title and logo displayed
        onView(withText(R.string.home_app_title)).check(matches(isDisplayed()));
        onView(withId(R.id.home_logo)).check(matches(isDisplayed()));

        //Check main button holder has correct number of children
        onView(withId(R.id.home_button_holder)).check(matches(isDisplayed()));
        onView(withId(R.id.home_button_holder)).check(matches(hasChildCount(3)));

        //Check each button has correct name
        onView(withId(R.id.home_SinglePlayerButton)).check(matches(withText(R.string.home_singleplayer_button)));
        onView(withId(R.id.home_PassplayButton)).check(matches(withText(R.string.home_passandplay_button)));
        onView(withId(R.id.home_MultiplayerButton)).check(matches(withText(R.string.home_multiplayer_button)));

        //Check settings button displayed
        onView(withClassName(containsString(SettingsWheelView.class.getSimpleName()))).check(matches(isDisplayed()));
    }

    /** Tests settings functionality - changes colour and verifies effect*/
    @Test
    public void testSettings() {
        //Get settings wheel view and click on it
        onView(withClassName(containsString(SettingsWheelView.class.getSimpleName()))).perform(ViewActions.click());
        onView(withText(R.string.settings_title)).check(matches(isDisplayed()));

        //Sets theme
        onView(withText(R.string.options_theme)).perform(ViewActions.click());
        onView(withText(R.string.theme_name_green)).perform(ViewActions.click());

        //Returns to main menu
        onView(withId(R.id.settings_exitButton)).perform(ViewActions.click());

        //Checks background updated
        onView(withId(R.id.homePage)).check(matches(viewBackgroundIsColour(Integer.parseInt("DCEDC8", 16))));
    }
}