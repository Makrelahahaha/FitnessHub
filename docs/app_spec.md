# FitnessHub: Implementation Spec

Android app, Kotlin, Jetpack Compose, MVVM, Room.
This document merges four sources made implementable:

1. The functionality document
2. The data model
3. The 14 mockup screenshots (`mockup_screens.zip`)
4. The university project requirements

Where the sources disagree or are silent, this spec makes a decision and marks it **[DECISION]**. Anything beyond what the mockups show is marked **[NEW]**. Section 12 lists every conflict and assumption in one place so you can veto any of them.

---

## 1. Project Requirements (mandatory, graded)

| # | Requirement | How this spec satisfies it | Section |
|---|---|---|---|
| R1 | Runs on an Android device | Native Android app, minSdk 24, targetSdk 37 | 2 |
| R2 | MVVM architecture | One ViewModel per screen, Repository layer, `StateFlow` UI state | 3 |
| R3 | UI in Jetpack Compose | 100% Compose + Material 3, no XML layouts | 2, 3 |
| R4 | Internal database (Room) | 13 entities, DAOs return `Flow` | 5 |
| R5 | "A dozen or so" images | 15+ bundled images (asset checklist) | 9.1 |
| R6 | At least 1 video, played in-app | Exercise demo video via Media3 ExoPlayer | 9.2 |
| R7 | At least 1 audio file, played in-app | Workout music and rest-timer beep via MediaPlayer | 9.3 |
| R8 | At least 1 animation | Animated progress ring, bar chart, check mark, rest countdown | 9.4 |
| R9 | Take a photo (or video) and add it to the user's media collection | Camera capture, stored in a `media_items` table, shown in a gallery | 9.5 |
| R10 | Geolocation elements | Outdoor Walk/Run tracking with GPS route and distance | 9.6 |

R9 and R10 are not in the original mockups. They need **[NEW]** UI, which section 9 specifies so it fits the existing design.

---

## 2. Tech Stack

| Concern | Choice |
|---|---|
| Language / UI | Kotlin, Jetpack Compose, Material 3 |
| Navigation | `androidx.navigation:navigation-compose` (single Activity) |
| Architecture | MVVM: `ViewModel` + `StateFlow` + Repository |
| DB | Room (use KSP, not kapt) |
| DI | No DI framework: `FitnessHubApplication` creates an `AppContainer` (lazy service locator) exposing the repositories; ViewModels get them via companion `factory(...)` methods (see section 3). |
| Images | Coil (`coil-compose`) for bundled and file images |
| Video | Media3 ExoPlayer (`androidx.media3:media3-exoplayer`, `media3-ui`) hosted in `AndroidView` |
| Audio | `MediaPlayer` (or Media3 for audio too) |
| Camera | System camera intents via `ActivityResultContracts.TakePicture` / `CaptureVideo` plus `FileProvider` (no CameraX needed) |
| Location | `play-services-location` (`FusedLocationProviderClient`) |
| Background | WorkManager (water and training reminders) |
| Steps | `Sensor.TYPE_STEP_COUNTER` |
| Locale | English only for now. The language setting is stored (`user_settings.language = "en"`); translations come later. |

**Theme**, as implemented in `ui/theme/Color.kt` and `ui/theme/Theme.kt`: a single light lavender/purple brand scheme, Material 3 light color scheme with dynamic color disabled.

| Role | Hex |
|---|---|
| Screen background (`background`) | `#F0E7FA` |
| Card / surface (`surface`) | `#FFFFFF` |
| Primary (filled buttons, selected progress, highlights) | `#5A3E96` |
| Primary container / tonal buttons / chips (selected) (`primaryContainer`, `surfaceVariant`) | `#E3D6F8` |
| On background / on surface | `#2E2145` |
| On surface variant | `#6E667F` |
| Outline / outline variant | `#B6A8CF` / `#E7DEF5` |
| Nav bar background | `#F0E7FA` |
| Nav bar selected pill (indicator) | `#E3D6F8` |
| Nav bar selected content | `#5A3E96` |
| Nav bar unselected content | `#5E5E68` |

Use Material Icons for all icons (see the mockups: waving hand, person, star, list, water drop, bell, lock, medal, etc.). Cards use large rounded corners (about 16 to 24 dp). Buttons are pill-shaped.

---

## 3. Architecture and Package Layout

```
com.example.fitnesshub/
├── MainActivity.kt               // enableEdgeToEdge + setContent { FitnessHubTheme { AppNavHost } }
├── FitnessHubApplication.kt      // Application: creates the AppContainer (android:name in the manifest)
├── AppContainer.kt               // service locator + repository classes (User, Water, Calorie, Plan, Training)
├── data/
│   ├── local/                    // FitnessHubDatabase (Room singleton), DefaultDataSeeder, SampleFitnessData,
│   │                             // DefaultUser, Converters
│   │   ├── dao/                  // one DAO per table: UserDao, UserSettingsDao, PlanDao, ExerciseDao,
│   │   │                         // WorkoutDao, ScheduledWorkoutDao, WorkoutHistoryDao, CalorieLogDao,
│   │   │                         // WaterLogDao, DailyStatsDao, ChallengeDao
│   │   ├── entity/               // 13 Room entities (see section 5)
│   │   └── relation/             // query result classes: UserWithSettings, PlanWithWorkouts,
│   │                             // WorkoutWithExercises, ScheduledWorkoutWithWorkout, ChallengeWithProgress
│   ├── model/                    // enums: BodyPart, Equipment, WorkoutType
│   └── repository/               // UserSettingsRepository (the other repositories live in AppContainer.kt)
├── navigation/                   // TopLevelDestination.kt, AppNavHost.kt, AppBottomBar.kt
└── ui/
    ├── theme/                    // Color.kt, Theme.kt, Type.kt
    ├── components/               // shared composables (PlaceholderPanel, PlaceholderAction)
    ├── home/ training/ calories/ plans/ progress/ profile/
    └── (each folder: XxxScreen.kt, XxxNavigation.kt with the graph + route constants,
         plus XxxViewModel.kt / XxxUiState.kt where the screen has state)
```

**Dependency injection (as implemented):** there is no DI framework. `FitnessHubApplication` (declared via `android:name` in the manifest) creates `AppContainer`, a lazy service locator that exposes the repositories: `userRepository`, `userSettingsRepository`, `waterRepository`, `calorieRepository`, `planRepository`, `trainingRepository`. Each is bound to `DefaultUser.ID` and wraps DAOs. The repository classes are defined in `AppContainer.kt` (except `UserSettingsRepository`, which lives in `data/repository/`). Navigation code fetches the container with `(context.applicationContext as FitnessHubApplication).container` and passes repositories into each ViewModel's companion `factory(...)`; screens obtain ViewModels with `viewModel(factory = ...)`. `FitnessHubDatabase.getInstance(context)` remains the lazy singleton underneath all of this. The older pattern — a factory that wires DAO → repository directly from the context (see `SettingsViewModel.factory`) — still works and coexists with the container.

**MVVM rules (to satisfy R2):**

