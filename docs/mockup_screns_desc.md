# App Mockup Screens

The mockup_screens folder contains creenshots of the FitnessHub app mockup, exported from the Figma file
["Panels — prototype v2"](https://www.figma.com/design/RbDMisBBOJcwk1mnwIMX4d/Panels---prototype-v2?node-id=0-1)
(page: *Main menu*). Each PNG is a native-resolution render (412×917, the phone
frame size used in the design) of one screen frame.

| Screen | File | Figma node | Description |
| --- | --- | --- | --- |
| Main menu | `main-menu.png` | `7:2` | Home dashboard: greeting, steps/calories stats, water tracker card, training calendar shortcut, today's focus, recent activity, challenges entry point |
| Training | `training.png` | `14:4279` | Training tab: exercise library & calendar shortcuts, recommended plans, quick HIIT session, exercise preview |
| Training Calendar | `training-calendar.png` | `38:6488` | Monthly calendar with session indicators, selected-day schedule, upcoming sessions |
| Workout Details | `workout-details.png` | `38:6812` | Workout overview, warm-up guidance, ordered exercise routine, start-workout action |
| Exercise Library | `exercise-library.png` | `38:6709` | Exercise catalog with search, body-part and equipment filters, exercise list |
| Water Tracker | `water-tracker.png` | `38:6335` | Daily hydration goal ring, intake totals, quick-add amounts, intake history, reminder toggle |
| Calories | `calories.png` | `14:4341` | Calorie intake tracking screen |
| Add Food | `add-food.png` | `4010:542` | Food logging / add-food screen |
| Food Added | `food-added.png` | `4012:558` | Confirmation state after logging food |
| Plans | `plans.png` | `14:4409` | Workout plans overview |
| Progress | `progress.png` | `14:4475` | Progress and statistics screen |
| Challenges & Achievements | `challenges-achievements.png` | `29:1370` | Active challenges with XP rewards, achievements, streaks |
| Settings | `settings.png` | `14:4107` | App settings (implemented screen): language (English), font size (Default/Small/Big), unit system (Metric/Imperial), training and water reminders (On/Off) |
| Personal data | `personal-data.png` | `14:4204` | Profile / personal data screen |

Notes:

- Every frame includes the app's bottom navigation bar at the bottom of the
  screen, because in the implemented app the bar is visible on **all** screens.
  The selected tab mirrors the app's hierarchy-based highlighting:
  - **Hello!** — Main menu, Settings, Personal data (home graph)
  - **Training** — Training, Training Calendar, Workout Details, Exercise Library
  - **Calories** — Calories, Water Tracker, Add Food, Food Added
  - **Plans** — Plans
  - **Progress** — Progress, Challenges & Achievements
- The Settings frame matches the implemented Settings screen (see the table
  row above); the older rows (screen timeout, weight/height/water units) were
  removed from the design.
- Screens are rendered from the frame nodes only. The `System navigation`
  instances inside the secondary frames are hidden for the exports, and the
  floating `Building Blocks/status-bar` and `Building Blocks/navigation`
  instances on the Figma canvas are decorative Android system chrome that is
  not part of the screen frames.
- To re-export a screen: open the Figma file, select the frame, and export a PNG
  (or use the Figma MCP `download_assets` / `get_screenshot` tool with the node id above).
