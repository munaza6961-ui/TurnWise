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

## Demo account (hardcoded)

- Email: `user@turnwise.com`
- Password: `123456`

## How to run

1. Open the project in Android Studio.
2. Wait for the Gradle sync to finish.
3. Run on an emulator or a real Android phone (Android 8.0 or newer).



## Assignment 3: new features

- **Adapter:** custom RecyclerView adapter (`QueueAdapter`) showing queues as cards
- **Data source:** internal SQLite database (`DbHelper`) with sample queues, add/edit/delete/update
- **Options menu:** Add queue, Reset sample data, Profile, Logout
- **Context menu:** long-press a queue for Edit / Delete
- **Popup menu:** three-dots button on each queue: View details, Take token, Open/close
- **Tab navigation:** All / Open / Closed tabs (TabLayout + ViewPager2 + Fragments)
- **Navigation drawer:** Dashboard, All Queues, Open Queues, Profile, About, Logout

### Navigation flow
Login -> Dashboard -> Browse / Take Token -> Queues screen (tabs + drawer)
Drawer -> Dashboard | All Queues | Open Queues | Profile | About | Logout
