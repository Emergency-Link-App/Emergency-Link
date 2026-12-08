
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

import android.app.Activity;

import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.example.emergencylink.R;
import com.example.emergencylink.presentation.view.IncidentCreationActivity;
import com.example.emergencylink.presentation.view.LoginActivity;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collection;
import java.util.concurrent.atomic.AtomicBoolean;

@RunWith(AndroidJUnit4.class)
public class IncidentManagementUiTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule =
            new ActivityScenarioRule<>(LoginActivity.class);

    private static final String INCIDENT_TITLE = "Incident To Edit";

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

        // Select Lowest first.
        onView(withId(R.id.spinnerSort))
                .perform(click());

        onData(anything())
                .inRoot(isPlatformPopup())
                .atPosition(1)
                .perform(click());

        // Clear filters.
        onView(withId(R.id.btnClearFilters))
                .perform(click());

        // Verify that the filters returned to their default values.
        onView(withId(R.id.spinnerFilterType))
                .check(matches(withSpinnerText("All Types")));

        onView(withId(R.id.spinnerFilterPriority))
                .check(matches(withSpinnerText("All Priorities")));

        onView(withId(R.id.spinnerFilterStatus))
                .check(matches(withSpinnerText("All Statuses")));

        onView(withId(R.id.spinnerSort))
                .check(matches(withSpinnerText("Priority (Highest first)")));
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

        // Verify that we returned to MainActivity.
        onView(withId(R.id.btnDashboardIncidents))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testCreateIncident() {
        String titleForThisTest = INCIDENT_TITLE + " for create test";
        boolean unitSelected = createIncident(titleForThisTest);

        if (!unitSelected) {
            onView(withId(R.id.btnViewQueue))
                    .perform(click());

            // Verify that the incident appears in the Queue.
            onView(withId(R.id.recyclerViewQueue))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(titleForThisTest))
                    ));
        } else {
            // Verify that the incident appears in the normal Incidents list.
            onView(withId(R.id.recyclerViewIncidents))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(titleForThisTest))
                    ));
        }

        // Verify that the created incident is displayed.
        onView(withText(titleForThisTest))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testSelectingIncidentOpensEditForm() {
        String titleForThisTest = INCIDENT_TITLE + " for select test";
        boolean unitSelected = createIncident(titleForThisTest);

        openIncident(titleForThisTest, unitSelected);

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

        boolean unitSelected = createIncident(titleForThisTest);

        openIncident(titleForThisTest, unitSelected);

        // Change the incident title.
        onView(withId(R.id.editTextIncidentTitle))
                .perform(replaceText(updatedTitle));

        // Save the changes.
        onView(withId(R.id.btnSubmitIncident))
                .perform(click());

        if (!unitSelected) {
            // Verify the updated incident in the Queue.
            onView(withId(R.id.recyclerViewQueue))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(updatedTitle))
                    ));
        } else {
            // Verify the updated incident in the normal Incidents list.
            onView(withId(R.id.recyclerViewIncidents))
                    .perform(RecyclerViewActions.scrollTo(
                            hasDescendant(withText(updatedTitle))
                    ));
        }

        onView(withText(updatedTitle))
                .check(matches(isDisplayed()));
    }

    @Test
    public void testDeleteIncident() {
        String titleForThisTest = INCIDENT_TITLE + " for delete test";

        boolean unitSelected = createIncident(titleForThisTest);

        openIncident(titleForThisTest, unitSelected);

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

    private boolean createIncident(String title) {
        boolean unitSelected = false;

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

        // Select a unit if one is available.
        if (hasAvailableUnits()) {
            onView(withId(R.id.btnSelectUnits))
                    .perform(click());

            onData(anything())
                    .inRoot(isDialog())
                    .atPosition(0)
                    .perform(click());

            onView(withId(android.R.id.button1))
                    .inRoot(isDialog())
                    .perform(click());

            unitSelected = true;
        }

        // Submit the incident.
        onView(withId(R.id.btnSubmitIncident))
                .perform(click());

        return unitSelected;
    }

    private void openIncident(String title, boolean unitSelected) {
        if (!unitSelected) {
            // Open the Queue page.
            onView(withId(R.id.btnViewQueue))
                    .perform(click());

            // Open the incident from the Queue.
            onView(withId(R.id.recyclerViewQueue))
                    .perform(RecyclerViewActions.actionOnItem(
                            hasDescendant(withText(title)),
                            click()
                    ));
        } else {
            // Open the incident from the normal Incidents list.
            onView(withId(R.id.recyclerViewIncidents))
                    .perform(RecyclerViewActions.actionOnItem(
                            hasDescendant(withText(title)),
                            click()
                    ));
        }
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

    private boolean hasAvailableUnits() {
        AtomicBoolean result = new AtomicBoolean(false);

        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Collection<Activity> activities =
                    ActivityLifecycleMonitorRegistry.getInstance()
                            .getActivitiesInStage(Stage.RESUMED);

            for (Activity activity : activities) {
                if (activity instanceof IncidentCreationActivity) {
                    result.set(
                            ((IncidentCreationActivity) activity).hasAvailableUnits()
                    );
                }
            }
        });

        return result.get();
    }
}
