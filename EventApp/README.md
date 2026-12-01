# 🎪 EventApp — Event Management Android Application

[![Android Build](https://img.shields.io/badge/Android-Java%20%7C%20XML-3DDC84?style=flat&logo=android)](https://developer.android.com/)
[![Backend](https://img.shields.io/badge/Backend-Python%20Flask-000000?style=flat&logo=flask)](https://flask.palletsprojects.com/)
[![Database](https://img.shields.io/badge/Database-MySQL-4479A1?style=flat&logo=mysql)](https://www.mysql.com/)
[![Networking](https://img.shields.io/badge/Networking-Retrofit2%20%7C%20Gson-220000)](https://square.github.io/retrofit/)

**EventApp** is a full-stack, production-ready Event Management Android application built using **Java** and **XML** with Material Design 3 guidelines. The application connects to a **Python Flask** REST API backend and a **MySQL** relational database over a local network.

---

## 🌟 Key Application Features

### 1. 🔐 Authentication & Session Persistence
* **User Login & Registration**: Account creation with hashed password security on MySQL backend.
* **Session Manager**: Automatic session restoration via Android `SharedPreferences`, avoiding re-login on app launch.

### 2. 🗂️ Navigation Drawer Architecture
* **Side Navigation Menu**: Quick access to 7 core app modules:
  1. 🎪 **Events** (Event Dashboard)
  2. 📋 **Tasks** (Task Tracker)
  3. 💰 **Contributions** (Financial Ledger)
  4. 📦 **Resources** (Inventory & Equipment)
  5. 📸 **Media** (Photo & Video Gallery)
  6. 📜 **Activities** (Real-Time User Action Timeline)
  7. ⚙️ **Settings** (Profile View/Edit, Network Tester & App Preferences)

### 3. 🎪 Event Management (Dashboard)
* **3-Layer Card Hierarchy**: Displays event title, date range, event type badge, and organizer.
* **Full CRUD Operations**: Create, edit, and delete events.
* **Interactive Date/Time Pickers**: Uses combined `DatePickerDialog` + `TimePickerDialog` to prevent manual date string entry.
* **Event Types**: Dropdown support for Weddings, Conferences, Birthdays, Meetings, Concerts, Parties, and Custom events.

### 4. 📋 Task Tracking Module
* **Event Isolation**: Select any created event to manage its specific tasks.
* **Status Badges**: Visual tracking for `TODO`, `IN_PROGRESS`, and `DONE`.
* **Quick Status Toggle**: Single-tap icon action to switch task status between Todo and Done.
* **Task Actions**: Complete inline editing and deletion support.

### 5. 💰 Contributions & Financial Ledger
* **Outsider vs. Registered User Logic**:
  * Checkbox to select registered app users or enter external contributor names manually.
* **Decimal Currency Support**: Configurable currency formatting with default `PKR` (or USD/EUR/GBP).
* **Payment Verification Workflow**: Mark payment entries as `VERIFIED` or `UNVERIFIED` with single-tap verification icons.

### 6. 📦 Resource & Inventory Management
* **Item Allocation**: Track physical items needed for an event (e.g. Chairs, Microphones, Tables, Tents).
* **Quantity & Units**: Custom units support (e.g., `pcs`, `kg`, `sets`).
* **Status Toggling**: Toggle resource state between `NEEDED` and `PROVIDED`.

### 7. 📸 Media Uploads & Gallery
* **Gallery Image & Video Picker**: Picks media files directly from Android device gallery using `ActivityResultLauncher`.
* **Multipart HTTP File Uploads**: Sends binary files via Retrofit `@Multipart` endpoints to the Flask server.
* **Server Image Rendering**: Uses **Glide** image loader to display photos and video thumbnails directly from server URLs (`http://192.168.100.68:5000/uploads/...`).

### 8. 📜 Real-Time Activity Logger
* **Automated Interaction Logging**: Automatically records every user interaction (login, event creation, task edits, contribution verification, profile updates) with precise timestamps (`yyyy-MM-dd HH:mm:ss`).
* **Persistent History Buffer**: Preserves activity history locally so the user can inspect their full action history.
* **Clear Log History**: Option to wipe the activity timeline log.

### 9. ⚙️ Profile & App Settings
* **Dual-Mode Profile Card**: Seamless toggle between **View Mode** and **Edit Mode** for user details (Name, Contact Number, Address, Email, User ID).
* **Network Connectivity Tester**: Taps `/api/ping` on the Flask server to test local Wi-Fi backend connection status in real-time.
* **Dark Theme Toggle**: Instant app theme switching via `AppCompatDelegate`.
* **Security & Session Control**: Clear local app cache and log out with confirmation dialogs.

---

## 🗄️ Database Schema & Entity Relationships

The Flask backend connects to a MySQL database structured around the following relational entities:

```
                  ┌──────────────┐
                  │     USER     │
                  └──────┬───────┘
                         │ 1
                         │
                         │ N
                  ┌──────┴───────┐
                  │    EVENT     │
                  └──────┬───────┘
                         │
        ┌──────────┬─────┴──────┬──────────┐
        │ 1        │ 1          │ 1        │ 1
        │          │            │          │
        │ N        │ N          │ N        │ N
 ┌──────┴───┐ ┌────┴─────┐ ┌────┴─────┐ ┌──┴────────┐
 │   TASK   │ │CONTRIB.  │ │ RESOURCE │ │PICTURE/VID│
 └──────────┘ └──────────┘ └──────────┘ └───────────┘
```

### Entity Specifications

1. **`USER`**: `id` (PK), `name`, `contact`, `email` (Unique), `password` (Hashed), `address`, `created_at`.
2. **`EVENT`**: `id` (PK), `title`, `owner_id` (FK → `USER.id`), `start_date`, `end_date`, `type_of_event`, `created_at`.
3. **`TASK`**: `id` (PK), `event_id` (FK → `EVENT.id`, CASCADE), `title`, `assigned_to` (Nullable FK → `USER.id`), `status` (`'todo'`, `'in_progress'`, `'done'`), `deadline`, `created_at`.
4. **`CONTRIBUTION`**: `id` (PK), `event_id` (FK → `EVENT.id`, CASCADE), `contributor_name`, `contributor_contact`, `contributor_user_id` (Nullable FK → `USER.id`), `amount`, `currency`, `comment`, `verified_status` (`'verified'`, `'unverified'`), `paid_at`, `created_at`.
5. **`RESOURCE`**: `id` (PK), `event_id` (FK → `EVENT.id`, CASCADE), `name`, `quantity`, `unit`, `status` (`'needed'`, `'provided'`), `provider_name`, `provided_by` (Nullable FK → `USER.id`), `created_at`.
6. **`PICTURE` / `VIDEO`**: `id` (PK), `event_id` (FK → `EVENT.id`, CASCADE), `title`, `location_link`, `taken_by_user_id` (FK → `USER.id`), `captured_at`, `uploaded_at`.

---

## 📡 REST API Endpoint Reference

**Base Server URL**: `http://192.168.100.68:5000/`

| HTTP Method | API Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/ping` | Tests backend server connection |
| `POST` | `/api/login` | Authenticates user credentials |
| `POST` | `/api/signup` | Registers new user account |
| `GET` | `/api/profile/<user_id>` | Fetches user profile data |
| `PUT` | `/api/profile/<user_id>` | Updates user name, contact, and address |
| `GET` | `/api/events?user_id=<id>` | Fetches events created by logged-in user |
| `POST` | `/api/events` | Creates new event |
| `PUT` | `/api/events/<event_id>` | Updates event details |
| `DELETE` | `/api/events/<event_id>` | Deletes event and cascaded data |
| `GET` | `/api/events/<event_id>/tasks` | Fetches tasks for specific event |
| `POST` | `/api/events/<event_id>/tasks` | Creates task for event |
| `PUT` | `/api/tasks/<task_id>` | Updates task status or details |
| `DELETE` | `/api/tasks/<task_id>` | Deletes task |
| `GET` | `/api/events/<event_id>/contributions` | Fetches event contributions |
| `POST` | `/api/events/<event_id>/contributions` | Records contribution entry |
| `PUT` | `/api/contributions/<id>/verify` | Verifies contribution payment |
| `GET` | `/api/events/<event_id>/resources` | Fetches event resources |
| `POST` | `/api/events/<event_id>/resources` | Adds new resource item |
| `PUT` | `/api/resources/<id>/status` | Toggles resource status (`needed`/`provided`) |
| `POST` | `/api/events/<id>/upload/<type>` | Multipart upload for pictures/videos |

---

## 🛠️ Project Tech Stack & Libraries

### Android Architecture
* **Language**: Java 11
* **UI Layouts**: Android XML Layouts, Material Design 3, Constraints, Cards, Drawers
* **Networking**: Retrofit 2.11.0, Gson Converter, OkHttp 4.12.0 Logging Interceptor
* **Image Loading**: Glide 4.16.0
* **List Component**: RecyclerView, CardView, Custom Adapters & Item Touch Listeners
* **Local Persistence**: SharedPreferences & Gson Serializer

### Backend & Database
* **Framework**: Python 3.x with Flask
* **Database Driver**: `mysql-connector-python`
* **Security**: `werkzeug.security` password hashing (`generate_password_hash`, `check_password_hash`)

---

## 📂 Code Structure & Package Organization

```
app/src/main/java/com/example/eventapp/
├── api/
│   ├── ApiClient.java              # Retrofit Singleton Client
│   └── ApiService.java             # REST Endpoint Interface
├── models/
│   ├── User.java                   # User entity model
│   ├── Event.java                  # Event entity model
│   ├── Task.java                   # Task entity model
│   ├── Contribution.java           # Contribution entity model
│   ├── Resource.java               # Resource entity model
│   ├── Picture.java / Video.java   # Media entity models
│   ├── ActivityLog.java            # Activity log entry model
│   └── Responses...                # API Wrapper Response models
├── adapters/
│   ├── EventAdapter.java           # Dashboard Event RecyclerView Adapter
│   ├── TaskAdapter.java            # Task List RecyclerView Adapter
│   ├── ContributionAdapter.java    # Contribution List RecyclerView Adapter
│   ├── ResourceAdapter.java        # Resource List RecyclerView Adapter
│   ├── MediaAdapter.java           # Media Grid RecyclerView Adapter
│   └── ActivityLogAdapter.java     # Timeline Logs RecyclerView Adapter
├── fragments/
│   ├── EventsFragment.java         # Event Dashboard Screen
│   ├── TasksFragment.java          # Task Management Screen
│   ├── ContributionsFragment.java  # Contributions Ledger Screen
│   ├── ResourcesFragment.java      # Inventory/Resources Screen
│   ├── MediaFragment.java          # Media Upload & Gallery Screen
│   ├── ActivitiesFragment.java     # Activity Timeline History Screen
│   └── SettingsFragment.java       # User Profile & App Settings Screen
├── utils/
│   ├── SessionManager.java         # SharedPreferences User Session
│   ├── DateTimePickerHelper.java   # Combined Date & Time Picker Dialog
│   └── ActivityLogger.java         # Activity Timeline Persistence Utility
├── LoginActivity.java              # Authentication Login Screen
├── SignupActivity.java             # Account Registration Screen
└── MainActivity.java               # Root Drawer Navigation Controller
```

---

## 🚀 Setup & Installation Instructions

### Prerequisites
1. **Android Studio** (2023.1+ or newer) with JDK 11+.
2. **Python 3.8+** with Flask installed.
3. **MySQL Server** (XAMPP, WAMP, or standalone MySQL Server).

### 1. Database & Backend Setup
1. Create a MySQL database named `eventapp_db`.
2. Run the table schema SQL script to set up `user`, `event`, `task`, `contribution`, `resource`, `picture`, and `video` tables.
3. Start the Flask backend server:
   ```bash
   python app.py
   ```
4. Verify server running on `http://192.168.100.68:5000/`.

### 2. Android App Compilation
1. Open the project folder `EventApp` in **Android Studio**.
2. Perform a **Gradle Sync**.
3. Run the app on an Android Emulator or physical device connected to the same Wi-Fi network.

---

## 📄 License
This project is licensed under the MIT License - see the `LICENSE` file for details.
