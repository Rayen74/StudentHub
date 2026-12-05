# StudentHub — Native Android Academic Productivity Application

**StudentHub** is a native Android application engineered to help university students manage their academic life, track courses, organize tasks, monitor productivity with interactive charts, and secure their account data using modern security practices.

---

## 🌟 Key Features & Technical Highlights

### 1. 🛡️ Security & Data Integrity (Axis 2)
- **BCrypt Password Hashing (`cost = 12`)**: Offloaded to background `ExecutorService` threads in `LoginActivity` and `RegisterActivity` to prevent UI thread blocking.
- **BaseActivity & 3-Minute Background Inactivity Auto-Logout**: Centralized session validation (`BaseActivity.java`). Automatically logs out the user and redirects to Login if the app remains in the background for more than **3 minutes**.
- **Complete Back-Stack Clearing on Logout**: Uses `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK` to purge history and prevent using the physical back button to access authenticated screens after logging out.
- **Strict User Ownership Enforcement**: SQLite queries in `DatabaseHelper.java` strictly scope subjects and tasks to the authenticated `user_id`. Task creation/modification verifies subject ownership before execution.
- **Explicit SQLite Transactions**: Complex multi-query writes and cascade deletions wrap in atomic `beginTransaction()`, `setTransactionSuccessful()`, and `endTransaction()` blocks with `SQLiteConstraintException` handling.

### 2. 📊 Academic Dashboard & Custom Interactive Charts
- **Time-Based Greeting**: Dynamic greeting based on current time of day (*Good morning*, *Good afternoon*, *Good evening*).
- **SQLite Real-Time Statistics Grid**: 4 live counter cards calculating Total Tasks, To Do, In Progress, Completed, and Overdue tasks.
- **Donut Task Progress Chart (`DonutChartView.java`)**: Custom interactive canvas view rendering completion percentages, status breakdown, and touch legend filtering.
- **Weekly Productivity Bar Chart (`WeeklyProductivityChartView.java`)**: 7-day rolling bar chart tracking daily task completions based on `completed_at` timestamps.
- **Priority Distribution Chart (`PriorityDistributionChartView.java`)**: Horizontal bar chart breaking down unfinished tasks by priority (*High*, *Medium*, *Low*).
- **Upcoming Deadlines List**: Nearest upcoming tasks ordered by due date.

### 3. 📚 Subject Management Module (Matières)
- Full CRUD lifecycle (Create, Read, Update, Delete) for academic courses.
- Course Details Screen (`SubjectDetailsActivity`): Displays teacher, description, and associated task statistics (Total, Completed, Remaining).
- Safe cascade deletion: Displays a confirmation dialog indicating the exact number of tasks that will be deleted.

### 4. 📋 Task Management Module (Tâches)
- **Status Lifecycle**: `TODO` (Default), `IN_PROGRESS`, `COMPLETED`.
- **Status Immutability**: Tasks marked as `COMPLETED` are permanently locked at both the UI level and database layer.
- **Color-Coded Semantic Badges**:
  - **Status**: TODO (*Blue*), IN_PROGRESS (*Yellow/Orange*), COMPLETED (*Red*).
  - **Priority**: LOW (*Blue*), MEDIUM (*Yellow*), HIGH (*Red*).
- **Interactive Action Buttons**: Direct card buttons for View (Eye `ic_eye`), Edit (Pen `ic_pen`), and Delete (Trash `ic_trash`).
- **Real-Time Search & Filtering**: Filter by status, priority, or search query. Material Date Picker integration for due dates.

### 5. 🎨 Reusable Header Fragment & Navigation Drawer
- **HeaderFragment (`fragment_header.xml` & `HeaderFragment.java`)**: Centralized top bar integrated across all 10 authenticated screens with `WindowInsetsCompat` status bar padding.
- **Controls**: Centralized Language Switcher (`🌐 FR / EN`) and Theme Switcher (`☀ Light / ☾ Dark`).
- **Hamburger Navigation Drawer (`DrawerLayout` & `NavigationView`)**: Side drawer featuring profile header (initials avatar, name, email) and unified navigation destinations.

### 6. 🌐 Internationalization (i18n) & Theming
- **100% String Parity**: 205 identical resource keys between `res/values/strings.xml` (French) and `res/values-en/strings.xml` (English).
- **Dynamic Locale Switching**: Powered by `AppCompatDelegate.setApplicationLocales()`.
- **Material 3 Light & Dark Mode**: Persistent theme settings preserved across app restarts.

---

## 📁 Project Architecture & Key Files

```text
app/src/main/java/com/example/studenthub/
├── BaseActivity.java                 # Base class enforcing session checks & 3-min background auto-logout
├── HomeActivity.java                 # Dashboard, SQLite stats, and interactive charts
├── HeaderFragment.java               # Shared header fragment (branding, language, theme controls)
├── SubjectsActivity.java             # Course list and subject management
├── AddSubjectActivity.java           # Subject creation & editing form
├── SubjectDetailsActivity.java       # Subject details and associated tasks breakdown
├── TasksActivity.java                # Task list, search, filter, and completion tracking
├── AddTaskActivity.java              # Task creation/editing form with Material Date Picker
├── TaskDetailsActivity.java          # Detailed task inspector
├── ProfileActivity.java              # User profile management & initials avatar
├── SecurityActivity.java             # Password update screen with current password verification
├── UserListActivity.java             # User directory and real-time email search
├── LoginActivity.java                # Authentication screen (background BCrypt execution)
├── RegisterActivity.java             # User registration form with validation
├── DatabaseHelper.java               # SQLiteOpenHelper (v6) with foreign keys & transaction safety
├── SessionManager.java               # SharedPreferences session, theme, and 3-min timeout manager
├── Subject.java                      # Subject entity model
├── Task.java                         # Task entity model
├── User.java                         # User entity model
├── TaskAdapter.java                  # RecyclerView adapter for tasks with action buttons
├── SubjectAdapter.java               # RecyclerView adapter for subjects
├── DonutChartView.java               # Custom canvas view for task completion donut chart
├── WeeklyProductivityChartView.java  # Custom canvas view for 7-day productivity bar chart
├── PriorityDistributionChartView.java# Custom canvas view for priority distribution chart
└── LottieFeedbackDialog.java         # Feedback dialog helper (welcome.json, success.json, error.json)
```

---

## 🗄️ Database Schema (`gestion_comptes.db` - Version 6)

- **`users`**: `id`, `nom`, `prenom`, `email`, `password_hash`, `created_at`
- **`subjects`**: `id`, `name`, `code`, `teacher`, `description`, `user_id` (FK ➔ `users.id` ON DELETE CASCADE)
- **`tasks`**: `id`, `title`, `description`, `due_date`, `priority`, `status`, `completed_at`, `subject_id` (FK ➔ `subjects.id` ON DELETE CASCADE), `user_id` (FK ➔ `users.id` ON DELETE CASCADE)

---

## 🚀 How to Build & Run

1. Open the project in **Android Studio**.
2. Sync the project with Gradle (`File > Sync Project with Gradle Files`).
3. Connect an Android device or start an Android Emulator (API 24+).
4. Run assemble and tests:
   ```bash
   ./gradlew assembleDebug testDebugUnitTest
   ```
5. Click **Run** (`Shift + F10`) to deploy to your device.
