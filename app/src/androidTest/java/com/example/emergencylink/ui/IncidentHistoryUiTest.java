package com.example.emergencylink.ui;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.clearText;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import android.os.SystemClock;
import android.view.View;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.espresso.contrib.RecyclerViewActions;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.emergencylink.EmergencyLink;
import com.example.emergencylink.R;
import com.example.emergencylink.business.services.DispatchService;
import com.example.emergencylink.business.services.IncidentService;
import com.example.emergencylink.objects.Incident;
import com.example.emergencylink.objects.SessionToken;
import com.example.emergencylink.objects.User;
import com.example.emergencylink.objects.UserType;
import com.example.emergencylink.presentation.view.MainActivity;

import org.hamcrest.Matcher;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

/**
 * Story: As a Manager I want the changes made to incidents to be tracked so that I can
 * review incidents and see what happened.
 * <p>
 * Acceptance Criteria:
 *    - Editing an incident from the incident list saves the change.
 *    - From the main menu users can open the History screen and show an incident's history.
 *    - The history lists the edit, with who made it and what changed (old value to new value).
 */
@RunWith(AndroidJUnit4.class)
public class IncidentHistoryUiTest {

    // Seeded by IncidentDataSeeder into the real SQLite database.
    private static final String ORIGINAL_TITLE = "Fire at Home";
    private static final String EDITED_TITLE = "Fire at Home Edited";

    @Rule
    public ActivityScenarioRule<MainActivity> rule = new ActivityScenarioRule<>(MainActivity.class);

    /**
     * Signs in the first dispatcher. The test starts at MainActivity without going through the
     * login screen, and saving an incident needs a session token to record who made the edit.
     */
    @Before
    public void signIn() {
        EmergencyLink app = ApplicationProvider.getApplicationContext();
        List<User> dispatchers = app.getUserService().findUsers(UserType.Dispatcher, null, null);
        User u = dispatchers.get(0);
        app.setSessionToken(new SessionToken(u.getId(), u.getUserName(),
                u.getFirstName(), u.getLastName(), u.getUserType()));
    }

    @Test
    public void testEditIsRecordedInIncidentHistory() {
        // Stage 0: find the seeded incident's real id (the database assigns it).
        String incidentId = findIncidentId(ORIGINAL_TITLE);

        // Stage 1: open the seeded incident from the queue.
        // Seeded incidents have no unit assigned, so the incident list hides them; they show on the queue.
        onView(withId(R.id.btnDashboardIncidents)).perform(click());
        onView(withId(R.id.btnViewQueue)).perform(click());
        onView(withId(R.id.recyclerViewQueue))
                .perform(RecyclerViewActions.actionOnItem(
                        hasDescendant(withText(ORIGINAL_TITLE)),
                        click()
                ));

        // Stage 2: the incident form opens in edit mode, pre-filled with the incident.
        onView(withId(R.id.btnDeleteIncident)).check(matches(isDisplayed()));
        onView(withId(R.id.editTextIncidentTitle)).check(matches(withText(ORIGINAL_TITLE)));

        // Stage 3: rename the incident and save.
        onView(withId(R.id.editTextIncidentTitle))
                .perform(click(), clearText(), typeText(EDITED_TITLE));
        closeSoftKeyboard();
        onView(withId(R.id.btnSubmitIncident)).perform(click());

        // Stage 4: go back to the main menu (however many screens that takes) and open History.
        goBackToMainMenu();
        onView(withId(R.id.btnDashboardHistory)).perform(click());

        // Stage 5: show the history of the edited incident.
        onView(withId(R.id.incidentIdInput)).perform(replaceText(incidentId));
        closeSoftKeyboard();
        onView(withId(R.id.btnShowHistory)).perform(click());
        onView(withId(R.id.textNoHistory)).check(matches(not(isDisplayed())));

        // Stage 6: the edit is listed with its action, the user, and the old and new title.
        // scrollTo fails the test if no history row matches all three.
        onView(withId(R.id.recyclerHistoryViewItems))
                .perform(RecyclerViewActions.scrollTo(allOf(
                        hasDescendant(withText(containsString("Action: EDIT"))),
                        hasDescendant(withText(containsString("User: "))),
                        hasDescendant(withText(containsString(
                                "Title changed: From {" + ORIGINAL_TITLE + "} To {" + EDITED_TITLE + "}")))
                )));
    }

    /** Presses back until the main menu is showing (at most 4 times). */
    private void goBackToMainMenu() {
        for (int i = 0; i < 4; i++) {
            try {
                onView(withId(R.id.btnDashboardHistory)).check(matches(isDisplayed()));
                return;
            } catch (AssertionError | NoMatchingViewException e) {
                pressBack();
            }
        }
    }

    /**
     * Restores the seeded incident's title so the persistent database is unchanged for later runs.
     * It goes through DispatchService, so the restore is recorded in history too, which doesn't
     * affect the test. The EDIT entry from the test itself stays in the history table.
     */
    @After
    public void restoreIncidentTitle() {
        EmergencyLink app = ApplicationProvider.getApplicationContext();
        IncidentService incidentService = app.getIncidentService();
        DispatchService dispatchService = app.getDispatchService();

        for (Incident incident : incidentService.getAll()) {
            if (EDITED_TITLE.equals(incident.getTitle())) {
                incident.setTitle(ORIGINAL_TITLE);
                dispatchService.updateIncident(incident, app.getSessionToken());
            }
        }
    }

    /** Looks up the incident's real id, since the database assigns it. */
    private String findIncidentId(String title) {
        EmergencyLink app = ApplicationProvider.getApplicationContext();
        for (Incident incident : app.getIncidentService().getAll()) {
            if (title.equals(incident.getTitle())) {
                return String.valueOf(incident.getId());
            }
        }
        throw new AssertionError("Seeded incident not found: " + title);
    }
}