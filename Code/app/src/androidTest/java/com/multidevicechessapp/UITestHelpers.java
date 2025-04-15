package com.multidevicechessapp;


import static androidx.test.platform.app.InstrumentationRegistry.getInstrumentation;

import android.app.Activity;
import android.app.Application;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.GeneralClickAction;
import androidx.test.espresso.action.Press;
import androidx.test.espresso.action.Tap;
import androidx.test.espresso.matcher.BoundedMatcher;
import androidx.test.internal.util.Checks;
import androidx.test.uiautomator.UiDevice;
import androidx.test.uiautomator.UiObject;
import androidx.test.uiautomator.UiObjectNotFoundException;
import androidx.test.uiautomator.UiSelector;

import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.UnaryOperator;

/** Static class containing various helper methods used for instrumented tests*/
public class UITestHelpers {

    private UITestHelpers(){}

    /**
     * Performs a click on a given view, offset from the top left by a given number of pixels
     * @param x X-Offset
     * @param y Y-Offset
     * @return A {@link ViewAction} which can be used to perform the click at target location
     */
    public static ViewAction relativeClick(final int x, final int y) {
        return new GeneralClickAction(Tap.SINGLE, view -> {

            final int[] screenPos = new int[2];
            view.getLocationOnScreen(screenPos);

            return new float[]{screenPos[0]+x, screenPos[1]+y};
        }, Press.FINGER, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
    }

    /**
     * Performs a unary function upon a given Espresso ViewInteraction
     * @param operator {@link UnaryOperator<View> Unary Operator}, takes a View class as parameter
     * @return A {@link ViewAction} which executes the given unary operator upon a View
     */
    public static ViewAction executeWithView(UnaryOperator<View> operator) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {return new BaseMatcher<View>() {
                @Override
                public boolean matches(Object item) {
                    return (item instanceof View);
                }
                @Override
                public void describeTo(Description description) {}
            };}

            @Override
            public String getDescription() {return "";}

            @Override
            public void perform(UiController uiController, View view) {
                operator.apply(view);
            }
        };
    }

    /**
     * Checks whether a view has a given background colour
     * @param colour Integer background colour of the view
     * @return {@link Matcher<View>} that checks the background colour of the view
     */
    public static Matcher<View> viewBackgroundIsColour(int colour) {
        Checks.checkNotNull(colour);

        return new BoundedMatcher<View, View>(View.class) {
            String expected;
            String actual;

            @Override
            protected boolean matchesSafely(View item) {
                expected = String.format("#%06X", (0xFFFFFF & colour));
                actual = String.format("#%06X", (0xFFFFFF & ((ColorDrawable) item.getBackground()).getColor()));
                return (actual.equals(expected));
            }

            @Override
            public void describeTo(Description description) {
                description.appendText(expected);
                description.appendText("\t"+"Actual: "+actual);

            }
        };
    }

    /** Stores current activity within array - updated by {@link #ActivityCallback}*/
    private static final Activity[] currentActivity = new Activity[1];

    /**
     * A workaround, as Espresso doesn't provide utilities for getting the current activity on screen.
     * <br>
     * Provides a callback which can be attached to the application and updates the current activity tracker.
     * @return Activity lifecycle callback which can be attached to an application and updates {@link #currentActivity} with the current activity
     */
    public static Application.ActivityLifecycleCallbacks ActivityCallback() {
        return new Application.ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                UITestHelpers.currentActivity[0] = activity;
            }
            @Override
            public void onActivityPaused(@NonNull Activity activity) {
            }
            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }
            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }
            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
            }
        };
    }

    /**
     * Returns the current {@link Activity}
     * <br>
     * Note that {@link #ActivityCallback} must be attached to the application first in order for this to work
     * @return Current Activity
     */
    public static Activity getCurrentActivity() {return currentActivity[0];}


    /**
     * Helper method, gets the value stored within a field of a given class instance via Reflection.
     * <br>
     * Checks all fields, including those inherited or private.
     * @param instance Instance of the class to get the value of given field
     * @param fieldName Name of field to be returned
     * @return Object of type and value of given field, if present
     */
    public static <resultClass> resultClass getClassField(Object instance, String fieldName) {

        Class<?> clazz = instance.getClass();
        while (clazz!=null) {
            Field[] fields = clazz.getDeclaredFields();
            Optional<Field> f = Arrays.stream(fields).filter(x-> x.getName().equals(fieldName)).findFirst();
            if (f.isPresent()) {
                try {
                    f.get().setAccessible(true);
                    resultClass out;
                    try {
                        out = ((resultClass) f.get().get(instance));
                    } catch (ClassCastException e) {
                        throw new RuntimeException("Error: Successfully found class field of given name, could not be cast to expected type");
                    }
                    return out;
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
            clazz = clazz.getSuperclass();
        }
        throw new RuntimeException("Error: could not find field '"+fieldName+"' within '"+instance.getClass().getName()+"' or any superclass");
    }


    /** Accepts any permission dialogue on screen*/
    public static void acceptPermissionDialogue() {
        UiDevice device = UiDevice.getInstance(getInstrumentation());
        UiObject allowPermissions = device.findObject(new UiSelector().text("Allow"));
        if (allowPermissions.exists()) {
            try {
                allowPermissions.click();
            } catch (UiObjectNotFoundException e) {
                throw new RuntimeException(e);
            }
        }
    }

}
