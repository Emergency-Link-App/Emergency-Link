# Emergency Link

# Dependencies
Uses maps forge library for maps: https://github.com/mapsforge/mapsforge


**Available Features**:
1. Created, Edit, and Delete, Incidents
2. Create and Edit Users
3. Login with a secure password.
4. Create First Responder Units. Available after logging in with a Dispatch account.
5. View History of actions taken against incidents.
6. Use the First Responder View.
7. Dispatch View
8. Sort & Filter Incidents and Users.

# How To Use Emergency Link
## Users

### Create Users
After launching the app click the "Sign Up" button to create a user account with different types.

### View Users

You can view a list of users in the system by logging in as a dispatcher. From the dispatch view you 
can click the View Users Button. 
The view users feature also has the ability to sort and filter using the available drop-down menus at the top.

### Edit Users

First Responders can edit their profile by clicking the "Profile" button in the top right corner of the 
first Responder view.

## Login
Login with the secure password created during user creation.
Default Credentials: 
- Dispatcher: Username: "dispatch", password: "test" 
- First Responder: Username: "firstR", password: "test"
  (drop quotations when typing in username/password.)

Logging in with a first responder will bring you to our first responder view where you can also edit
your profile and view incidents that are assigned to you.
Logging in with a dispatcher gives you access to our dispatch features, such as creating incidents,
managing units, and view history.

## Incidents
### Create Incidents
After Logging in you can click the "Create Incident" button on the main activity you will be brought
to our Incident Creation form. From here the user can select a type and enter the details required 
to describe an incident.

### View Incidents
In the dispatch view you can filter & sort incidents based on their type, status, priority.


### Edit Incidents

When logged in as a dispatcher selecting an Incident from the Incident List will bring up the user 
to the Incident Edit Page.

### Delete Incidents
Available in the incident edit view. Click on an incident from the incident list view and click on the red 
garbage can icon in the top right corner. This feature is only available in Dispatch view.

## History
It is now possible to view a history of changes made to incidents. By clicking the History button 
you will be brought to the history list view. From here you can enter an Incident Id then click "Show List" 
and a list of all actions taken against the incident will be listed and categorized by action type: "Edit", "Create", "Delete"
With the date time, and description of changes made.

## Unit Management
From the dispatch view you can manage groups of first responders. Click the Create Unit Button.

# Running Integration Tests with Coverage
It is possible run integration tests and get a coverage report using the following command:

    ./gradlew createDebugCoverageReport
    
Reports will appear in /app/build/reports/coverage/androidTest/debug/connected/index.html
