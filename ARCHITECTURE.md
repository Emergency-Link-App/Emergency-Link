# Architecture
<img src="./Docs/Project_Architecture.svg" alt="Architecture Drawing">

# Domain Models Rationale

For this project we have decided to use anemic domain models. The reason we have made this
decision is that for the overall size of this project anemic models are the best choice as it allows
our models are restricted to access via their respective Services. This strategy allows us to centralize
our model validation and control to the business layer and avoid code duplication.

# Description of Architecture

## Persistence Layer

The persistence package represents our persistence layer and is in charge of storing data. The persistence layer contains the following packages:
1. fake: The stub repositories used for development and testing
2. interfaces: The interfaces used to describe our repos, and a repo interface to provide code consistency.
3. query: Query Builder objects used to build complex querys to the repo.

## Business Layer:

The Business Layer contains all of our business logic required for acting on our objects. It contains 
services that provide the rules on how we can interact with actions. It acts as the middleman between
our persistence layer and the presentation layer.

The business package contains the following packages:
1. Services: The logic and rules for interacting with their respective objects and intercommunication between services
   - Currently contains: IncidentService and UserService
2. Validators: Objects responsible for validating that their respective object is in a valid state and returns a list of issues.

## Objects

The objects package describes the entities that exist within the EmergencyLink application, including their enumerations.

## Presentation Layer

The presentation layer utilizes the MVVM architecture. The presentation layer contains:
1. Components, component items needed to describe views
2. view: alternative to Android Studio standard term "Activity". Represents the description of a window
in the project.
3. ViewModel: describes the behaviour of the views in the application. ViewModels are dependent on the business
layer and rely on it for access to repos and business logic.

## EmergencyLink.java

This class overrides application and instantiates the dependencies, such are services and repos, while 
also making them available for the presentation layer.

## Diagram


