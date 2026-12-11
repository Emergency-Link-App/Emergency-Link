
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

/**
 * Story: As a First responder, I want to see information related to current incidents assigned to me, so I'm informed on what to expect before arriving on scene
 *
 * Acceptance Criteria:
 *   1. Successful first responder login: A first responder can log in using valid credentials and access the First Responder screen.
 *   2. First Responder screen opens: After login, the First Responder screen is displayed.
 *   3. Incident list is displayed: The screen displays the incident list assigned to the logged-in first responder.
 *   4. Profile button is displayed: The first responder can access the profile option.
 *   5. Refresh button is displayed: The first responder can access the refresh option to reload their incident list.
 */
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

    // Tests that the First Responder screen opens successfully after login.
    @Test
    public void testFirstResponderViewOpens() {
        onView(withId(R.id.firstResponderRoot))
                .check(matches(isDisplayed()));
    }

    // Tests that the incident list is displayed on the First Responder screen.
    @Test
    public void testIncidentListIsDisplayed() {
        onView(withId(R.id.fr_list))
                .check(matches(isDisplayed()));
    }

    // Tests that the profile button is displayed.
    @Test
    public void testProfileButtonIsDisplayed() {
        onView(withId(R.id.frl_profile))
                .check(matches(isDisplayed()));
    }

    // Tests that the refresh button is displayed.
    @Test
    public void testRefreshButtonIsDisplayed() {
        onView(withId(R.id.frl_refresh))
                .check(matches(isDisplayed()));
    }
}
