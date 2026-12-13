![Puang carries a camera across Chung-Ang University's Seoul campus](.github/assets/wattagam.png)

# Wattagam · 왔다감

Wattagam is an Android photo guestbook for Chung-Ang University's Seoul campus. Each stop has its own gallery. Open the map to see what other visitors left behind, then visit a stop to add a photo of your own.

**[Download the Android APK (v1.1.3)](https://github.com/Wattagam/Wattagam-app/releases/download/v1.1.3/Wattagam_v1.1.3.apk)**

Open the downloaded APK on your Android device and follow the installation prompts.

[Try the demo](#try-the-android-demo) · [Tech stack](#tech-stack) · [Run the backend](#run-the-backend) · [Connect the app](#connect-the-app-to-the-api) · [Tests](#tests)

## A walk with Puang

Start at Building 310, the library, or Cheongryong Pond. You can browse the galleries without sharing your location. When you want to write, the app checks whether you're close enough to the stop.

Take a photo, choose one from your gallery, or pose with Puang, the university mascot, in augmented reality on a supported device. Add a sketch, text, or a short message. The app keeps unfinished drafts on your device.

Your first published entry at each stop earns a stamp. Other signed-in visitors can see the entry in the stop's gallery. You can edit your message or delete the entry and keep the stamp.

## Where to find each feature

The Android client and the backend are separate Gradle projects. Use `main` for a local demo. To publish photos and earn stamps, pair the client on `feat/api-connect` with the server on `develop`.

| Branch | What you can run |
| --- | --- |
| [`main`](https://github.com/Wattagam/Wattagam-app/tree/main) | Android demo with sample galleries and stamps, device location checks, photo editing, and local drafts. The Spring Boot service connects to MySQL and exposes a health check. |
| [`feat/api-connect`](https://github.com/Wattagam/Wattagam-app/tree/feat/api-connect/Android) | Android client with AR capture, authenticated API requests, guestbook uploads, and a stamp board backed by the server. |
| [`develop`](https://github.com/Wattagam/Wattagam-app/tree/develop/backend) | Backend APIs for Kakao sign-in, profiles, places, visits, guestbooks, and stamps. Photo uploads require object storage. |

## Tech stack

### Android frontend

| Area | Technology | Role |
| --- | --- | --- |
| App | Kotlin 2.4.10, Android Gradle Plugin 9.3.3 | Single-activity app for Android 8.0 and later. Minimum API 26, compile and target API 37. |
| UI | Jetpack Compose, Material 3, Navigation 3 | Screens, shared controls, and navigation between the map, gallery, editor, and profile. |
| Identity and maps | Kakao Login SDK 2.26.0, Kakao Maps SDK 2.15.2 | Sign-in, campus markers, and the user's position. |
| Location | Google Play services Location | Foreground location checks when starting and submitting an entry. |
| Photos | CameraX 1.6.2, Android Photo Picker, ExifInterface | Capture or select a photo and handle its orientation before editing. |
| AR on `feat/api-connect` | ARCore, SceneView 2.3.4 | Place Puang in the camera scene and capture the result. |
| Networking on `feat/api-connect` | OkHttp 5.1.0, Kotlin serialization, Coil 3.3.0 | Send JSON and multipart requests and load photos with the user's access token. |

See the [Android version catalog](Android/gradle/libs.versions.toml) and the [connected client's dependencies](https://github.com/Wattagam/Wattagam-app/blob/feat/api-connect/Android/gradle/libs.versions.toml).

### Backend and storage

| Area | Technology | Role |
| --- | --- | --- |
| Runtime | Kotlin 2.3.21, Java 21, Spring Boot 4.1.2 | Run the HTTP service and expose health checks through Actuator. |
| HTTP | Spring Web MVC, Bean Validation, Jackson | Route requests, validate input, and serialize Kotlin objects. |
| Persistence | Spring Data JPA, Hibernate, Flyway, MySQL 8.4.13 | Apply SQL migrations and validate the schema at startup. |
| Authentication on `develop` | Spring Security, OAuth2 Resource Server, JWT | Verify Kakao sign-in and authenticate subsequent requests with a Wattagam token. |
| Images on `develop` | Oracle Cloud Infrastructure (OCI) Object Storage | Store JPEGs in a private bucket. MySQL holds the object key for each entry. |
| Local development | Docker Compose, Gradle wrappers | Run the backend and database together or build each project independently. |

### How publishing works

On `develop`, the server checks the location twice. The first check lets the visitor start writing. The second uses a fresh reading when the visitor submits the entry.

| Request | Result |
| --- | --- |
| `POST /api/auth/kakao` | Exchange a Kakao access token for a Wattagam JWT. |
| `GET /api/places` | Get the stops and their individual visit radii. |
| `POST /api/places/{id}/visits` | Check the distance to the stop and the age and accuracy of the reading. |
| `POST /api/places/{id}/guestbook` | Submit a photo, optional message, location reading, and `clientRequestId`. |
| `GET /api/places/{id}/guestbook` | Browse the stop's gallery one page at a time. |
| `GET /api/me/stamps` | See which stamps you've earned and which stops remain. |

After the image upload succeeds, the server saves the entry and any new stamp in one database transaction. If the response gets lost, retrying with the same `clientRequestId` returns the saved entry without creating a duplicate.

[Full API reference](https://github.com/Wattagam/Wattagam-app/blob/develop/docs/api/README.md) · [Database diagram](https://github.com/Wattagam/Wattagam-app/blob/develop/docs/erd.md) · [SQL migrations](https://github.com/Wattagam/Wattagam-app/tree/develop/backend/src/main/resources/db/migration)

## Try the Android demo

The demo on `main` runs without a backend or a Kakao key. It uses sample entries and stamps. Photos and drafts stay on the device.

```sh
git clone https://github.com/Wattagam/Wattagam-app.git
cd Wattagam-app
```

1. Open [`Android/`](Android/) in Android Studio. Install Android SDK Platform 37 and Build Tools 36.0.0. The Gradle daemon uses JDK 25 and the app targets JVM 17.
2. Sync Gradle and run the `app` configuration on an Android 8.0 or newer device or emulator.
3. Select **앱 화면 흐름 보기 (샘플 데이터)** (Open the sample app), then **카카오로 시작하기** (Start with Kakao). With no key configured, this opens the nickname screen.
4. Enter a nickname and continue. Choose **나중에 하기 · 지도 둘러보기** (Browse the map for now).
5. Select **도서관 앞 계단** (Library steps), then **장소 갤러리 열기** (Open gallery) to read the sample entries.

To try real Kakao sign-in and maps, register `com.wattagam.app` and your debug key hash in Kakao Developers. Enable Kakao Login and Maps. Set `KAKAO_NATIVE_APP_KEY` in `Android/local.properties` and rebuild. The app uses an illustrated map on x86 emulators or when the map SDK is unavailable.

## Run the backend

For the database and health check on `main`, start Docker with Compose support. Run these commands from the repository root.

```sh
cp -n .env.example .env
```

Set `MYSQL_PASSWORD` and `MYSQL_ROOT_PASSWORD` in `.env` before the first start. Keep `.env` and `Android/local.properties` out of Git.

```sh
docker compose up -d --build
```

Once Spring Boot starts, check the service.

```sh
curl -fsS http://127.0.0.1:8080/actuator/health
```

Look for `"status":"UP"`. By default, the backend listens on host port `8080` and MySQL on `13306`. Change `BACKEND_PORT` or `DB_PORT` in `.env` if a port is busy. The backend container connects to `db:3306` inside Compose.

Run `docker compose down` to stop both services. The database remains in the `mysql-data` volume.

## Connect the app to the API

Use separate checkouts so you can run the client and server together. Run these commands from the directory that contains your demo checkout.

```sh
git clone --branch feat/api-connect --single-branch https://github.com/Wattagam/Wattagam-app.git wattagam-client
git clone --branch develop --single-branch https://github.com/Wattagam/Wattagam-app.git wattagam-server
```

1. Stop the demo services if they use the same ports. In `wattagam-server`, copy `.env.example` to `.env` and set both MySQL passwords.
2. Set `KAKAO_APP_ID` in `.env` to the numeric ID of the Kakao app registered for Android. Set `AUTH_JWT_SECRET` to the output of `openssl rand -base64 32`.
3. Choose how to run the server in `wattagam-server`.
   - For sign-in and place lookup, run `docker compose up -d --build`. This configuration leaves OCI disabled.
   - For photo uploads, run `docker compose up -d --wait db`. Configure the database, authentication, and OCI environment variables listed in the [backend guide](https://github.com/Wattagam/Wattagam-app/blob/develop/backend/README.md). The IDE does not load `.env` automatically. Start the backend on the host with Java 21.
4. In `wattagam-client/Android/local.properties`, set `KAKAO_NATIVE_APP_KEY` and `WATTAGAM_API_URL`. Use an HTTPS base URL that the device can reach. The client adds the `/api` paths. If either setting is missing, the client uses sample data.
5. Open `wattagam-client/Android` in Android Studio, rebuild, and sign in. Open the map to check that the client loads the server's places.

## Tests

Run each command from the directory in the first column.

| Directory | Command | Coverage |
| --- | --- | --- |
| `Android/` | `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` | Debug build, JUnit 4 tests for visit rules and photo cropping, and Android lint. |
| `Android/` | `./gradlew :app:connectedDebugAndroidTest` | Compose UI and draft storage tests on a connected device or emulator. Leave the Kakao key unset for the sample login test. |
| `backend/` | `./gradlew test` | JUnit 5 and Testcontainers with MySQL. Start Docker first. The tests create their own database. |

## Project guides

The team maintains the detailed guides in Korean.

- [Android setup](Android/README.md) and [app structure](Android/docs/architecture-and-collaboration.md)
- [Capture and editing previews](Android/docs/bc-screen-preview.md)
- [Backend setup](backend/README.md) and [Compose configuration](compose.yaml)

To report a bug, [open an issue](https://github.com/Wattagam/Wattagam-app/issues/new/choose) with the branch, steps to reproduce, and expected and actual results. For Android issues, include the device model and Android version. Use the [pull request template](.github/PULL_REQUEST_TEMPLATE.md) to describe changes and the checks you ran.

The repository has no project-wide license. The bundled Noto Sans KR font has its own [SIL Open Font License](Android/licenses/NotoSansKR-OFL.txt).
