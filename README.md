# Campus Fix

Campus Fix is a native Kotlin and XML Android app for campus maintenance. Students report issues, track their own complaints and receive in-app alerts. Administrators review all complaints and advance their status through Pending → In Progress → Resolved.

## Required software

- Node.js 22 LTS and npm
- Android Studio, Android SDK Platform 35, and an Android 7.0+ device or emulator
- JDK 25 for the Gradle daemon. The checked-in Gradle configuration can provision it if needed.
- Access to the existing Atlas `CampusFixCluster` and `CampusFixDB`

## Backend setup

From the `campusfix` repository root in PowerShell:

```powershell
Set-Location backend
npm.cmd ci
if (-not (Test-Path .env)) { Copy-Item .env.example .env }
```

If `.env` already exists, edit it in place. Configure these values locally:

| Variable | Value |
| --- | --- |
| `MONGO_URI` | Atlas Drivers connection URI for `CampusFixCluster`, using an Atlas database user's credentials. Percent-encode special characters in the username or password. The app selects the existing `CampusFixDB` explicitly. |
| `JWT_SECRET` | Random secret of at least 32 bytes. Generate a value locally with `node -e "console.log(require('node:crypto').randomBytes(32).toString('hex'))"`. |
| `PORT` | `5000` by default. Match the Android base URL if you change it. |
| `HOST` | `127.0.0.1` by default. Use `0.0.0.0` to accept connections from a physical device on a trusted LAN or from a local reverse proxy that needs it. |

Add the backend machine's public IP to the Atlas project IP access list and give its database user `readWrite` on `CampusFixDB`. Use the existing `users`, `complaints`, and `notifications` collections. Startup pings MongoDB and ensures indexes before listening. If unique indexes fail on pre-existing duplicate accounts, inspect and reconcile those records before retrying. `.env` and `node_modules/` are ignored.

Start the API and verify its database connection from a second terminal:

```powershell
npm.cmd start
Invoke-RestMethod http://127.0.0.1:5000/health
```

`/health` returns HTTP 200 with `status: ok` after a successful database ping and HTTP 503 when an already-running server loses the connection.

Public registration creates student accounts. To provision an administrator locally, set the password in your current shell environment, then run the provisioning script:

```powershell
$env:CAMPUSFIX_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'New admin password' -AsSecureString)).Password
try {
    npm.cmd run provision:admin -- admin@example.edu "Campus Administrator"
} finally {
    Remove-Item Env:CAMPUSFIX_ADMIN_PASSWORD
}
```

Use a real administrator email and a password of at least 12 characters and at most 72 UTF-8 bytes. The script rejects an email that already exists. The backend checks the account's current role on protected requests.

## Run Android

Open the nested `campusfix` directory in Android Studio. Sync Gradle, select an Android device, and run the `app` debug configuration. The default debug URL is `http://10.0.2.2:5000/`, which reaches the host from the standard Android emulator. Build and install from the repository root with:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

For a physical device, set the backend `HOST` to `0.0.0.0`, place both devices on the same trusted network, and allow inbound TCP on port 5000 locally. Build with the backend computer's LAN address in place of the example:

```powershell
.\gradlew.bat :app:installDebug "-PcampusFixApiUrl=http://192.168.1.42:5000/"
```

For Android Studio runs, put `campusFixApiUrl=http://192.168.1.42:5000/` in your local Gradle user `gradle.properties` and resync. Use a publicly trusted HTTPS origin for deployed builds. Supply `-PcampusFixReleaseApiUrl=https://api.example.edu/` to Gradle for release. The release default is a placeholder origin and cleartext is permitted only in the debug manifest. Store MongoDB credentials and the signing secret on the server.

Sign in as a registered student using an `@nmamit.in` email and a student ID in the format `NNM23CB053`. Submit a complaint. Sign in as the provisioned administrator, open the complaint, and move it to the next status. Sign back in as the student, refresh tracking, and open the notification. Opening an unread alert marks it as read and opens the related complaint. The Android bearer token is held in memory, so process restarts require sign-in. The Remember email option saves only the email address.

## HTTP API

