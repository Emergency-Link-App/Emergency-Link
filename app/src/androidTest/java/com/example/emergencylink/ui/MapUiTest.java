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


/**
 * User story:
 * As a Dispatcher, I want to view incidents on a map so I can see what is going on in an area.
 *
 *  Acceptance Criteria:
 *    1. When a dispatcher successfully logs in, they are brought to the Main Menu.
 *    2. When the dispatcher opens Incident Management and selects View Map, the Map screen is displayed.
 *    3. When an incident marker is selected, the incident details are displayed.
 *    4. When no incident is selected, the incident details panel remains hidden.
 */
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
