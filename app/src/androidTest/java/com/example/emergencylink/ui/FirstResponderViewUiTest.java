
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
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.assertion.ViewAssertions.matches;

@RunWith(AndroidJUnit4.class)
public class FirstResponderViewUiTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    @Before
    public void setUp() {
        onView(withId(R.id.login_username_field))
                .perform(typeText("LSMITH"));

        onView(withId(R.id.login_password_field))
                .perform(typeText("test"));

        onView(withId(R.id.login_confirm_button))
                .perform(click());
    }

    @Test
    public void testFirstResponderViewOpens() {
        onView(withId(R.id.firstResponderRoot))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testIncidentListIsDisplayed() {
        onView(withId(R.id.fr_list))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testProfileButtonIsDisplayed() {
        onView(withId(R.id.frl_profile))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testRefreshButtonIsDisplayed() {
        onView(withId(R.id.frl_refresh))
                .check(matches(isDisplayed()));
    }
}
