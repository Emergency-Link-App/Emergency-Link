
package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.doesNotExist;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.anything;

import androidx.test.espresso.Espresso;
import androidx.test.espresso.PerformException;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.NoMatchingViewException;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.LoginActivity;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

/**
 * User story:
 *  As a dispatcher, I want to be able to create an incident, so I can keep track of calls that I have received.
 *  As an emergency responder, I want to view all reported incidents in a simple list, so that I can quickly review and monitor ongoing emergencies.
 *  As a first responder, I want to update the status of my assigned emergency, so that dispatchers know the current progress of the response.
 *  As a dispatcher, I want to update the information of an active incident, so that responders have the most accurate information available.
 *  As a user I would like to be able to delete incidents that were made in error.
 *
 * Acceptance Criteria:
 * - Dispatchers can view reported incidents.
 * - Dispatchers can create incidents and view them in the Queue.
 * - Users can filter and sort incidents.
 * - Dispatchers can view and update existing incidents.
 * - Users can delete incidents after confirming their password.
 * - Incidents created during testing are removed after each test.
 */

@RunWith(AndroidJUnit4.class)
public class IncidentManagementUiTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    private static final String INCIDENT_TITLE = "Incident To Edit";

    private final List<String> createdIncidentTitles = new ArrayList<>();

    @Before
    public void setUp() {
        // Log in using the seeded dispatcher account.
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

    @After
    public void cleanUpCreatedIncidents() {

        if (createdIncidentTitles.isEmpty()) {
            return;
        }

        // Make sure the Queue page is open.
        openQueueForCleanup();

        // Delete every incident created during this test.
        for (String title : createdIncidentTitles) {

            try {
                // Find and open the incident in the Queue.
                onView(withId(R.id.recyclerViewQueue))
                        .perform(RecyclerViewActions.scrollTo(
                                hasDescendant(withText(title))
                        ));

                onView(withId(R.id.recyclerViewQueue))
                        .perform(RecyclerViewActions.actionOnItem(
                                hasDescendant(withText(title)),
                                click()
                        ));

            } catch (PerformException e) {
                // The incident may already have been deleted by the test.
                continue;
            }

            // Open the delete confirmation dialog.
            onView(withId(R.id.btnDeleteIncident))
                    .perform(click());

            // Enter the dispatcher password.
            onView(withHint("Password"))
                    .inRoot(isDialog())
                    .perform(replaceText("test"), closeSoftKeyboard());

            // Confirm deletion.
            onView(withText("Delete"))
                    .inRoot(isDialog())
                    .perform(click());
        }

        createdIncidentTitles.clear();
    }

    private void openQueueForCleanup() {

        // Check whether the Queue is already open.
        if (isQueueDisplayed()) {
            return;
        }

        // Return to the previous page if necessary.
        Espresso.pressBack();

        if (isQueueDisplayed()) {
            return;
        }

        // Open the Queue from the Incidents page.
        onView(withId(R.id.btnViewQueue))
                .perform(click());
    }

    private boolean isQueueDisplayed() {
        try {
            onView(withId(R.id.recyclerViewQueue))
                    .check(matches(isDisplayed()));

            return true;

        } catch (NoMatchingViewException | AssertionError e) {
            return false;
        }
    }

    @Test
    public void testIncidentManagementPageDisplaysCorrectly() {
        onView(withText("Incidents"))
                .check(matches(isDisplayed()));

        onView(withId(R.id.btnCreateIncident))
                .check(matches(isDisplayed()));

        onView(withId(R.id.recyclerViewIncidents))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testFilterPanelCanBeOpened() {
        onView(withId(R.id.btnToggleFilters))
                .perform(click());

        onView(withId(R.id.spinnerFilterType))
                .check(matches(isDisplayed()));

        onView(withId(R.id.spinnerFilterStatus))
                .check(matches(isDisplayed()));

        onView(withId(R.id.spinnerFilterPriority))
                .check(matches(isDisplayed()));

        onView(withId(R.id.spinnerSort))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testFiltersCanBeReset() {
        onView(withId(R.id.btnToggleFilters))
                .perform(click());

        // Select Emergency Medical Team.
        onView(withId(R.id.spinnerFilterType))
                .perform(click());

        onData(anything())
                .inRoot(isPlatformPopup())
                .atPosition(1)
                .perform(click());

        // Select Low.
        onView(withId(R.id.spinnerFilterPriority))
                .perform(click());

        onData(anything())
                .inRoot(isPlatformPopup())
                .atPosition(1)
                .perform(click());

        // Select New.
        onView(withId(R.id.spinnerFilterStatus))
                .perform(click());

        onData(anything())
                .inRoot(isPlatformPopup())
                .atPosition(1)
                .perform(click());

        // Change sorting option.
        onView(withId(R.id.spinnerSort))
                .perform(click());

        onData(anything())
                .inRoot(isPlatformPopup())
                .atPosition(1)
                .perform(click());

        // Clear filters.
        onView(withId(R.id.btnClearFilters))
                .perform(click());

        // Verify that all filters returned to their defaults.
        onView(withId(R.id.spinnerFilterType))
                .check(matches(withSpinnerText("All Types")));

        onView(withId(R.id.spinnerFilterPriority))
                .check(matches(withSpinnerText("All Priorities")));

        onView(withId(R.id.spinnerFilterStatus))
                .check(matches(withSpinnerText("All Statuses")));

        onView(withId(R.id.spinnerSort))
                .check(matches(withSpinnerText("Status (New first)")));
    }

    @Test
    public void testCreateIncidentPageDisplaysCorrectly() {
        onView(withId(R.id.btnCreateIncident))
                .perform(click());

        onView(withId(R.id.editTextIncidentTitle))
                .check(matches(isDisplayed()));

        onView(withId(R.id.editTextIncidentLocation))
                .check(matches(isDisplayed()));

        onView(withId(R.id.editTextIncidentDescription))
                .check(matches(isDisplayed()));

        onView(withId(R.id.btnSelectUnits))
                .check(matches(isDisplayed()));

        onView(withId(R.id.btnSubmitIncident))
                .check(matches(withText("Create Incident")));
    }

    @Test
    public void testCancelIncidentCreation() {
        // Open the creation page.
        onView(withId(R.id.btnCreateIncident))
                .perform(click());

        // Cancel creation.
        onView(withId(R.id.btnIncidentBack))
                .perform(click());

        // Verify that we returned to the Incident List view.
        onView(withId(R.id.recyclerViewIncidents))
                .check(matches(isDisplayed()));

        onView(withId(R.id.btnCreateIncident))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testCreateIncident() {
        String titleForThisTest = INCIDENT_TITLE + " for create test";

        createIncident(titleForThisTest);

        // Open the Queue page.
        onView(withId(R.id.btnViewQueue))
                .perform(click());

        // Verify that the incident appears in the Queue.
        onView(withId(R.id.recyclerViewQueue))
                .perform(RecyclerViewActions.scrollTo(
                        hasDescendant(withText(titleForThisTest))
                ));

        onView(withText(titleForThisTest))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSelectingIncidentOpensEditForm() {
        String titleForThisTest = INCIDENT_TITLE + " for select test";

        createIncident(titleForThisTest);
        openIncident(titleForThisTest);

        // Verify that the edit form opened.
        onView(withId(R.id.btnSubmitIncident))
                .check(matches(withText("Save Changes")));

        onView(withId(R.id.btnDeleteIncident))
                .check(matches(isDisplayed()));

        // Verify that the existing incident information was loaded.
        onView(withId(R.id.editTextIncidentTitle))
                .check(matches(withText(titleForThisTest)));
    }

    @Test
    public void testEditIncident() {
        String titleForThisTest = INCIDENT_TITLE + " for edit test";
        String updatedTitle = "Updated UI Test Incident";

        createIncident(titleForThisTest);
        openIncident(titleForThisTest);

        // Change the incident title.
        onView(withId(R.id.editTextIncidentTitle))
                .perform(replaceText(updatedTitle));

        // Save the changes.
        onView(withId(R.id.btnSubmitIncident))
                .perform(click());

        // Update the title tracked by the cleanup method.
        createdIncidentTitles.remove(titleForThisTest);
        createdIncidentTitles.add(updatedTitle);

        // Verify the updated incident in the Queue.
        onView(withId(R.id.recyclerViewQueue))
                .perform(RecyclerViewActions.scrollTo(
                        hasDescendant(withText(updatedTitle))
                ));

        onView(withText(updatedTitle))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testDeleteIncident() {
        String titleForThisTest = INCIDENT_TITLE + " for delete test";

        createIncident(titleForThisTest);
        openIncident(titleForThisTest);

        // Open the delete confirmation dialog.
        onView(withId(R.id.btnDeleteIncident))
                .perform(click());

        // Verify the delete confirmation dialog is displayed.
        onView(withText("Confirm delete"))
                .inRoot(isDialog())
                .check(matches(isDisplayed()));

        // Verify the password field exists.
        onView(withHint("Password"))
                .inRoot(isDialog())
                .check(matches(isDisplayed()));

        // Enter the dispatcher password.
        onView(withHint("Password"))
                .inRoot(isDialog())
                .perform(replaceText("test"), closeSoftKeyboard());

        // Confirm deletion.
        onView(withText("Delete"))
                .inRoot(isDialog())
                .perform(click());

        // Verify that the incident no longer exists.
        onView(withText(titleForThisTest))
                .check(doesNotExist());
    }

    private void createIncident(String title) {

        // Track the incident so it can be deleted after the test.
        createdIncidentTitles.add(title);

        // Open the creation form.
        onView(withId(R.id.btnCreateIncident))
                .perform(click());

        // Select incident type.
        selectSpinnerItem(R.id.spinnerIncidentType, 1);

        // Enter incident information.
        onView(withId(R.id.editTextIncidentTitle))
                .perform(replaceText(title));

        onView(withId(R.id.editTextIncidentLocation))
                .perform(replaceText("123 Test Street"));

        onView(withId(R.id.editTextIncidentDescription))
                .perform(replaceText("Incident created during UI testing"),
                        closeSoftKeyboard());

        // Select status and priority.
        selectSpinnerItem(R.id.spinnerIncidentStatus, 1);
        selectSpinnerItem(R.id.spinnerIncidentPriority, 1);

        // Do not select any units.
        // The incident will remain unassigned and appear in the Queue.

        // Submit the incident.
        onView(withId(R.id.btnSubmitIncident))
                .perform(click());
    }

    private void openIncident(String title) {

        // Open the Queue page.
        onView(withId(R.id.btnViewQueue))
                .perform(click());

        // Open the incident from the Queue.
        onView(withId(R.id.recyclerViewQueue))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText(title)),
                        click()
                ));
    }

    private void selectSpinnerItem(int spinnerId, int position) {
        // Open the requested spinner.
        onView(withId(spinnerId))
                .perform(click());

        // Select an item from its popup window.
        onData(anything())
                .inRoot(isPlatformPopup())
                .atPosition(position)
                .perform(click());
    }
}
