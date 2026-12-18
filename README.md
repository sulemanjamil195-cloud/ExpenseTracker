# Expense Tracker

A native Android app (Java + XML) to record, view, edit and delete daily expenses,
search and sort them, and see monthly spending against a budget.

Course: CS02310 Mobile Application Development, BS Software Engineering, Fall 2026
University of Lahore, Department of Software Engineering

## Team Members
| Name | SAP ID |
|------|--------|
| (add name) | (add SAP ID) |
| (add name) | (add SAP ID) |

## Main Features
- Animated splash screen and custom launcher icon
- Sign Up, Login and Logout (Firebase Authentication) with input validation
- Bottom Navigation with 3 fragments: Expenses, Stats, Profile
- Full CRUD on expenses in Cloud Firestore, with live updates
- Search by title/category and sort by date or amount
- Monthly budget with progress bar and over-budget warning
- Profile and settings (currency, budget) saved with SharedPreferences
- Feedback saved in Firebase Realtime Database

## Screens (11)
Splash, Login, Sign Up, Main (Bottom Navigation), Expense List, Stats, Profile,
Add Expense, Expense Details, Edit Expense, Feedback

## Lab Coverage
| Lab | Where it is used |
|-----|------------------|
| Lab 1 & 2 | `Expense` model class (constructors, getters/setters), `ArrayList`, `HashMap`, try-catch around number parsing |
| Lab 3 | Project structure, XML layouts, `findViewById`, `setOnClickListener`, Toast messages |
| Lab 4 | `ImageView` with local vector images and an online image with Glide (Profile), Intent navigation, `onResume` in `ExpenseDetailActivity`/`StatsFragment`, wave background on the Login screen |
| Lab 5 | Animated `SplashActivity`, custom `ic_launcher`, Sign Up and Login with validation, `putExtra()` / `getStringExtra()` |
| Lab 6 | `BottomNavigationView` with vector icons and 3 fragments loaded with `FragmentManager` in `MainActivity` |
| Lab 7 | `RecyclerView` + `ExpenseAdapter` + ViewHolder with `CardView` items, item clicks, `ScrollView` on forms and detail screen |
| Lab 8 | Selected expense sent to Detail/Edit with Intent extras; session and settings in `SharedPreferences` |
| Lab 9 | `FeedbackActivity` writes to Firebase Realtime Database (`feedback` node) |
| Lab 10 | Expense text fields saved to Firestore, read back and shown, live updates with `addSnapshotListener()` |
| Lab 11 | Firebase Auth register/login/logout, auth-state check in `SplashActivity`, user profile in Firestore (`users`) |
| Lab 12 | Firestore create/read/update/delete on `expenses`, `AlertDialog` before delete, `whereEqualTo` query, search and sort |

## Database Design
**Firestore `expenses`:** title, amount, category, date (yyyy-MM-dd), note, userId
**Firestore `users`:** uid, name, email
**Realtime Database `feedback`:** userId, message, timestamp

## Tools
Android Studio, Java, XML, Material Components, Firebase (Authentication, Firestore, Realtime Database), Glide, GitHub

## How to Run
1. Clone the repository and open the folder in Android Studio.
2. Create a Firebase project, add an Android app with package name `com.example.expensetracker`
   and put the downloaded `google-services.json` inside the `app/` folder.
3. In the Firebase console enable: Authentication (Email/Password), Firestore Database, Realtime Database.
   (Create the Realtime Database before downloading `google-services.json`.)
4. Click **Sync Project with Gradle Files**, then run on an emulator or phone (Android 8.0+).

## Screenshots
(add screenshots of the main screens here)
