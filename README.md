# Campus Fix

**Campus Fix** is an Android application for campus maintenance and complaint management. It enables students to report infrastructure issues and administrators to manage and resolve them efficiently.

## Features

### Student Module
- Submit complaints with descriptions and photo evidence
- Select complaint categories (furniture, projector, electrical, water leakage, washroom, etc.)
- View complaint history
- Track complaint status in real time

### Admin Module
- View all submitted complaints
- Filter complaints by category, status or date
- Update complaint status (Pending → In Progress → Resolved)
- Manage complaint resolution

## Tech Stack

| Component          | Technology                  |
|--------------------|-----------------------------|
| Language           | Kotlin                      |
| UI                 | XML Layouts (Android Views) |
| IDE                | Android Studio              |
| Authentication     | Firebase Authentication     |
| Database           | Cloud Firestore             |
| Image Storage      | Firebase Storage            |
| Image Loading      | Glide                       |
| Version Control    | Git / GitHub                |

## Project Structure

```
app/src/main/java/com/campusfix/
├── auth/              # Login and registration screens
├── student/           # Student-facing features
│   ├── dashboard/     # Student home / dashboard
│   ├── complaints/    # Submit new complaints
│   └── history/       # View past complaints
├── admin/             # Admin-facing features
│   ├── dashboard/     # Admin home / dashboard
│   ├── complaints/    # View and manage complaints
│   └── tracking/      # Track complaint resolution
├── models/            # Data classes (User, Complaint)
├── repositories/      # Firebase data-access layer
├── services/          # Business logic and helpers
├── adapters/          # RecyclerView adapters
├── utils/             # Utility / helper functions
└── MainActivity.kt    # App entry point
```

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone https://github.com/<your-username>/CampusFix.git
   cd CampusFix
   ```

2. **Open in Android Studio**
   - Open Android Studio and select **Open an existing project**.
   - Navigate to the cloned `CampusFix` directory and open it.

3. **Configure Firebase**
   - Create a new Firebase project at [Firebase Console](https://console.firebase.google.com/).
   - Register your Android app with the package name `com.campusfix`.
   - Download `google-services.json` and place it in the `app/` directory.
   - Enable **Authentication** (Email/Password) in the Firebase Console.
   - Enable **Cloud Firestore** database.
   - Enable **Firebase Storage**.

4. **Build and Run**
   - Sync Gradle and build the project.
   - Run on an emulator or physical device (API 24+).

## Branch Policy

All development is on the **`main`** branch. No additional branches are used in the initial setup.

## License

This project is for educational and institutional use.