Protected requests require `Authorization: Bearer <token>`. Login and registration return a token and a user profile. Complaint and notification timestamps in API responses are epoch milliseconds. List endpoints return `items`, `page`, and `hasNext`. They accept `page` and `limit` (default 20, maximum 100) and sort newest first.

| Method | Path | Access and data |
| --- | --- | --- |
| GET | `/health` | Public database readiness check |
| POST | `/api/auth/register` | Public, accepts `name`, `email`, `studentNumber`, `password` |
| POST | `/api/auth/login` | Public, accepts `email`, `password` |
| GET | `/api/admin/complaints/dashboard` | Admin counts and five recent complaints |
| GET | `/api/admin/complaints/categories` | Admin category filter options |
| GET | `/api/admin/complaints` | Admin list, accepts `status`, `category`, and `q` filters |
| GET | `/api/admin/complaints/:id` | Admin complaint detail and status history |
| PATCH | `/api/admin/complaints/:id/status` | Admin, body `{ "status": "In Progress" }` or `{ "status": "Resolved" }` |
| GET | `/api/admin/complaints/:id/image` | Admin photo download |
| GET | `/api/student/complaints/dashboard` | Student counts and three recent owned complaints |
| GET | `/api/student/complaints` | Student list with `status`, `category`, and `q` filters |
| POST | `/api/student/complaints` | Student, accepts `title`, `description`, `category`, `location` and optional `imageBase64` (JPEG/PNG, 2 MiB decoded) |
| GET | `/api/student/complaints/:id` | Owner-only complaint detail and status history |
| GET | `/api/student/complaints/:id/image` | Owner-only photo download |
| GET | `/api/notifications` | Student pagination and `unreadCount` |
| PATCH | `/api/notifications/:id/read` | Owner-only, idempotent read acknowledgment |

`/api/complaints` is also accepted as the student complaints prefix. The API returns 400 for invalid inputs and malformed IDs, 401 for missing or invalid credentials, 403 for a role mismatch, 404 for missing or unowned records, and 409 for a duplicate account or a disallowed status transition. Repeating the current status succeeds without adding a new history entry or notification.

## MongoDB collections

| Collection | Schema and indexes |
| --- | --- |
| `users` | `_id`, `name`, `email`, `passwordHash`, `role`, `createdAt`, `updatedAt`, optional `studentNumber`. Unique normalized email and unique student number when present. |
| `complaints` | `_id`, `studentId` (user ObjectId), `title`, `description`, `category`, `location`, optional `imageUrl`/private `imageData` and `imageType`, `status`, `statusHistory[{status, changedBy, changedAt}]`, `createdAt`, `updatedAt`. Indexed by recent date and by owner, status and category for listing. |
| `notifications` | `_id`, `userId`, `complaintId`, `message`, `isRead`, `createdAt`, `updatedAt`. Indexed by owner and date, and by owner and read state. |

A replica-set transaction commits the status, administrator ID, history timestamp, and notification together. The Atlas Free cluster is a replica set. A local standalone MongoDB server cannot run that transaction. Photos use the existing complaints collection and require authentication and authorization to download.

## Testing

```powershell
Set-Location backend
npm.cmd test
Set-Location ..
.\gradlew.bat :app:testDebugUnitTest
```

The backend suite starts an isolated local MongoDB replica set with a temporary data directory. Its first run can download the MongoDB binary. It exercises health, student registration and login, admin role verification, submission and retrieval, filtering and paging, ownership, photos, invalid IDs, concurrent status changes, notification creation, and read acknowledgments. The suite uses generated fixtures and never connects to Atlas.

## Member 1 integration

The existing login, registration, student dashboard, submission form and history screen now use backend repositories. Their XML structure and navigation remain in place. History and dashboard cards open the shared detail screen, and the dashboard bell opens notifications. Existing mock accounts and complaints were development fixtures. Create backend accounts for shared testing. Use the canonical category values in `Constants.CATEGORIES` if adding a student entry point, and use the repositories for data access so all screens reflect the same backend. Firebase setup is unnecessary. Password assistance currently directs users to the campus help desk.
