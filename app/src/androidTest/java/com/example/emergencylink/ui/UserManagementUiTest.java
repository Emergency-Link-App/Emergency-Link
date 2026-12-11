
package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasToString;
import static org.hamcrest.Matchers.not;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.MainActivity;

import org.junit.Rule;
import org.junit.Test;

/**
 * User story:
 *  As a manager I want to be able to see the users username in the User List.
 *
 * Acceptance Criteria:
 *
 * - Managers can view the list of users and their usernames.
 * - Users can be filtered by user type.
 * - Users can be filtered by status.
 * - Users can be filtered by incident type.
 * - All filters can be reset to their default values.
 */
public class UserManagementUiTest {

    @Rule
    public ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void testUserManagementPageDisplaysCorrectly() {

        // Navigate to the Users page.
        onView(withId(R.id.btnDashboardUsers))
                .perform(click());

        // Verify the user management page is displayed.
        onView(withId(R.id.recyclerViewResponders))
                .check(matches(isDisplayed()));

        // Verify all three user filters are displayed.
        onView(withId(R.id.spinnerUserTypeFilter))
                .check(matches(isDisplayed()));

        onView(withId(R.id.spinnerStatusFilter))
                .check(matches(isDisplayed()));

        onView(withId(R.id.spinnerIncidentTypeFilter))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testUserTypeFilterSelectsFirstResponder() {

        onView(withId(R.id.btnDashboardUsers))
                .perform(click());

        // Open the user type filter.
        onView(withId(R.id.spinnerUserTypeFilter))
                .perform(click());

        // Select First Responder.
        onData(hasToString("First Responder"))
                .perform(click());

        // Verify the selected filter.
        onView(withId(R.id.spinnerUserTypeFilter))
                .check(matches(withSpinnerText("First Responder")));

        // Verify the user list remains displayed.
        onView(withId(R.id.recyclerViewResponders))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testStatusFilterWorks() {

        onView(withId(R.id.btnDashboardUsers))
                .perform(click());

        // Open the status filter.
        onView(withId(R.id.spinnerStatusFilter))
                .perform(click());

        // Select the second status option.
        onData(anything())
                .atPosition(1)
                .perform(click());

        // Verify the selected filter.
        onView(withId(R.id.spinnerStatusFilter))
                .check(matches(withSpinnerText(
                        not(equalTo("All")))));

        // Verify the user list remains displayed.
        onView(withId(R.id.recyclerViewResponders))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testIncidentTypeFilterWorks() {

        onView(withId(R.id.btnDashboardUsers))
                .perform(click());

        // Open the incident type filter.
        onView(withId(R.id.spinnerIncidentTypeFilter))
                .perform(click());

        // Select the second incident type option.
        onData(anything())
                .atPosition(1)
                .perform(click());

        // Verify the selected filter.
        onView(withId(R.id.spinnerIncidentTypeFilter))
                .check(matches(withSpinnerText(
                        not(equalTo("All")))));

        // Verify the user list remains displayed.
        onView(withId(R.id.recyclerViewResponders))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testAllFiltersCanBeReset() {

        onView(withId(R.id.btnDashboardUsers))
                .perform(click());

        // Select a user type.
        onView(withId(R.id.spinnerUserTypeFilter))
                .perform(click());

        onData(anything())
                .atPosition(1)
                .perform(click());

        // Reset user type to All.
        onView(withId(R.id.spinnerUserTypeFilter))
                .perform(click());

        onData(equalTo("All"))
                .perform(click());

        // Verify the filter has been reset.
        onView(withId(R.id.spinnerUserTypeFilter))
                .check(matches(withSpinnerText("All")));

        // Verify the user list remains displayed.
        onView(withId(R.id.recyclerViewResponders))
                .check(matches(isDisplayed()));
    }
}
