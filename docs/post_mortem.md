---
layout: single
classes: wide
title: Development Post Mortem
excerpt: "Emergency Link"
header:
  overlay_image: /assets/images/overlay.jpg
---

Overall, strong design decisions assisted with building the project smoothly with only one major rework required for the entire project. Strong design principles and thinking ahead to what we wanted the final product to look like and keep classes easily extendible made this simple. However, planning was a weakness overall with this project and slow starts taught important lessons and helped improve each iteration and deliver a functional product.

With overall solid design decisions to start our project we managed to keep classes small and focused on doing one job. This allowed us to keep features modular and build on top of what we had already created each iteration. However, we did have a design flaw with how we designed users which required a major refactor. Originally, we had designed each user type to be their own class. This brought a complicated hierarchy that would result in a more complicated user creation process, we had to use important development time refactoring to simpler design and using containment over inheritance.

Our strong initial design principals were however undermined by a lack of planning and consistent work. Generally, we would take a week off completely from the project to catch up on other parts of the course. This leads to much more intense sprints by the team. If we were to start over, we would focus more on attempting to maintain momentum each iteration. For iteration 1 we had a sprint review meeting but failed to schedule one for iteration 2, in hindsight it should have been a higher priority to schedule a few hours together to fully plan the sprint assigned tasks and create our user stories and dev tasks. We should have also spent more time together fully creating the user stories. The lack of planning lead and last minute sprints lead us to consistently pushing features and user stories to the next iteration and not completing what we had planned. As can be seen from our Contributor analytics we had 2 large gaps where the project was not updated and then large rushes to complete tasks prior to the milestone due dates.

![Number of commits per day from late September to early December, showing two long gaps with no commits followed by large spikes before milestone due dates]({{ "/assets/images/commit_activity.png" | relative_url }})

A strong design decision made between Iteration 1 and Iteration 2 was the addition of the DispatchService class. It coordinated our incident, user, unit, and history services to enforce a single rule: while an incident is unresolved, its assigned units' first responders are marked as Responding, and they return to Available when the incident is resolved, reassigned, or deleted. Because every incident change passed through this one class, adding a HistoryService to record who changed what required changes in only one place. Most importantly, it kept business logic out of our presentation layer, allowing our ViewModels to focus on displaying data and handling user input.

Lastly, after Iteration 2 the team decided that our "Dispatcher View" was doing too much. Its ViewModel was responsible for five features at once, acting as both a main menu and an incident list. We refactored the dispatcher workflow so that users first land on a main menu listing the available features, with each feature opening its own screen, instead of packing everything onto a single page. This change made the interface more approachable for users and simplified the ViewModel by giving it fewer responsibilities.
