# Emergency Link

# Architecture
<img src="./Docs/Project_Architecture.svg" alt="Architecture Drawing">

## Domain Models Rationale

For this project we have decided to use anemic domain models. The reason we have made this 
decision is that for the overall size of this project anemic models are the best choice as it allows
our models are restricted to access via their respective Services. This strategy allows us to centralize
our model validation and control to the business layer and avoid code duplication.

# How To Use Emergency Link

## Main Activity

After launching the application the user will be presented with our Main Activity. The Main Activity page 
will display all current Incidents. Currently, upon launching the application there will be no 
available Incidents to view from the list.

**Available Actions**:
1. Edit an Incident in the list by clicking on it.
2. Create an Incident by clicking the "Create Incident" at the top of the window.

## Create Incident

After clicking the "Create Incident" button on the main activity the user will be brought to our 
Create Incident view. From here the user can select a type and enter the details required to describe
an incident.

**Available Actions**
1. Using the "Type" dropdown will update the "First Responder" dropdown menu.
2. Click "Create Incident" to create the incident.

**Features**
It is important to note that once a first responder has been assigned to an Incident they will be no longer
be available to be selected for other Incidents.

## Edit Incident

Selecting an Incident from the IncidentList will bring the user to the Incident Edit Page.

**Available Actions**
1. Save Changes.
