# PayMate

An Android loan application for employees. Users apply for loans, see the computed loan details before submitting, and track the status of their applications. Admins review applications, approve or reject them, and manage user accounts.

> **Demo project.** This app was built as an academic project and uses a demo Firebase database with fake test data only. The admin login is hardcoded and user passwords are stored as plain text, so it is not production-ready.

## Features

**Employee (user) side**
- Registration and login
- Three loan types: **Regular**, **Emergency**, and **Special**
- Automatic computation of loan details (interest, service charge, take-home amount, and monthly amortization) shown in a confirmation dialog before submitting
- Regular loans for 1 to 24 months, with the interest rate based on the loan term
- Emergency loans payable within 6 months, or as a cash payment after 6 months
- Loan status screen to track submitted applications
- Confirmation dialog on logout

**Admin side**
- Admin dashboard
- View all loan applications, with separate lists for approved and rejected loans
- Approve or reject loan applications
- Manage user accounts

## Tech Stack

- Java
- Android Studio (Gradle, Kotlin DSL build files)
- Firebase Realtime Database
- Material Components, ConstraintLayout
- Picasso, RoundedImageView, Animatoo

Minimum SDK 24 (Android 7.0), target SDK 34.

## Getting Started

1. Clone the repository:
   ```
   git clone https://github.com/abigailcandido/PayMate.git
   ```
2. Open the project in Android Studio.
3. Create your own Firebase project with a Realtime Database and register an Android app with the package name `com.example.paymate`.
4. Replace `app/google-services.json` with the file from your own Firebase project.
5. Sync Gradle, then run the app on an emulator or a physical device.

The admin screens use a demo login set in `Login.java`.

## Project Structure

```
app/src/main/java/com/example/paymate/
├── adapters/    # RecyclerView adapters for loans and users
├── models/      # Data models (users and loans)
└── *.java       # Activities: login, registration, loan forms, status, admin screens
```

## Author

Abigail F. Candido
BS Information Technology (Web Development), De La Salle University – Dasmariñas
