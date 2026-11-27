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

- Kotlin, Android Views and XML layouts
- Retrofit and OkHttp for the Android HTTP client
- Node.js, Express and Mongoose for the backend
- MongoDB Atlas for complaint data, accounts, notifications and protected photo attachments
- JWT authentication and bcrypt password hashing
- Gradle Kotlin DSL and Git

## 7. Architecture

The Android app separates screens by role and uses shared repositories for data access. The Express backend verifies JWTs, checks each account's role and enforces ownership of student records. Admin status changes and student notifications commit in one MongoDB transaction.

## 8. Data Models

The existing `CampusFixDB` contains the `users`, `complaints` and `notifications` collections. See the [project README](../README.md#mongodb-collections) for the schemas and API.

## 9. Status Workflow

```
Pending  ──►  In Progress  ──►  Resolved
```

## 10. Future Considerations

- Push notifications for status updates.
- Priority levels for complaints.
- Analytics dashboard for administrators.
- Multi-campus support.
