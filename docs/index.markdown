---
# Feel free to add content and custom Front Matter to this file.
# To modify the layout, see https://jekyllrb.com/docs/themes/#overriding-theme-defaults
title: "Faster 911 Coordination When Every Second Counts"
layout: splash
excerpt: "EmergencyLink centralizes incident intake, first responder assignment, live status updates, and action history in one role-based emergency dispatch application."

header:
  overlay_image: /assets/images/overlay.jpg
  # overlay_filter: rgba(23, 25, 40, 0.55)
  actions:
    - label: "Learn More"
      url: "/vision_statement"
    - label: "Download"
      url: ""
      icon: "/assets/images/android-logo.png"
      primary: true

feature_row1:
  - image_path: /assets/images/full_lifecycle.jpg
    alt: "Full Incident Lifecycle"
    title: "Full Incident Lifecycle"
    excerpt: "Create, edit, and delete incidents as situations evolve."
  - image_path: /assets/images/roles.jpg
    alt: "Role-Based Views & Access"
    title: "Role-Based Views & Access"
    excerpt: "Dedicated Dispatch View and First Responder View backed by secure password login and user account management."
  - image_path: /assets/images/unit_creation.jpg
    alt: "First Responder Unit Creation"
    title: "First Responder Unit Creation"
    excerpt: "Dispatch accounts can spin up and manage first responder units ready for assignment."
  - image_path: /assets/images/history.jpg
    alt: "Incident Action History"
    title: "Incident Action History"
    excerpt: "Inspect a chronological log of actions taken against an incident for accountability and post-event review."
  - image_path: /assets/images/filtering_sorting.jpg
    alt: "Fast Sorting & Filtering"
    title: "Fast Sorting & Filtering"
    excerpt: "Filter and sort incidents and users to surface urgent cases and locate records without digging."
  - image_path: /assets/images/learn_more.jpg
    alt: "Find out More"
    title: "Find out More"
    excerpt: "Find out more about available features."
    url: "#test-link"
    btn_label: "More Features"
    btn_class: "btn--inverse"

mocks:
  - title: "test title"
    image_src: "/assets/images/test.png"
    description: "test description"
    rows:
    - text: "test row1"
    - text: "test row2"
  - title: "test title 2"
    image_src: "/assets/images/test.png"
    description: "test description 2"
    rows:
    - text: "test row1.2"
    - text: "test row2.2"
---

{% include feature-prop.html mocks=page.mocks %}

<div class="highlight" markdown="1">
<div markdown="1">

## Built for High-Stakes Clarity

During active emergencies, switching between disconnected notes, radio chatter, and spreadsheets creates delays and blind spots. EmergencyLink standardizes how incidents are logged, assigned, and tracked from initial call to resolution; giving dispatchers speed, responders context, and managers full operational visibility.

## Intended users

* **911 Emergency Dispatchers:** Log, edit, prioritize, and filter active incidents quickly while creating first responder units and assigning them to incidents.

* **First Responders:** Access a dedicated responder view with assigned incident details and real-time status/location/note updates so teams arrive briefed rather than waiting on fragmented updates.

* **Emergency Service Managers:** Review chronological action histories on incidents and track operational performance and response efficiency over time.

</div>
</div>



{% include feature_row id="feature_row1"%}