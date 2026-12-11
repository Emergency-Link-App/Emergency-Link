package com.example.emergencylink.ui;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.LoginActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility;

@RunWith(AndroidJUnit4.class)
public class MapUiTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setUp() {

        // Log in as dispatcher.
        onView(withId(R.id.login_username_field))
                .perform(replaceText("dispatch"));

        onView(withId(R.id.login_password_field))
                .perform(replaceText("test"));

        onView(withId(R.id.login_confirm_button))
                .perform(click());

        // Open Incident Management.
        onView(withId(R.id.btnDashboardIncidents))
                .perform(click());
    }

    @Test
    public void testViewMapOpensMapScreen() {

        onView(withId(R.id.btnViewMap))
                .perform(click());

        onView(withId(R.id.mapRoot))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testMapIncidentDetailsInitiallyHidden() {

        onView(withId(R.id.btnViewMap))
                .perform(click());

        onView(withId(R.id.mapIncidentContainer))
                .check(matches(withEffectiveVisibility(Visibility.GONE)));
    }
}
