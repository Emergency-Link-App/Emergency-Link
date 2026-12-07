package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.MainActivity;

import org.junit.Rule;
import org.junit.Test;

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
}
