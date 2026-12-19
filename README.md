# Expense Tracker

A native Android application built with Java and XML for recording, managing and analyzing daily expenses.

**Course:** CS02310 – Mobile Application Development  
**Program:** BS Software Engineering, Fall 2026  
**Institution:** University of Lahore  
**Instructor:** Sir Hannan

## Team Members

| Name | SAP ID |
|---|---|
| Suleman | 70149130 |
| Ali Haider | 70150748 |

## Features

- Animated splash screen
- Firebase email/password authentication
- Expense creation, viewing, editing and deletion
- Search by expense title and category
- Sorting by date and amount
- Monthly expense statistics
- Monthly budget tracking
- Profile and currency settings
- Feedback submission
- Bottom navigation

## Technology Stack

- Java
- Android SDK and XML
- Material Components
- Firebase Authentication
- Cloud Firestore
- Firebase Realtime Database
- RecyclerView and CardView
- Glide
- Gradle

## Database Structure

**Firestore – expenses:** title, amount, category, date, note, userId

**Firestore – users:** uid, name, email

**Realtime Database – feedback:** userId, message, timestamp

## Lab Coverage

| Labs | Implementation |
|---|---|
| 1–2 | Java model, constructors, collections and parsing |
| 3 | XML layouts, event listeners and Toasts |
| 4 | Images, Glide, Intents and lifecycle callbacks |
| 5 | Splash screen, launcher icon and authentication |
| 6 | Bottom navigation and fragments |
| 7 | RecyclerView, Adapter, ViewHolder and CardView |
| 8 | Intent extras and SharedPreferences |
| 9 | Firebase Realtime Database feedback |
| 10 | Firestore data operations and snapshot listener |
| 11 | Firebase Authentication and user profiles |
| 12 | Firestore CRUD, delete confirmation, search and sorting |

## Setup

1. Clone this repository.
2. Open the project in Android Studio.
3. Register an Android app in Firebase using package name `com.example.expensetracker`.
4. Add your Firebase `google-services.json` file inside the `app/` directory.
5. Enable Email/Password Authentication, Cloud Firestore and Realtime Database.
6. Configure appropriate Firebase Security Rules.
7. Sync Gradle and run the application.

Minimum Android version: Android 8.0 (API 26).

## Build APK

```bash
./gradlew assembleDebug
eof

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## GitHub

https://github.com/sulemanjamil195-cloud/ExpenseTracker

## Screenshots

Add application screenshots here.
