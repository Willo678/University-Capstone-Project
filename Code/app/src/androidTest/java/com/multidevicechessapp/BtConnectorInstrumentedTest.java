package com.multidevicechessapp;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasChildCount;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withClassName;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.util.Log;

import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.rule.GrantPermissionRule;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import com.multidevicechessapp.game.multiplayerConnector.*;
import com.multidevicechessapp.util.SettingsWheelView;

import junit.framework.AssertionFailedError;

import static com.multidevicechessapp.UITestHelpers.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * Instrumented test, which will execute on an Android device.
 * <br>
 * Tests Bluetooth connection page
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class BtConnectorInstrumentedTest {

    @Rule
    public ActivityScenarioRule<MainActivity> ActivityRule = new ActivityScenarioRule<>(MainActivity.class);

    @Rule
    public GrantPermissionRule permissionRule = GrantPermissionRule.grant(Manifest.permission.BLUETOOTH_SCAN,
            Manifest.permission.BLUETOOTH_ADVERTISE,
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_ADMIN,
            Manifest.permission.BLUETOOTH_ADVERTISE);

    /**
     * Enters Bluetooth connection activity and accepts permission requests
     */
    @Before
    public void enterActivity() throws InterruptedException {
        ActivityRule.getScenario().onActivity(
                activity -> activity.getApplication().registerActivityLifecycleCallbacks(ActivityCallback())
        );

        //Gets multiplayer button and presses it
        onView(withText(R.string.home_multiplayer_button)).check(matches(isDisplayed()));
        onView(withId(R.id.home_MultiplayerButton)).perform(ViewActions.click());

        acceptPermissionDialogue();

        //Waits for permission dialogue to disappear
        UiDevice device = UiDevice.getInstance(getInstrumentation());
        UiObject bluetoothDialogue = device.findObject(new UiSelector().textContains("Turning "));
        while (bluetoothDialogue.exists()) {Thread.sleep(1000); Log.e("Text", "Waiting");}
        Thread.sleep(2000);

        //Asserts now on correct activity
        assertEquals(bluetoothConnectionActivity.class.getSimpleName(), getCurrentActivity().getClass().getSimpleName());


    }

    /** Tests that every view on the Bluetooth connection page displays correctly*/
    @Test
    public void layoutTest() {
        //Check title
        onView(withText(R.string.btConn_Title)).check(matches(isDisplayed()));

        //Check button holder has correct number of children
        onView(withId(R.id.btConnButtonLayout)).check(matches(isDisplayed()));
        onView(withId(R.id.btConnButtonLayout)).check(matches(hasChildCount(2)));

        //Check each button has correct name
        onView(withId(R.id.btConnHostButton)).check(matches(withText(R.string.btConn_hostButton)));
        onView(withId(R.id.btConnJoinButton)).check(matches(withText(R.string.btConn_joinButton)));

        //Verifies loading display hidden
        try {
            onView(withId(R.id.btConnLoadingDisplay)).check(matches(isDisplayed()));
            throw new RuntimeException("btConnLoadingDisplay should not be displayed");
        } catch (AssertionFailedError ignored) {}


        //Check settings button displayed
        onView(withClassName(containsString(SettingsWheelView.class.getSimpleName()))).check(matches(isDisplayed()));
    }

    /** Tests pressing the button required for hosting; loading display visible, hosting connection thread started*/
    @Test
    public void selectHostTest() {
        //Clicks host button
        onView(withText(R.string.btConn_hostButton)).perform(ViewActions.click());

        //Checks loading display visible
        onView(withId(R.id.btConnLoadingDisplay)).check(matches(isDisplayed()));

        Thread thread = getClassField(getCurrentActivity(), "thread");
        assertTrue(thread instanceof HostBluetoothThread);
    }


    /** Tests pressing the button required for joining a match; loading display visible, searching connection thread started*/
    @Test
    public void selectJoinTest() throws UiObjectNotFoundException, InterruptedException {

        //Clicks search button
        onView(withId(R.id.btConnJoinButton)).perform(ViewActions.click());

        //Check Bluetooth dialogue shows up
        Thread.sleep(2000);
        UiDevice device = UiDevice.getInstance(getInstrumentation());
        UiObject bluetoothDialogue = device.findObject(new UiSelector().textContains("Allow"));
        if (!bluetoothDialogue.exists()) {throw new RuntimeException("Bluetooth Dialogue could not be found");}

        //Check loading display disappears on cancel
        bluetoothDialogue.click();
        try {
            onView(withId(R.id.btConnLoadingDisplay)).check(matches(isDisplayed()));
            throw new RuntimeException("btConnLoadingDisplay should not be displayed");
        } catch (AssertionFailedError ignored) {}
    }
}
