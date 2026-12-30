# TurnWise: Smart Queue App

**Name:** Munaza Manzoor | **Reg No:** 24-ARID-1059 | **Class:** BSSE 5-B Morning
**Course:** Mobile App Development (Android, Java + XML)

TurnWise is a queue management app. Visitors take a digital token and track their
turn instead of waiting in line. This repository contains **Assignment 2**:
the common screens of the app, with simulated authentication.

## Implemented features

- Splash screen with logo, name and tagline, then automatic move to Login
- Login with email and password validation, plus Register and Forgot Password links
- Register with name, email, password and confirm password validation
- Forgot Password: simulated recovery (no real email is sent)
- Reset Password: new password and confirm password validation
- Dashboard (Home): live queue summary and a grid of module cards, each with an icon and text
- Profile: user information and a Logout option with a confirmation dialog

## Technical points

- Layouts: LinearLayout, GridLayout, ConstraintLayout
- Input controls for text, email and password (with show/hide password)
- Default and alternative resources: `strings.xml` and night-mode colors (`values-night`)
- Button clicks and input validation on every form
- Explicit Intents to move between Activities
- Material Design components with a consistent theme in light and dark mode

## Navigation flow

Splash -> Login
Login -> Register -> (back to Login)
Login -> Forgot Password -> Reset Password -> (back to Login)
Login -> Dashboard -> Profile -> Logout (confirmation) -> Login

## Demo accounts (hardcoded)

- **Queue user:** `user@turnwise.com` / `123456`
- **Doctor portal (Dr. Ahmed):** `doctor@turnwise.com` / `123456`

Sign in with the doctor account to open the doctor dashboard and manage the seeded
**Dr. Ahmed, Room 1** queue. Use the queue-user account to return to the token-taking portal.

## How to run

1. Open the project in Android Studio.
2. Wait for the Gradle sync to finish.
3. Run on an emulator or a real Android phone (Android 8.0 or newer).

## Viva preparation

See the [TurnWise Viva Guide](docs/TurnWise_Viva_Guide.md) for the file-by-file
architecture, assignment mapping, demo flow, and sample viva questions.



## Assignment 3: new features

- **Adapter:** custom RecyclerView adapter (`QueueAdapter`) showing queues as cards
- **Data source:** internal SQLite database (`DbHelper`) with sample queues, add/edit/delete/update
- **Options menu:** role-based queue management, sync, Profile, and Logout
- **Context menu:** long-press a queue for Edit / Delete
- **Popup menu:** three-dots button on each queue: View details, Take token, Open/close
- **Tab navigation:** All / Open / Closed tabs (TabLayout + ViewPager2 + Fragments)
- **Navigation drawer:** Dashboard, All Queues, Open Queues, Profile, About, Logout

### Navigation flow
Login -> Dashboard -> Browse / Take Token -> Queues screen (tabs + drawer)
Drawer -> Dashboard | All Queues | Open Queues | Profile | About | Logout

## Assignment 4: offline data, cloud REST sync, and WebView

Assignment 4 adds the following features while preserving the Assignment 2 and 3 app flow:

- **SharedPreferences:** remembers the selected queue tab and the most recent successful sync time.
- **SQLite offline copy:** queue data remains available from `DbHelper` while the device is offline.
- **Network detection:** the app checks connectivity before attempting a REST request.
- **Firebase REST sync:** plain HTTP calls download and upload queue data through Firebase Realtime Database. No Firebase SDK or `google-services.json` is used.
- **Options menu sync:** `Sync from cloud` replaces the SQLite copy with cloud data. `Backup to cloud` uploads the SQLite copy.
- **Postman API tests:** `docs/TurnWise_API.postman_collection.json` contains the five required requests.
- **Mini browser:** a WebView with address bar, Back, Forward, Google, loading progress, and an app-local HTML page.
- **Local WebView page:** `app/src/main/assets/turnwise.html` demonstrates JavaScript and a wait-time calculator.

### Firebase setup

1. Create a Firebase project and enable **Realtime Database** in test mode.
2. Set database rules to allow read and write while the assignment is being demonstrated.
3. Copy the database URL, for example `https://YOUR-PROJECT-default-rtdb.firebaseio.com`.
4. Replace `BASE_URL` in [CloudApi.java](app/src/main/java/com/example/turnwise/CloudApi.java).
5. In Postman, import [TurnWise_API.postman_collection.json](docs/TurnWise_API.postman_collection.json), set the `baseUrl` collection variable to the same URL, and run the requests.

Do not leave an open test database or private data in a public project after submission.

### Assignment 4 navigation and test flow

Login -> Dashboard -> Queues:

- Use `...` -> `Sync from cloud` to download cloud queues.
- Close and reopen the app to verify that the last tab and last sync time persist.
- Enable airplane mode, reopen Queues, and verify that SQLite data remains visible.
- Add or edit queues offline, then enable internet and use `...` -> `Backup to cloud`.
- Open the drawer -> `Mini Browser`.
- Use `My page` for the bundled HTML or `Google` for a real HTTPS website.

### Postman collection

The collection is stored in [docs/TurnWise_API.postman_collection.json](docs/TurnWise_API.postman_collection.json). It includes:

1. `PUT /queues.json`
2. `GET /queues.json`
3. `PATCH /queues/q1.json`
4. `POST /queues.json`
5. `DELETE /queues/q3.json`

### Main files changed for Assignment 4

- [AppPrefs.java](app/src/main/java/com/example/turnwise/AppPrefs.java): SharedPreferences storage.
- [NetworkUtil.java](app/src/main/java/com/example/turnwise/NetworkUtil.java): connectivity check.
- [CloudApi.java](app/src/main/java/com/example/turnwise/CloudApi.java): Firebase REST GET and PUT calls.
- [SyncManager.java](app/src/main/java/com/example/turnwise/SyncManager.java): background sync and SQLite integration.
- [DbHelper.java](app/src/main/java/com/example/turnwise/DbHelper.java): added `replaceAll(...)` for downloaded data.
- [QueuesActivity.java](app/src/main/java/com/example/turnwise/QueuesActivity.java): sync menu actions, remembered tab, last-sync subtitle, and offline indication.
- [BrowserActivity.java](app/src/main/java/com/example/turnwise/BrowserActivity.java): WebView implementation.
- [activity_browser.xml](app/src/main/res/layout/activity_browser.xml): browser controls and WebView layout.
- [turnwise.html](app/src/main/assets/turnwise.html): bundled local web page.
- [turnwise_a4_strings.xml](app/src/main/res/values/turnwise_a4_strings.xml): Assignment 4 labels and messages.
- [menu_options.xml](app/src/main/res/menu/menu_options.xml): added cloud sync actions.
- [menu_drawer.xml](app/src/main/res/menu/menu_drawer.xml): added Mini Browser navigation.

## Queue module

The queue module is fully connected across the dashboard, SQLite, tabs, dialogs, and cloud sync:

- Registration lets the account choose the **Queue user** or **Doctor** portal.
- Queue users can browse all queues, view details, and take tokens; their active queue tokens appear on the dashboard and are saved per account.
- Doctors can create queues and manage only queues they own, including editing, deleting, and opening or closing them.
- All, Open, and Closed tabs show all queues for users and only owned queues for doctors.
- New queues are assigned to the signed-in doctor and appear in **My Queues**; older unassigned sample queues still match by queue name.
- RecyclerView cards with details, edit/delete, and status menus.
- Navigation drawer access to All, Open, and Closed queues.
- SQLite persistence, queue ownership, and Firebase REST backup/download for offline access.
- Network-state feedback and the last successful sync time.