- Each screen has exactly one `ViewModel` exposing `val uiState: StateFlow<XxxUiState>`.
- The UI collects it with `collectAsStateWithLifecycle()`.
- User actions are plain functions on the ViewModel (`onAddWater(250)`).
- Composables never touch DAOs or repositories directly.
- Repositories wrap DAOs and expose `Flow` for reads and `suspend` functions for writes.
- Business rules (XP, streaks, challenge progress) live in `domain/` and are called from repositories or ViewModels, never from the UI.

**Single-user app.** There is no login. On first database creation `DefaultDataSeeder` (a Room `Callback`) inserts one `User` named "Athlete", its `user_settings` row, and sample fitness content (exercises, plans, workouts — see section 7). The user id is the constant `DefaultUser.ID` (`"00000000-0000-0000-0000-000000000001"`), and every query uses that id.

---

## 4. Navigation Map

Bottom navigation has **5 tabs**, in this order and with these labels:

| Tab label | Route | Icon (mockup) |
|---|---|---|
| Hello! | `home` | waving hand |
| Training | `training` | standing person |
| Calories | `calories` | star-in-circle |
| Plans | `plans` | list |
| Progress | `progress` | star outline |

The bottom bar is visible on **every screen** of the app, including all secondary screens (Settings, Personal data, Water Tracker, and so on). The active tab is highlighted via the destination **hierarchy**, so a child screen keeps its parent tab highlighted: Settings and Personal data highlight **Hello!** (home graph), Training Calendar / Exercise Library / Workout Details highlight **Training**, Water Tracker highlights **Calories**, Challenges & Achievements highlights **Progress** (see `AppBottomBar`). Tapping the already-active tab pops back to that tab's start destination.

Implemented routes (all are live navigation graphs). Every screen is implemented and backed by Room data, except **Workout Session** and **Add Food → Food Added**, which are not built. See the status table at the top of section 6:

| Graph (tab route) | Routes | Reached from |
|---|---|---|
| `home` (Hello!) | `home/main` (start), `profile/personal-data`, `profile/settings` | "Personal data" and "Settings" shortcuts in the **Home header only** |
| `training` | `training/main` (start), `training/calendar`, `training/library`, `training/details/{workoutId}` | Training screen actions: "Training Calendar", "Exercise Library", "Workout Details" |
| `calories` | `calories/main` (start), `calories/water-tracker` | Calories screen, "Water Tracker" |
| `plans` | `plans/main` (start), `plans/details/{planId}` | Plans screen, "View Plan" |
| `progress` | `progress/main` (start), `progress/challenges` | Progress screen, "Challenges & Achievements" |

Planned routes (not implemented yet): `workout_session/{workoutId}` ("Start Workout" / "Start Plan"), `add_food` → `food_added` (Calories, "+ Add Food"), `media_gallery` (Progress, "Progress Photos"), `outdoor_tracker` (Training, "Outdoor Activity"). See sections 6.6, 6.9, 9.5 and 9.6.

---

## 5. Data Model (Room)

### 5.1 Conventions (as implemented)

- All primary keys are `String` UUIDs (`UUID.randomUUID().toString()` as the property default).
- All timestamps are `Long` epoch milliseconds, except `DailyStats.date`, which is an ISO `yyyy-MM-dd` string.
- `@ColumnInfo(name = "snake_case")` on every multi-word column; table names are plural snake_case (`users`, `user_settings`, …).
- The three enums are stored as strings via `Converters` (`name` / `valueOf`).
- Foreign keys are declared on every relation with `@ForeignKey` and `@Index` on the FK columns.
- Schema is exported (`exportSchema = true`), database `fitness_hub.db`, version 1, seeded by `DefaultDataSeeder` (a Room `Callback`).

### 5.2 Enums (as implemented)

| Kotlin class (`data/model/`) | Values |
|---|---|
| `BodyPart` | `CORE, LEGS, UPPER_BODY, FULL_BODY` |
| `Equipment` | `BODYWEIGHT, DUMBBELL, BARBELL, NONE` |
| `WorkoutType` | `STRENGTH, CARDIO, YOGA, HIIT` |

`ScheduledWorkout.status` is a raw `String` (`"planned"`), not an enum. The spec's earlier proposals for `ScheduleStatus`, `MealType`, `MediaType`, `ChallengeMetric` and `ResetPeriod` enums are **not implemented**.

### 5.3 Entities (as implemented, 13 total)

