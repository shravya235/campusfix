# Campus Fix — Project Overview

## 1. Introduction

Campus Fix is a mobile application designed to streamline the reporting and resolution of campus infrastructure issues. It bridges the gap between students who encounter problems and administrators who resolve them.

## 2. Problem Statement

Students on campus frequently encounter infrastructure issues — broken furniture, faulty projectors, electrical faults, water leakage, and washroom maintenance problems. Currently, there is no structured way to report these issues or track their resolution. Campus Fix solves this by providing a digital complaint management system.

## 3. Objectives

- Provide students with a simple interface to report campus issues.
- Allow image uploads as evidence for each complaint.
- Enable administrators to view, filter, and manage complaints.
- Track each complaint through its lifecycle: **Pending → In Progress → Resolved**.
- Maintain a complaint history for transparency.

## 4. Users and Roles

| Role    | Capabilities                                                        |
|---------|---------------------------------------------------------------------|
| Student | Register, login, submit complaints, upload images, view history     |
| Admin   | Login, view all complaints, filter, update status, manage resolution|

## 5. Complaint Categories

- Broken Classroom Furniture
- Faulty Projectors
- Electrical Problems
- Water Leakage
- Washroom Maintenance
- Other

## 6. Technology Stack

- **Language:** Kotlin
- **UI Framework:** Android Views with XML Layouts
- **Authentication:** Firebase Authentication (Email/Password)
- **Database:** Cloud Firestore
- **Image Storage:** Firebase Storage
- **Image Loading:** Glide
- **Build System:** Gradle (Kotlin DSL)
- **Version Control:** Git / GitHub

## 7. Architecture

The application follows a modular package structure separating concerns:

- **auth/** — Handles user authentication (login, registration).
- **student/** — All student-facing UI and logic.
- **admin/** — All admin-facing UI and logic.
- **models/** — Shared data classes representing domain entities.
- **repositories/** — Data access layer abstracting Firebase operations.
- **services/** — Business logic helpers (e.g., image compression, validation).
- **adapters/** — RecyclerView adapters for list displays.
- **utils/** — Shared utility functions and constants.

## 8. Data Models

### User
- `uid`: String — Firebase Auth UID
- `name`: String — Full name
- `email`: String — Email address
- `role`: String — "student" or "admin"
- `createdAt`: Timestamp — Account creation date

### Complaint
- `complaintId`: String — Unique identifier
- `studentId`: String — UID of the reporting student
- `studentName`: String — Name of the reporting student
- `title`: String — Brief title
- `description`: String — Detailed description
- `category`: String — One of the defined categories
- `imageUrl`: String — Firebase Storage URL (optional)
- `status`: String — "Pending", "In Progress", or "Resolved"
- `location`: String — Campus location
- `createdAt`: Timestamp — Submission date
- `updatedAt`: Timestamp — Last status update

## 9. Status Workflow

```
Pending  ──►  In Progress  ──►  Resolved
```

## 10. Future Considerations

- Push notifications for status updates.
- Priority levels for complaints.
- Analytics dashboard for administrators.
- Multi-campus support.
