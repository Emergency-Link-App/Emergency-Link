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
      url: "/assets/app-debug.apk"
      icon: "/assets/images/android-logo.png"
      primary: true
      download: "Emergency Link.apk"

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
  - image_path: /assets/images/maps.jpg
    alt: "Built-in Maps"
    title: "Built-in Maps"
    excerpt: "Map your way through it."
    url: "/demonstration"
    btn_label: "Learn More"
    btn_class: "btn--main btn--overide"

mocks:
  - title: "Turn incoming calls into organized, actionable incidents."
    image_src: "/assets/images/fig1.png"
    description: "Create and update incident records in one place, then sort and filter incidents to quickly find the ones that need attention. Keep a history of actions taken so dispatch teams can follow what’s happened as a response unfolds."
    rows:
    - text: "Create, edit, and manage incidents from a centralized dispatch view."
    - text: "Find incidents faster with sorting and filtering."
    - text: "Keep the response record clear with a history of actions taken."
    - text: "Support coordinated dispatch with incident information organized for your team."
  - title: "See the incidents that need attention, all in one place."
    image_src: "/assets/images/fig2.png"
    description: "Keep incoming and active incidents organized in a single queue. Help dispatchers stay focused as priorities shift."
    rows:
    - text: "Get a clear overview of incidents in the dispatch workflow."
    - text: "One queue, clear visibility into incidents needing dispatcher attention."
    - text: "Stay organized during busy shifts with incidents gathered in one place."
    - text: "Stay focused when calls stack up."
  - title: "Keep your response units organized and ready for dispatch."
    image_src: "/assets/images/fig3.png"
    description: "Create and manage first responder units from a Dispatch account, so your team has a clear place to organize the units used in the response workflow."
    rows:
    - text: "Create first responder units for your dispatch team."
    - text: "Keep unit information organized in one place."
    - text: "Support a smoother dispatch workflow with units ready to coordinate around incidents."
    - text: "Built for dispatcher access through the Dispatch account."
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