**1. `User` (`users`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| name | String | NOT NULL |
| weight | Double? | kg, nullable |
| height | Double? | cm, nullable |
| dailyCalorieGoal | Int | default 2000 |
| dailyWaterGoal | Int | default 2500 (ml) |
| streakDays | Int | default 0 |
| totalXp | Int | default 0 |
| createdAt | Long | default `System.currentTimeMillis()` |

**2. `UserSettings` (`user_settings`)**: 1:1 with `users`

| Field | Type | Notes |
|---|---|---|
| userId | String | PK and FK → users.id, CASCADE |
| language | String | `"en"` (English only for now), default `"en"` |
| fontSize | String | `medium` (UI label "Default"), `small`, `big`; default `"medium"` |
| unitsSystem | String | `metric` or `imperial`, default `"metric"` — one column replaces the three unit dropdowns from the old mockup |
| trainingReminders | Boolean | default **true** |
| waterReminders | Boolean | default **true** |

There is no `keepScreenOn` column and no separate weight/height/water unit columns.

**3. `Plan` (`plans`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| title | String | NOT NULL |
| type | WorkoutType | |
| durationWeeks | Int? | |
| frequency | String? | for example `"3 days/week"` |

**4. `Exercise` (`exercises`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| name | String | NOT NULL |
| bodyPart | BodyPart | |
| equipment | Equipment | |
| defaultSets | Int | default 3 |
| defaultReps | Int | default 10 |

**5. `Workout` (`workouts`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| planId | String? | FK → plans.id, **SET_NULL**, `@Index` |
| title | String | NOT NULL |
| estimatedDuration | Int? | minutes |
| estimatedCalories | Int? | |
| warmupDescription | String? | for example "March in place, arm circles and easy squats." |
| cooldownDescription | String? | cool-down description |

**6. `WorkoutExercise` (`workout_exercises`)**: N:M join, composite PK `(workout_id, exercise_id)`

| Field | Type | Notes |
|---|---|---|
| workoutId | String | FK → workouts.id, CASCADE |
| exerciseId | String | FK → exercises.id, CASCADE, `@Index` |
| sets | Int | NOT NULL |
| reps | Int | NOT NULL |
| restTimeSeconds | Int | default 60 |

The composite PK means an exercise can appear only once per workout.

**7. `ScheduledWorkout` (`scheduled_workouts`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| userId | String | FK → users.id, CASCADE, `@Index` |
| workoutId | String | FK → workouts.id, CASCADE, `@Index` |
| scheduledAt | Long | NOT NULL (date and time, for example 18:00) |
| status | String | raw string, default `"planned"` (not an enum) |

**8. `WorkoutHistory` (`workout_history`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| userId | String | FK → users.id, CASCADE, `@Index` |
| workoutId | String? | FK → workouts.id, **SET_NULL**, `@Index` |
| completedAt | Long | default now |
| durationActual | Int? | minutes |
| caloriesBurned | Int? | |
| xpEarned | Int | default 0 |

**9. `CalorieLog` (`calorie_logs`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| userId | String | FK → users.id, CASCADE, `@Index` |
| mealName | String | NOT NULL |
| calories | Int | NOT NULL |
| protein / carbs / fat | Double? | grams |
| loggedAt | Long | default now |

There is no `mealType` or `imageUri` column yet.

**10. `WaterLog` (`water_logs`)**: id, userId (FK → users.id, CASCADE, `@Index`), amount (Int, ml, NOT NULL), loggedAt (Long, default now).

**11. `DailyStats` (`daily_stats`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| userId | String | FK → users.id, CASCADE, `@Index` |
| date | String | `yyyy-MM-dd`. Unique index on `(user_id, date)`. |
| stepsCount | Int | default 0 |
| activeCalories | Int | default 0. **Burned** calories. |
| waterConsumed | Int | default 0. Cached sum of `water_logs`. |

**12. `Challenge` (`challenges`)**

| Field | Type | Notes |
|---|---|---|
| id | String | PK |
| title | String | NOT NULL |
| description | String? | for example "Daily • Resets at midnight" |
| rewardXp | Int | NOT NULL |
| targetValue | Int | NOT NULL |

There is no `metric`, `resetPeriod` or `iconKey` column yet.

**13. `UserChallenge` (`user_challenges`)**: composite PK `(user_id, challenge_id)`, N:M

| Field | Type | Notes |
|---|---|---|
| userId | String | FK → users.id, CASCADE |
| challengeId | String | FK → challenges.id, CASCADE, `@Index` |
| progressCurrent | Int | default 0 |
| isCompleted | Boolean | default false |

### 5.4 Deferred entities (not implemented)

The earlier spec proposed `Achievement`/`UserAchievement` (Challenges screen badges), `MediaItem` (R9 photo collection), and `ActivityEvent` (Home "Recent Activity"). **None of these tables exist yet.** They will be added when the corresponding features are built; the Challenges screen is a placeholder in the meantime.

### 5.5 Relations and delete behavior (as implemented)

| Relation | Cardinality | On delete |
|---|---|---|
| users → user_settings | 1:1 | CASCADE |
| users → scheduled_workouts / workout_history / calorie_logs / water_logs / daily_stats / user_challenges | 1:N | CASCADE |
| plans → workouts | 1:N | SET_NULL |
| workouts → scheduled_workouts | 1:N | CASCADE |
| workouts → workout_history | 1:N | SET_NULL |
| workouts ↔ exercises (`workout_exercises`) | N:M | CASCADE |
| challenges ↔ users (`user_challenges`) | N:M | CASCADE |

---

## 6. Screen Specifications

Each section lists what the screen shows (matching the mockup), the data source, and the actions. The app is **English-only for now**: UI text stays in English exactly as in the mockups, and there is no second translation. Sections describing screens that are not built yet are the target design.

**Implementation status (current):**

| § | Screen | Status | What is implemented |
|---|---|---|---|
| 6.1 | Home | ✅ implemented | Mockup layout: header shortcuts (Personal data / Settings), greeting + streak subtitle, two stat cards (CALORIES and WATER — the STEPS card waits for the step counter), Water Tracker and Training Calendar cards with pill buttons, Today's Focus workout card, Recent Activity rows, Challenges & Achievements card |
| 6.2 | Training | ✅ implemented | Plans and workouts list from Room, shortcuts to Calendar, Library and Details |
| 6.3 | Training Calendar | ✅ implemented | Scheduled-workouts list plus a workout picker: schedule, update status, delete (simpler than the mockup's month grid) |
| 6.4 | Exercise Library | ✅ implemented | Search, body-part and equipment filters, add exercise |
| 6.5 | Workout Details | ✅ implemented | Workout with its exercises, schedule it, mark completed (writes `workout_history`, XP = minutes × 8) |
| 6.6 | Workout Session | ❌ not built | — |
| 6.7 | Plans | ✅ implemented | Plan list, type filter, create and delete plans |
| 6.8 | Calories | ✅ implemented | Today's total vs goal, macro breakdown, quick-add from meal presets or a custom form, delete logs |
| 6.9 | Add Food → Food Added | ❌ not built | Superseded by the presets/custom form on the Calories screen |
| 6.10 | Water Tracker | ✅ implemented | Add (quick 150/250/500 ml buttons or custom amount) and delete water logs, unit-aware display (metric ml / imperial fl oz) |
| 6.11 | Progress | ✅ implemented | Streak subtitle, summary card (streak, today's calories/water, XP-today chip), weekly calories chart (steps chart waits for the step counter), workout history, Challenges button. Progress Photos section skipped (media not implemented) |
| 6.12 | Challenges & Achievements | ✅ implemented | Seeded challenges with live progress and XP chips; achievements grid computed on the fly from workout count, streak, XP and daily water |
| 6.13 | Settings | ✅ implemented | Every row persists to Room (see the section) |
| 6.14 | Personal Data | ✅ implemented | Edit name, weight, height and calorie/water goals, unit-aware fields |

Where an implemented screen deviates from the mockup (calendar without the month grid, calories without a separate Add Food screen, Home's first stat card showing water instead of steps), the section text below remains the target design.

### 6.1 Home, "Hello!" (route `home`)

**Mockup layout, top to bottom:**

1. Header: avatar circle with the label "Personal data" (left), gear icon with "Settings" (right).
2. Greeting "Hello, {name}!" and the subtitle "You're on a {n}-day streak. Keep it up!" (n is `user.streakDays`).
3. Two stat cards side by side: **STEPS** (today's `stepsCount`, for example 8,420) and **CALORIES** (today's consumed kcal, for example 1,240).
4. **Water Tracker** card: "{x} / {goal} ml consumed", "{remaining} ml remaining", and a "Log Water" button that opens `calories/water-tracker`.
5. **Training Calendar** card: "Workout schedule", and a "View Schedule" button that opens `training/calendar`.
6. **Today's Focus**: a workout card with thumbnail, title (for example Core Blast), "{duration} min • {kcal} kcal", and a "Start Workout" button.
7. **Recent Activity**: the latest 2 to 3 `ActivityEvent` rows with icon, title, relative time ("45 min ago") and "+N XP".
8. **Challenges & Achievements** card: "View streaks, badges, and rewards" with a "View" button that opens `progress/challenges`.

**Data:**

- Today's workout is the first `scheduled_workout` for today with status PLANNED. If there is none, fall back to a recommended workout.
- The CALORIES card on Home equals the sum of today's `calorie_logs.calories`, which matches 1,240 consumed on the Calories screen. **[DECISION]**

**As implemented:** all eight sections of the mockup layout are present. The STEPS stat card shows today's water total instead (the step sensor is not implemented, section 8), and the workout thumbnail is a stand-in icon until the media features (section 9) land. Recent Activity merges `workout_history` rows (title, relative time, "+N XP") with the water logs that earned the first-log-of-the-day +50 XP bonus, newest first, top 3. "Log Water" opens `calories/water-tracker`, "View Schedule" opens `training/calendar`, "Start Workout" opens the workout details screen, and "View" opens `progress/challenges`.

**ViewModel:** `HomeViewModel` combines flows (user, daily stats, today's water total, today's calories, today's workout, recent events).

### 6.2 Training (route `training`)

1. Header, title "Training", subtitle "Select a workout plan or create a custom routine." (No profile shortcuts here — the Personal data and Settings shortcuts exist on the Home header only.)
2. Two shortcut cards: **Exercise Library** ("Browse catalog") and **Training Calendar** ("Schedule workouts").
3. **Recommended Plans**: cards with image, name, "{min} min • {n} exercises", and a button. The Full Body Strength card has "View Details" (opens `training/details/{workoutId}`). The Morning Yoga Flow card has "Start Plan" (opens `workout_session`).
4. **Build Your Routine**: a row "Quick HIIT Session, 15 min • 6 exercises" with an "Add to Plan" button. **[DECISION]** It opens a dialog to pick a date and time and creates a `ScheduledWorkout`. This is the same flow as "Schedule Workout".
5. **Exercise Preview**: 2 or 3 exercises, with icon, name, "{sets} sets · {reps} reps" (or "30 seconds"), and the body part on the right.
6. **[NEW]** An **Outdoor Activity** card ("Track a walk or run with GPS") that opens `outdoor_tracker` (R10).

### 6.3 Training Calendar (route `training/calendar`)

- Top bar: back arrow with the label "Back to Training". Title "Training Calendar", subtitle "Make room for your next session."
- **Month card:** previous and next arrows, a "Month YYYY" header, a Monday-first weekday row (M T W T F S S), and a grid of day numbers. Each day has a dot below it: purple means a workout is scheduled, grey means rest day. The selected day is a filled purple circle. Legend: "● Workout ○ Rest day".
- **Selected day section:** header such as "Wed, October 21" with a "Today" link on the right that jumps to today. Below it is a card with the time (18:00) and duration (45 min), a vertical accent line, the workout title, "{n} exercises · {equipment}", and a chevron that opens `workout_details`. If the next day is a rest day, show "Tomorrow, Oct 22 · Rest day" with a moon icon.
- **Coming up:** a list of the next sessions, each with a date badge ("FRI 23"), a title, and "18:00 · 15 min".
- A bottom button, **"+ Schedule Workout"**. It opens a dialog with a workout picker (dropdown), a date picker and a time picker, and creates a `ScheduledWorkout`.

**Logic:** a day with at least one `scheduled_workout` gets a purple dot, otherwise a grey dot. Build the calendar grid yourself with `java.time.YearMonth`; there is no calendar library requirement.

### 6.4 Exercise Library (route `training/library`)

- Back arrow "Back to Training". Title "Exercise Library", subtitle "Find the right movement for your routine."
- A search field "Search exercises" (filters by name as you type).
- **Chips row 1** (single select): All muscles, Core, Legs, Upper body. **Chips row 2** (single select): an "Equipment" chip (label only, with a tune icon), then Bodyweight, Dumbbells.
- A "{n} movements" counter and a list header "All exercises".
- List rows: icon tile, name, "{sets} sets · {reps} reps" (or "30 seconds" if timed, "/ side" if per-side), and "{BodyPart} · {Equipment}". A chevron on each row opens the workout where that exercise is used (`training/details/{workoutId}`). If it is used in several, pick the first, or show a small chooser.

**Mockup vs. enums:** the mockup rows say "Chest · Bodyweight", "Glutes · Mat" and "Back · Dumbbells". Your enums have no CHEST, GLUTES or BACK, and no MAT. **[DECISION]** Keep the enums as in the data model and display these labels instead: Push-up → "Upper body", Glute bridge → "Legs", Dumbbell row → "Upper body", and "Mat" → "Bodyweight". Optionally add a `displayLabel: String?` column to `Exercise` to keep the mockup's finer labels. Either is acceptable; do not extend the filter chips.

### 6.5 Workout Details (route `training/details/{workoutId}`)

- Back arrow "Back to Training". Title (for example "Full Body Strength") and subtitle "45 min · 6 exercises".
- **"Before you start" card:** hero image, text such as "A pair of dumbbells, a mat and space to move.", and a tag line "Strength · Full body" (plan type and body part).
- **Warm-up banner** (tonal purple): timer icon, "5-minute warm-up", and `warmupDescription`.
- **"Your routine"** header with "Rest between sets" on the right. An ordered list: number badge, name, "3 × 12 reps" (or "3 × 30 seconds", or "3 × 12 reps / side"), and the rest on the right ("60 sec rest").
- Footnote: "Includes warm-up and a 3-minute cool-down." (from `cooldownMinutes`).
- Fixed bottom button **"▷ Start Workout"** that opens `workout_session`.
- **[NEW]** A "Watch demo" button on exercises that have `videoRes`, which opens the video player (9.2).

### 6.6 Workout Session (route `workout_session/{workoutId}`) **[NEW]**

The functionality doc says only that "Start Workout launches a workout session". There is no mockup, so this is a minimal, feasible design in the same visual style:

1. Show the current exercise (name, set N of M, target reps or seconds).
2. A big "Set done" button. After it, an animated **rest countdown ring** starts (`restTimeSeconds`). The user can skip the rest. The end of the rest plays a short beep (R7, 9.3).
3. For timed exercises (Plank), a countdown replaces the rep target.
4. Optional background workout music with a play/pause toggle (9.3).
5. A "Watch demo" button when the exercise has a video (9.2).
6. After the last exercise, a completion screen (checkmark animation) shows duration, kcal and XP earned, with a "Done" button.

**On completion (done in `WorkoutRepository.completeSession`, single DB transaction):**

- Insert `WorkoutHistory` (actual duration, `caloriesBurned` = `estimatedCalories`, scaled by actual duration / estimated, `xpEarned`).
- Mark the matching `ScheduledWorkout` for today as COMPLETED, if there is one.
- Add `activeCalories` to today's `DailyStats`.
- Add XP to `user.totalXp` and insert an `ActivityEvent`.
- Update the streak (see section 8) and challenge progress.
- Unlock achievements, for example FIRST_WORKOUT.

Keep the screen on during the session (`FLAG_KEEP_SCREEN_ON`).

### 6.7 Plans (route `plans`)

- Header, title "Your Plans", subtitle "Choose a training plan to reach your goals."
- A search field "Search plans" and chips **All / Strength / Cardio / Yoga**. HIIT exists in the enum but has no chip in the mockup; **[DECISION]** add a fifth chip, "HIIT", for completeness.
- Plan cards: thumbnail, title, "{n} weeks · {d} days/week", and a **View Plan** button. **[DECISION]** View Plan opens the plan's first workout in `training/details/{workoutId}`. If a plan has several workouts, show a simple bottom sheet listing them first.

### 6.8 Calories (route `calories`)

- Header, title "Calories", subtitle "You've consumed {x} kcal today. Keep it up!"
- **Daily Goal card:** percent ring (consumed / goal, for example 62%), "Daily Goal", "{goal} kcal", and "{remaining} kcal remaining".
- **Nutrition Breakdown:** three rows (icons are a carrot, a fish and a drop):
  - Carbohydrates: "{g}g" and "{kcal} kcal" (kcal = grams × 4)
  - Protein: grams × 4
  - Fat: grams × 9
  - The mockup example matches: 220 g → 880 kcal, 45 g → 180 kcal, 20 g → 180 kcal.
- **Recent Meals** header with a **"+ Add Food"** button (opens `add_food`). Meal cards: photo, name, time, kcal on the right. The sort order is newest first. (The mockup shows 12:30 PM above 08:15 AM.)

### 6.9 Add Food → Food Added (routes `add_food`, `food_added`)

**Add Food:**

- Back arrow. Title "Add Food", subtitle "Log what you ate · Today".
- **Meal** chips: Breakfast, Lunch, Dinner, Snack (single select; preselect by time of day).
- A search field "Search foods, brands, or meals" that filters the quick-add list.
- **Quick add** list ("Tap + to log"): circular letter avatar, name, "serving · kcal", and a "+" button. Seed foods from the mockup:

| Food | Serving | kcal |
|---|---|---|
| Greek Yogurt | 1 cup | 150 |
| Banana | 1 medium | 105 |
| Oatmeal | 1 bowl | 180 |
| Avocado Toast | 1 slice | 420 |

- **Bottom info card:** "Logging to {meal}" and "{consumed} of {goal} kcal consumed today".
- Tapping "+" inserts a `CalorieLog`, awards no XP, and navigates to `food_added`.

**Food Added:** a large check icon in a circle (animated, see 9.4), "Food added!", "Added to Lunch · Today", a row "Lunch · Today — 1 item added to your food diary". Buttons: **Done** (back to Calories) and a text button **Add another food** (back to Add Food).

**Foods source [DECISION]:** the quick-add list is a hardcoded seed list in Kotlin (a `FoodCatalog` object with about 10 foods, including macros), not a Room table and not an API. The search filters this list in memory. No network access is needed.

### 6.10 Water Tracker (route `calories/water-tracker`)

- Back arrow only. Title "Water Tracker", subtitle "Today · Wed, October 21" (real date).
- **Daily intake card:** header "Daily intake", "Personal goal · {goal} ml". Left: a circular ring made of dots, with a drop icon and "60%". Right: "1,500" (large), "ml logged today", "1,000 ml to go".
- **Add water** ("Tap an amount"): three pill buttons **+250 ml, +500 ml, +750 ml**. Each inserts a `WaterLog`.
- **Today's intake** ("{n} entries"): rows with a drop icon, a label, the time, and the amount on the right. The mockup labels ("Morning water", "With breakfast", "With lunch", "Afternoon water") are inferred from the time of day; **[DECISION]** derive the label from the hour (before 9 "Morning water", 9 to 11 "With breakfast", 11 to 14 "With lunch", 14 to 18 "Afternoon water", otherwise "Evening water").
- **Reminders card:** bell icon, "Water reminders", "Every 2 hours · 08:00–20:00", and an On/Off toggle button (bound to `user_settings.waterReminders`). Scheduling is in section 10.
- XP: the first water log of each day awards **+50 XP** and an `ActivityEvent` titled "Water Intake" (matches the Home mockup). **[DECISION]**

### 6.11 Progress (route `progress`)

- Header, title "Progress", subtitle "You're on a {n}-day streak. Keep it up!"
- Summary card: icon, "{n}-day streak", "{steps} steps today", and an XP chip. **[DECISION]** The chip shows the XP earned today (not total XP).
- **Weekly Progress card:** "Steps" with today's total on the right, a 7-bar chart Mon to Sun (animated, see 9.4), and a "Goal: 10,000 steps" label with a thin progress bar. The 10,000 goal is a constant (not configurable).
- **Workout History:** list of completed sessions, newest first, with icon, title, "{min} min • {kcal} kcal" and "+N XP".
- **[NEW] Progress Photos** section at the bottom: a horizontal row of the latest photo thumbnails and a "See all" link that opens `media_gallery`, plus an "Add photo" button (R9, see 9.5).

**As implemented:** the summary card shows today's calories and water instead of "{steps} steps today" (the step counter is not implemented); the XP chip shows the XP earned today (workout XP plus the first-water-log bonus). The Weekly Progress card charts **calories consumed per day** (Mon–Sun, 7 bars, grow animation) against the user's daily calorie goal, with the goal progress bar — the steps chart and the 10,000-step goal wait for the step counter (section 8). Workout History is fully implemented (title, "{min} min • {kcal} kcal", "+N XP", newest first). The Progress Photos section is skipped because the media features (section 9) are not implemented.

### 6.12 Challenges & Achievements (route `progress/challenges`)

- Back arrow "Back to Home". Title "Challenges & Achievements", subtitle "Keep your {n}-day streak going, {name}!"
- **Active Challenges** ("{n} in progress"): cards with icon, title, a subtitle ("Daily • Resets at midnight", "7 consecutive active days"), an XP chip ("+100 XP"), a progress label ("8,420 / 10,000 steps", "3 / 7 days"), "{x} to go", and a progress bar.
- **Achievements** ("{x} of {y} earned"): 2-column grid. Each card has an icon, an "Earned" or "Locked" tag, a title and a description. Locked cards use a lock icon.
- The bottom bar is shown with **Progress** highlighted, because Challenges & Achievements (`progress/challenges`) is a child of the Progress tab.

**Seed data (implemented — see section 7):**

| Challenge | Metric | Target | Reward | Reset |
|---|---|---|---|---|
| First workout | WORKOUTS | 1 | +50 XP | — |
| Five workouts | WORKOUTS | 5 | +150 XP | — |
| Keep the streak | STREAK_DAYS | 7 | +250 XP | — |
| Hydration hero | WATER_ML | 2,500 | +75 XP | — |

**Achievements (computed on the fly, no tables):** First workout (≥1 workout), On a roll (≥5 workouts), Week warrior (streak ≥7), Hydration hero (≥2,500 ml in a day), Century club (≥500 total XP). The 2-column grid shows Earned/Locked cards.

**As implemented:** the `challenges` table has no metric column, so each seeded challenge id is mapped to its metric in `domain/ChallengeCatalog.kt`. Progress is synced by `ProgressService` after every activity and at app start; `rewardXp` is awarded once, when the target is first reached (tracked via `user_challenges.isCompleted`). Only lifetime-metric challenges are seeded: DAILY challenges are deferred because `user_challenges` has no reset tracking (no `ActivityEvent` table exists either). The "Step it up" and "Outdoor explorer" challenges wait for the step counter and the outdoor tracker (sections 8 and 9.6).

### 6.13 Settings (route `profile/settings`)

Implemented — the only screen fully wired to Room. Back-arrow header labeled "Settings", then a scrollable list with dividers. Each row has the label on the left and the control on the right; changes are written through `UserSettingsRepository` with optimistic UI state (the Room `Flow` confirms or corrects each value).

| Row | Control | Options (label → stored value) | Column |
|---|---|---|---|
| Language | Dropdown | English → `en` (the only option for now) | `language` |
| Font size | Dropdown | Default → `medium`, Small → `small`, Big → `big` | `font_size` |
| Unit system | Dropdown | Metric → `metric`, Imperial → `imperial` | `units_system` |
| Training reminders | On/Off pill | On / Off, default **On** | `training_reminders` |
| Water reminders | On/Off pill | On / Off, default **On** | `water_reminders` |

**Behavior:**

- **Language:** English-only for now; the setting is stored for future translations. No locale switching is applied.
- **Font size / Unit system:** stored, but the rest of the app does not react to them yet.
- **Reminders:** the toggles persist, but notification scheduling (section 10) is not implemented.
- The old mockup rows (Screen timeout, Weight unit, Height unit, Water unit) are **not** part of the implemented screen; the Figma mockup and `docs/mockup_screens/settings.png` have been updated to match.

### 6.14 Personal Data (route `profile/personal-data`)

- Top bar: back arrow, centered title "Personal data", avatar on the right.
- "Hello, {name}!" with the subtitle "Update your profile and goals to personalize your fitness journey."
- Two stat cards: STEPS and CALORIES (today).
- Editable fields (filled text fields with an underline), label on the left and value on the right:
  - **Weight** (for example "72 kg")
  - **Height** ("178 cm")
  - **Daily calorie intake** ("2,000 kcal")
  - **Daily water intake** ("2,500 ml")
- There is no Save button in the mockup. **[DECISION]** Save automatically when a field loses focus or after a short debounce, with number-only keyboards and validation (weight 20 to 300, height 100 to 250, calories 500 to 10,000, water 500 to 10,000). Show an inline error on invalid input and do not save it.
- **[NEW]** There is no name field in the mockup, but the greeting uses a name. Add a "Name" field at the top (the seeded user is named "Athlete").
- Red button **"✕ Clear all statistics"** at the bottom. It shows a confirmation dialog first. On confirm: delete `workout_history`, `calorie_logs`, `water_logs`, `daily_stats` and `activity_events`; reset `scheduled_workouts` status to PLANNED where in the future, and delete past ones; reset `user_challenges` progress and `user_achievements`; set `streakDays = 0` and `totalXp = 0`. Do **not** delete the profile, settings, plans, workouts, exercises, or `media_items`.

---

## 7. Seed Data (as implemented)

`DefaultDataSeeder` (a Room `Callback` on database creation) inserts the placeholder user, its settings, and the sample content from `SampleFitnessData`:

**`users`:** id = `DefaultUser.ID`, name "Athlete", weight NULL, height NULL, dailyCalorieGoal 2000, dailyWaterGoal 2500, streakDays 0, totalXp 0, createdAt = now.

**`user_settings`:** language `en`, font_size `medium`, units_system `metric`, training_reminders true, water_reminders true.

**`exercises` (9):** Barbell Back Squat (LEGS, BARBELL, 4×8), Dumbbell Bench Press (UPPER_BODY, DUMBBELL, 3×10), One-Arm Dumbbell Row (UPPER_BODY, DUMBBELL, 3×10), Barbell Overhead Press (UPPER_BODY, BARBELL, 3×8), Dumbbell Romanian Deadlift (LEGS, DUMBBELL, 3×12), Standard Push-Up (UPPER_BODY, BODYWEIGHT, 3×15), Forearm Plank (CORE, BODYWEIGHT, 3×45), Bodyweight Burpee (FULL_BODY, BODYWEIGHT, 4×12), Cat-Cow & Thoracic Flow (CORE, NONE, 2×10).

**`plans` (3):** Full Body Foundation (STRENGTH, 6 weeks, 3x/week), Metabolic Conditioning (HIIT, 4 weeks, 3x/week), Core & Mobility Reset (YOGA, 4 weeks, 2-3x/week).

**`workouts` (4):** Full Body A — Squat & Push (45 min, 340 kcal), Full Body B — Hinge & Pull (45 min, 320 kcal), HIIT Intervals (25 min, 290 kcal), Mobility & Core Flow (20 min, 120 kcal) — each with warm-up and cool-down descriptions.

**`workout_exercises` (9):** the exercise links for the four workouts above, e.g. Full Body A = Squat 4×8 (90 s rest), Bench Press 3×10 (75 s), Plank 3×45 (45 s).

**`challenges` (4):** First workout (+50 XP, target 1), Five workouts (+150 XP, target 5), Keep the streak (+250 XP, target 7), Hydration hero (+75 XP, target 2,500 ml) — see 6.12. They are seeded on database creation and also re-seeded idempotently (`INSERT OR IGNORE`) on every open, so databases created before the challenges existed still get them.

**Not seeded:** `scheduled_workouts`, `workout_history`, `calorie_logs`, `water_logs`, `daily_stats`, `user_challenges` — they start empty and fill as the app is used (scheduling from the calendar, completing workouts, logging meals and water).

### Planned seed data (target, not implemented)

**User enrichment:** the seeded "Athlete" row gets weight 72, height 178, streakDays 3 — matching the mockup profile.

**Mockup-matching content:** the seeded sample content differs from the mockup screenshots (different plan and workout names, different sets/reps). To make the app look exactly like the mockups, adjust `SampleFitnessData`: add the mockup plans (Core Foundation, Full Body Strength, Cardio Starter, Morning Yoga Flow, HIIT Basics), the mockup exercises including timed (Plank 3×30 s) and per-side (Dumbbell row) values, and the "Full Body Strength" routine (Squat 3×12, Push-up 3×10, Dumbbell row 3×12/side, Glute bridge 3×15, Dead bug 3×12, Plank 3×30 s — warm-up 5 min, cool-down 3 min).

**Scheduled workouts:** a few around today (for example a workout today at 18:00, rest tomorrow, Core Blast the next day at 18:00, Morning Yoga Flow the day after at 08:00) so the calendar and Home look populated. Generate them relative to the current date.

**Logs and stats:** calorie logs (e.g. Avocado Toast 420 kcal, Chicken Salad 350 kcal, reaching ~1,240 kcal), water logs (500 + 250 + 500 + 250 ml = 1,500 ml), and daily stats with steps for the last 7 days (varied values) so the weekly chart is not empty. The Calories screen's meal presets already provide quick ways to create calorie logs without seeding.

**Challenges and achievements:** see 6.12.

---

## 8. Business Rules

All of these are **[DECISION]** unless the mockup or doc states them. They are simple on purpose; put them in `domain/` so they are easy to change.

| Rule | Definition |
|---|---|
| **Active day** | A day counts as active if the user completed at least one workout, or logged at least one water entry, or reached 5,000 steps. |
| **Streak** | `streakDays` = number of consecutive active days ending today (or yesterday, if today has no activity yet). Recompute from data on app start and after each activity. The source model defines the streak as "days in a row using the app", while the functionality doc says "days in a row with activity"; this rule follows the latter. |
| **Workout XP** | `round(actualMinutes × 8)`. For Core Blast (15 min) this gives 120 XP, matching the mockup. |
| **Water XP** | +50 XP on the first water log of each day. |
| **Challenge progress** | STEPS: today's steps. STREAK_DAYS: current streak. WORKOUTS: completed workouts. WATER_ML: today's water. DISTANCE_KM: total outdoor distance. A challenge completes when `progressCurrent >= targetValue`; then set `isCompleted`, award `rewardXp` once, and insert an `ActivityEvent`. DAILY challenges reset at midnight (check on app start and in a daily `DailyResetWorker`). |
| **Calories burned for a workout** | `estimatedCalories × actualMinutes / estimatedDuration` |
| **Macro kcal display** | carbs × 4, protein × 4, fat × 9 |
| **Calorie percent** | `consumed / dailyCalorieGoal`, capped at 100% for the ring |
| **Water percent** | `consumed / dailyWaterGoal`, capped at 100% for the ring |

**As implemented:** the rules live in `domain/` — `ActivityRules` (workout XP = minutes × 8, first-water-log +50 XP, workout calorie scaling), `StreakCalculator` (pure function over active-day indices), `DayCalculator` (Calendar-based local-day helpers; `java.time` is unavailable on minSdk 24 without desugaring), `ChallengeCatalog` (challenge id → metric mapping) and `DailyTotals`. `ProgressService` applies them: `TrainingRepository.completeWorkout` awards workout XP and scales burned calories with the actual duration; `WaterRepository.addWater` awards +50 XP on the first log of the day and refreshes on every log and delete; `FitnessHubApplication` refreshes streak and challenges once at app start. XP is added through the atomic `UserDao.addXp` increment query. **Deviations:** active days currently count completed workouts and water logs only — the 5,000-step condition waits for the step counter; challenge rewards are awarded once via `user_challenges.isCompleted` with no `ActivityEvent` insert (the table does not exist); DAILY challenges and `DailyResetWorker` are deferred for the same reason; the `ChallengeMetric` enum is mapped in code (`ChallengeCatalog`) because the `challenges` table has no metric column.

**Steps:** read `Sensor.TYPE_STEP_COUNTER` (needs the `ACTIVITY_RECOGNITION` runtime permission on Android 10+). The sensor returns steps since boot, so store a daily baseline (in `DataStore` or `DailyStats`) and compute `today = current − baseline`. If the device has no step sensor (including most emulators), keep the seeded values and add a hidden debug button, or a long-press on the Steps card in debug builds, to add steps.

---

## 9. Media, Animation, Camera and Location (the project-requirement features)

### 9.1 Images (R5): at least 12, target 15+

Bundle as WebP/JPEG in `res/drawable-nodpi/` (keep each under about 200 KB). Load them with Coil `AsyncImage` or `painterResource`. The mockups use real photos, so you need to supply royalty-free images (for example from Unsplash or Pexels) or generate them.

| # | Use | Count |
|---|---|---|
| 1 | Plan thumbnails: Core Foundation, Full Body Strength, Cardio Starter, Morning Yoga Flow, HIIT Basics | 5 |
| 2 | Workout hero images (Full Body Strength, Core Blast, Quick HIIT, Yoga) | 4 |
| 3 | Meal photos: avocado toast, chicken salad, plus 2 more | 4 |
| 4 | Achievement badge art (optional, Material icons are acceptable) | 0 to 4 |
| 5 | App launcher icon (not counted) | n/a |

That makes **13 required plus up to 4 optional**, so at least 12 and ideally 15+. Use the meal photos in the calorie log and quick-add as well.

### 9.2 Video (R6)

- Put one short clip (5 to 15 seconds, under 10 MB, MP4 H.264) at `res/raw/plank_demo.mp4` (or similar).
- Play it with Media3 ExoPlayer inside a composable wrapping `PlayerView` in `AndroidView`.
- **Where:** a "Watch demo" button in Workout Details and in the Workout Session opens a bottom sheet or dialog with the player.
- The controls show play/pause and a seek bar (use the default controller).
- Create the player in a `remember` / `DisposableEffect` and call `release()` on dispose. Pause on `ON_PAUSE` through a lifecycle observer.

### 9.3 Audio (R7)

- Put at least 2 files in `res/raw/`:
  - `rest_end_beep.mp3` (short, 1 to 2 s) plays when a rest countdown finishes in the Workout Session.
  - `workout_music.mp3` (royalty-free, 1 to 3 min, looping) plays as optional background music in the session, with a visible **music on/off** toggle.
- Wrap `MediaPlayer` in a small `AudioPlayerController` class (play, pause, stop, release). Use `SoundPool` for the short beep if you prefer.
- Release players when the session screen leaves composition.

### 9.4 Animation (R8): do at least 3

1. **Water ring:** animate the percentage with `animateFloatAsState` (from the old value to the new one over about 600 ms) when a water amount is added.
2. **Weekly steps bars:** bars grow from 0 to their value on first display (`Animatable` or `animateFloatAsState` with `tween`).
3. **"Food added!" check:** the circle scales in and the check fades in (`AnimatedVisibility` with `scaleIn + fadeIn`, or a `spring` scale).
4. **Rest countdown ring** in the Workout Session (an `Animatable` going from 1f to 0f over `restTimeSeconds`).
5. Optional: animated progress bars in Challenges, and `AnimatedContent` for numbers changing.

### 9.5 Take a photo and add it to the media collection (R9)

**UI [NEW]:** the Progress screen has a "Progress Photos" section (thumbnails, "See all", and an "Add photo" button). The `media_gallery` screen shows a 3-column grid of `MediaItem` thumbnails and a floating button "Take photo" (and, optionally, "Record video"). Tapping a thumbnail opens a full-screen viewer. For videos, it plays the clip with the same ExoPlayer composable. A long-press or a viewer button offers delete (remove the DB row and the file).

**Implementation:**

1. Create the file in app-specific storage: `context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)` (or `filesDir/media`). Use a name like `IMG_{timestamp}.jpg`.
2. Expose it with a `FileProvider` (`<provider>` in the manifest and an `xml/file_paths.xml`) and get a `content://` Uri.
3. Launch `rememberLauncherForActivityResult(ActivityResultContracts.TakePicture())` with that Uri (or `CaptureVideo()` for video).
4. On success, insert a `MediaItem` (uri, type, createdAt). If location permission is granted, also store the last known latitude and longitude (this ties into R10).
5. The gallery observes `MediaDao.getAll(userId): Flow<List<MediaItem>>`, so the new photo shows up automatically.

**Permissions:** if the manifest declares `android.permission.CAMERA`, you must request it at runtime before launching the camera. If it does not declare it, the system camera app handles the capture and no permission is needed. **Recommended: do not declare CAMERA**, and add `<uses-feature android:name="android.hardware.camera" android:required="false" />`.

**Optional:** let the user attach a meal photo in Add Food (sets `CalorieLog.imageUri`) using the same helper.

### 9.6 Geolocation (R10): Outdoor Walk/Run tracker **[NEW]**

**UI (`outdoor_tracker`):** a screen reached from Training. Back arrow, title "Outdoor Activity". A map-style preview area, live stats cards (Distance in km, Time, Pace), and a big Start / Stop button. On Stop, a summary card ("Activity saved! 2.4 km · 18 min · +XP") and the session is saved to `workout_history`.

**Implementation:**

- Request `ACCESS_FINE_LOCATION` (and `ACCESS_COARSE_LOCATION`) at runtime, with a short rationale shown before the system dialog. Handle denial gracefully (show an explanation and a button to open app settings).
- `LocationTracker` exposes `callbackFlow<Location>` over `FusedLocationProviderClient.requestLocationUpdates` (`PRIORITY_HIGH_ACCURACY`, interval about 2 s, min distance about 5 m). Drop points with accuracy worse than about 30 m.
- Accumulate points in the ViewModel's state. Distance = the sum of Haversine distances between consecutive points (`RouteMath`).
- **Route display, keep it simple and key-free:** draw the route as a polyline on a Compose `Canvas`, scaled to the bounding box of the points. This needs no Google Maps API key. *Optional upgrade:* `osmdroid` (no key) or Maps Compose (needs a key) for a real map.
- Track only while the screen is open (foreground only). No background location, no foreground service, which keeps the permission story simple. Show a note: "Keep the screen on while tracking" and set `FLAG_KEEP_SCREEN_ON` on this screen.
- On Stop: serialize points to JSON into `routeJson`, store `distanceMeters`, duration and calories (rough estimate, for example 60 kcal per km), award XP (for example 10 XP per km), and update DISTANCE_KM challenges.
- **Second, tiny geolocation feature (optional):** a "Find gyms nearby" button that fires an `Intent(ACTION_VIEW, Uri.parse("geo:0,0?q=gym"))`.
- Geotag photos taken in the media gallery (see 9.5) when permission is already granted.

---

## 10. Notifications and Reminders

- Create a notification channel on app start. Request `POST_NOTIFICATIONS` (Android 13+) only when the user turns a reminder toggle on.
- **Water reminders:** `PeriodicWorkRequest` (WorkManager) or chained `OneTimeWorkRequest`s that post a notification every 2 hours between 08:00 and 20:00 (skip firing outside the window). Cancel the work when the toggle is turned off. Note that WorkManager's minimum periodic interval is 15 minutes, so 2 hours is fine, but exact timing is not guaranteed; that is acceptable.
- **Training reminders:** when the toggle is on, schedule a one-time worker for each future `ScheduledWorkout` (for example 30 minutes before `scheduledAt`). Reschedule when a workout is added, changed or removed.
- Tapping a notification opens the app (water goes to `calories/water-tracker`, training goes to `training/details/{workoutId}`).

---

## 11. First-Run Behavior

1. `FitnessHubDatabase.getInstance` builds Room with the `DefaultDataSeeder` callback, which inserts the user and its settings row when the database is created (see section 7).
2. There are no onboarding screens, so the app opens directly on **Hello!** (`home/main`).
3. The default user id is the constant `DefaultUser.ID`.

---

## 12. Conflicts, Gaps and Decisions: Quick Review List

Change any of these if you disagree; the rest of the spec assumes the decisions shown.

**Post-implementation update:** the implemented code is the source of truth. Rows marked *implemented* reflect what shipped; rows marked *deferred* describe target designs that are not built yet.

| # | Topic | Source says | Decision |
|---|---|---|---|
| 1 | Calorie goal field name | `dailyCalorie` vs `dailyCalorieGoal` | `dailyCalorieGoal` |
| 2 | Units | One `unitsSystem` field vs three dropdowns in the mockup | Single `units_system` column (`metric`/`imperial`) — implemented |
| 3 | Font size default | "medium" vs mockup "System" | Stored `"medium"`, shown as "Default" — implemented |
| 4 | Training reminders default | true vs mockup "Off" | **true** (On) — implemented |
| 5 | Screen timeout | "set auto turn-off time" vs an on/off toggle | Dropped — no such row in the implemented Settings |
| 6 | Cool-down field | "description of rests between exercises" | Treated as a cool-down description |
| 7 | `activeCalories` | "consumed calories" | Burned calories |
| 8 | Streak | "days using the app" vs "days with activity" | Days with activity (rule in section 8) |
| 9 | Body part / equipment labels | Mockup shows Chest, Back, Glutes, Mat; enums do not have them | Map onto existing enums (6.4) |
| 10 | Plan type HIIT | Enum has it; the Plans mockup has no HIIT chip | Add a HIIT chip |
| 11 | Ordering in a workout | No order column | Deferred — no `orderIndex` yet |
| 12 | Timed / per-side exercises | Plank "30 seconds", Dumbbell row "/ side" | Deferred — no `isTimed` / `perSide` yet |
| 13 | Meal type | Mockup has meal chips | Deferred — no `mealType` yet |
| 14 | Challenge metric | No way to know what a challenge counts | Deferred — no `metric` / `resetPeriod` yet |
| 15 | Achievements | In the mockup, absent from the model | Deferred — no `achievements` / `user_achievements` tables yet |
| 16 | Recent Activity with XP | In the mockup, no source table | Deferred — no `activity_events` table yet |
| 17 | Media collection and geolocation | Required by the project, not in the mockups or model | Deferred — no `media_items` yet; the screens in 9.5 and 9.6 remain planned |
| 18 | Workout session screen | Referenced but not designed | Minimal design in 6.6 |
| 19 | XP values | Mockup shows +120, +80, +50 with no rules | Rules in section 8 (the mockup's +80 for a 45-minute yoga session does not fit any simple formula, so treat it as sample data) |
| 20 | Name field | Greeting uses a name, no field to edit it | Added to Personal Data |
| 21 | Personal Data save | No save button | Autosave with validation |
| 22 | Mockup dates | Calendar shows October 2026, "today" = 21st | Use the real current date; the mockup is static |
| 23 | Plans screen vs Training "Recommended Plans" | Training lists a yoga plan; the Plans mockup does not show it | Seed includes a yoga plan in both places |
| 24 | Home CALORIES card | Not stated whether eaten or burned | Calories **consumed** (1,240 on Home equals 1,240 on Calories) |
| 25 | Composite PK on `workout_exercises` | An exercise cannot appear twice in a workout | Kept as in the source |

---

## 13. Suggested Build Order for the Agent

Build in this order. Each milestone should compile and run before starting the next.

1. **Skeleton:** project, dependencies, theme, `AppNavHost` with the 5-tab bottom bar and placeholder screens.
2. **Data layer:** entities, enums, DAOs, `FitnessHubDatabase`, seeder, repositories. Add a quick DAO instrumented test or a debug log of seeded counts.
3. **Static-ish screens with real data:** Home, Training, Plans, Exercise Library, Workout Details (read-only flows from Room).
4. **Interactive tracking:** Water Tracker, Calories, Add Food, Food Added, Personal Data, Settings (including units, language, font size).
5. **Scheduling and calendar:** Training Calendar, Schedule Workout dialog, Add to Plan.
6. **Workout Session** plus completion logic (history, XP, streak, challenges, achievements), then Progress and Challenges screens.
7. **Media:** images everywhere, video player, audio player, animations.
8. **Camera and gallery** (R9).
9. **Location and outdoor tracker** (R10), then **steps** and **notifications/reminders**.
10. **Polish:** empty states, permission-denied states, rotation/process-death checks (state in the ViewModel, `rememberSaveable` for UI-only state), final pass against the checklist below. (No translations — the app is English-only for now.)

---

## 14. Final Acceptance Checklist

- [ ] Runs on an Android device or emulator (minSdk 24)
- [ ] All UI is Jetpack Compose; one ViewModel per screen; no DAO access from composables (MVVM)
- [ ] Data persists across app restarts (Room); all 14 mockup screens exist and look like the mockups
- [ ] Bottom navigation has 5 tabs and is visible on every screen; the active tab follows the destination hierarchy (child screens highlight their parent tab); all routes in section 4 work, with correct back behavior
- [ ] At least 12 bundled images are displayed
- [ ] At least 1 video plays inside the app
- [ ] At least 1 audio file plays inside the app
- [ ] At least 1 visible animation (3 or more implemented)
- [ ] User can take a photo (or video) and see it in the media gallery after restarting the app
- [ ] Location is used: outdoor tracking records a route and distance (permission denial handled)
- [ ] Settings (language, font size, units, reminders) take effect
- [ ] "Clear all statistics" works and asks for confirmation
- [ ] No crashes when permissions are denied (camera, location, notifications, activity recognition)
