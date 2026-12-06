package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.LoginActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * User story:
 *  As a manager, I want to make sure only my employees have access to critical parts of my system,
 *  in order to protect essential functionalities.
 */
@RunWith(AndroidJUnit4.class)
public class LoginAcceptanceTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> rule = new ActivityScenarioRule<>(LoginActivity.class);

    private void login(String username, String password) {
        onView(withId(R.id.login_username_field)).perform(typeText(username));
        onView(withId(R.id.login_password_field)).perform(typeText(password));
        closeSoftKeyboard();
        onView(withId(R.id.login_confirm_button)).perform(click());
    }

    @Test
    public void userCanLogin() {
        // seeded dispatcher account (see UserDataSeeder)
        login("dispatch", "test");

        // dispatcher is routed to the main dashboard
        onView(withId(R.id.btnDashboardIncidents)).check(matches(isDisplayed()));
    }

    @Test
    public void invalidCredentialsAreRejected() {
        login("dispatch", "wrongPassword");

        // user stays on the login page and sees an error
        onView(withId(R.id.login_error_msg)).check(matches(isDisplayed()));
        onView(withId(R.id.login_confirm_button)).check(matches(isDisplayed()));
    }
}
