package com.multidevicechessapp;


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

import org.hamcrest.BaseMatcher;
import org.hamcrest.Description;
import org.hamcrest.Matcher;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.UnaryOperator;

public class TestHelpers {

    private TestHelpers(){}

    /** */
    public static ViewAction relativeClick(final int x, final int y) {
        return new GeneralClickAction(Tap.SINGLE, view -> {

            final int[] screenPos = new int[2];
            view.getLocationOnScreen(screenPos);

            return new float[]{screenPos[0]+x, screenPos[1]+y};
        }, Press.FINGER, InputDevice.SOURCE_MOUSE, MotionEvent.BUTTON_PRIMARY);
    }

    public static ViewAction executeWithView(UnaryOperator<View> operator) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {return new BaseMatcher<View>() {
                @Override
                public boolean matches(Object item) {
                    return true;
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

    private static final Activity[] activity = new Activity[1];
    public static Application.ActivityLifecycleCallbacks ActivityCallback() {
        return new Application.ActivityLifecycleCallbacks() {

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}
            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }
            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                TestHelpers.activity[0] = activity;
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

    public static Activity getCurrentActivity() {return activity[0];}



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




}
