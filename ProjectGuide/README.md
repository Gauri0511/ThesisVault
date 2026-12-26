# ProjectGuide

A native Android app for academic project guidance, built with Kotlin, Jetpack Compose (Material 3) and Firebase. Professors guide project teams. Students submit reports and code. Both sides chat in a shared project workspace.

| | |
|---|---|
| **Stack** | Kotlin 2.1 · Compose BOM 2024.12 · Material 3 · Navigation Compose · WorkManager · Coil · Accompanist Permissions |
| **Firebase** | Auth (Phone + Email OTP) · Cloud Firestore · Storage · Cloud Messaging · Cloud Functions (optional) |
| **Min / Target SDK** | 26 / 35 |
| **Architecture** | MVVM: `data/model` → `data/repository` → `viewmodel` (StateFlow) → Compose `ui` |

---

## 1. Project directory tree

```
ProjectGuide/
├── build.gradle.kts                  # project-level plugins (AGP 8.7.3, Kotlin 2.1.0, google-services)
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat / gradle/wrapper/   # Gradle 8.11.1
├── firebase.json                     # Firebase CLI config (rules + functions)
├── firebase/
│   ├── firestore.rules               # Firestore security rules
│   ├── storage.rules                 # Storage security rules (cross-checks Firestore)
│   └── firestore.indexes.json        # none needed (queries are index-free)
├── functions/                        # OPTIONAL backend (email OTP + FCM push)
│   ├── index.js
│   ├── package.json
│   └── .env.example
└── app/
    ├── build.gradle.kts              # module dependencies + build config
    ├── proguard-rules.pro
    ├── google-services.json          # ← YOU ADD THIS (from the Firebase console)
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/ (values, values-night, drawable, mipmap-anydpi-v26)
        └── java/com/projectguide/app/
            ├── MainActivity.kt
            ├── ProjectGuideApp.kt
            ├── data/
            │   ├── model/Models.kt                     # AppUser, Project, ChatMessage, ProfessorNote, enums
            │   └── repository/
            │       ├── AuthRepository.kt               # Phone OTP, Email OTP (dev + Cloud Functions)
            │       ├── UserRepository.kt
            │       ├── ProjectRepository.kt            # projects, favorites, deadlines, access requests
            │       ├── ChatRepository.kt               # real-time messages + read receipts
            │       ├── NotesRepository.kt              # professor-only private notes
            │       └── StorageRepository.kt            # uploads with progress, downloads
            ├── viewmodel/
            │   ├── AuthViewModel.kt
            │   ├── SessionViewModel.kt                 # session persistence / start routing
            │   ├── ProfileSetupViewModel.kt
            │   ├── ProfessorViewModels.kt              # dashboard, create project, project detail
            │   ├── StudentViewModels.kt                # dashboard, workspace (submissions)
            │   └── SharedViewModels.kt                 # chat, report viewer
            ├── ui/
            │   ├── theme/ (Color, Type, Theme, Animations)
            │   ├── components/
            │   │   ├── Glass.kt                        # GlassCard, GradientBackground, GradientTile
            │   │   ├── AnimatedComponents.kt           # RoleSwitcher, OtpInput, HeartBurstButton
            │   │   ├── CommonComponents.kt             # avatars, badges, pills, date picker, etc.
            │   │   └── PdfViewer.kt                    # in-app PdfRenderer viewer
            │   ├── navigation/AppNavHost.kt            # routes + slide/fade transitions
            │   └── screens/
            │       ├── auth/ (SplashScreen, LoginScreen, ProfileSetupScreen)
            │       ├── professor/ (ProfessorDashboardScreen, CreateProjectScreen, ProjectDetailScreen)
            │       ├── student/ (StudentDashboardScreen, StudentWorkspaceScreen, StudentComponents)
            │       ├── chat/ChatScreen.kt
            │       └── shared/ReportViewerScreen.kt
            ├── worker/
            │   ├── DeadlineReminderWorker.kt           # 3-day reminders + access alerts
            │   └── ReminderScheduler.kt
            ├── service/ProjectGuideMessagingService.kt # FCM receiver
            └── utils/ (AppConfig, Validators, DateUtils, NotificationHelper, SessionPrefs, ServiceLocator, AndroidExt)
```

---

## 2. Setup guide: Android Studio + Firebase

### Step 1: Open the project
1. Install **Android Studio Ladybug (2024.2) or newer** with JDK 17. Recent Studio versions bundle JDK 17.
2. Choose **File → Open** and select the `ProjectGuide/` folder.
3. Wait for the Gradle sync to finish. It will fail until you add `google-services.json` in Step 2. That is expected.

### Step 2: Create the Firebase project
1. Open https://console.firebase.google.com and choose **Add project**.
2. Click **Add app → Android**:
   - Package name: **`com.projectguide.app`**
   - Debug signing **SHA-1**: required for Phone Auth. In Android Studio, open the Gradle panel and run **app → Tasks → android → signingReport**. You can also run `./gradlew signingReport`. Copy the SHA-1 *and* SHA-256 values into Firebase.
3. Download **`google-services.json`** and put it in **`ProjectGuide/app/`**.
4. Run **File → Sync Project with Gradle Files**.

### Step 3: Enable the Firebase products
| Console section | What to enable |
|---|---|
| **Authentication → Sign-in method** | **Phone** and **Email/Password**. The debug email-OTP mode signs in through Email/Password. |
| **Authentication → Settings → Phone numbers for testing** | Add a test number, e.g. `+91 99999 99999` with code `123456`. This gives you **instant OTP testing with no SMS**. |
| **Firestore Database** | Create the database in **production mode** and pick a region close to you (e.g. `asia-south1`). |
| **Storage** | Get started (same region). |
| **Cloud Messaging** | Enabled by default. |

### Step 4: Deploy the security rules
**Option A (Console):** paste `firebase/firestore.rules` into *Firestore → Rules* and `firebase/storage.rules` into *Storage → Rules*, then click **Publish**. When the Console asks to let Storage rules read Firestore, click **Grant**.

**Option B (CLI):**
```bash
npm i -g firebase-tools
firebase login
firebase use --add            # select your project
firebase deploy --only firestore:rules,storage
```

### Step 5: Approve professors (allow-list)
Anyone can try to sign up as a professor, so professor accounts are restricted to an allow-list:
1. In **Firestore → Start collection**, name the collection **`allowedProfessors`**.
2. Add one document per professor. The **document ID** is the professor's e-mail in lowercase (e.g. `dr.rao@college.edu`) or E.164 phone number (e.g. `+919999999999`). Add any field, e.g. `name: "Dr. Rao"`.

### Step 6: Set your institution's domain
Students can only log in with institutional e-mails. The default domain is `college.edu`. To change it, edit these **two** places:
- `app/build.gradle.kts` → `buildConfigField("String", "STUDENT_EMAIL_DOMAINS", "\"yourcollege.ac.in\"")`. Separate multiple domains with commas.
- `firebase/firestore.rules` → `isInstitutionEmail()` regex, e.g. `'^[^@]+@([a-z0-9-]+\\.)*yourcollege\\.ac\\.in$'`. Redeploy the rules afterwards.

The default country code for 10-digit phone numbers is `+91` (`DEFAULT_COUNTRY_CODE`).

### Step 7: Run the app
Press ▶ **Run** on an emulator or device. For the emulator, use a Google Play system image, which FCM needs.

#### Quick test script (debug build, no backend needed)
1. **Professor:** select *Professor*, then sign in with the test phone number `9999999999` and code `123456`. This number must be in `allowedProfessors` as `+919999999999`. Complete your profile, tap **New Project**, and add a student e-mail such as `stu1@college.edu`. Set a deadline 2 days away.
2. **Student** (second emulator, or sign out first): select *Student* and enter `stu1@college.edu`. The **debug build shows the OTP in a green banner**. Enter it, and the project appears in your dashboard.
3. As the student: upload a PDF report and a source ZIP, and save a GitHub link.
4. As the professor: open the project. The report opens in the in-app viewer. The repository link can be *reviewed*, but **Download is locked**. Tap **Request source code download permission**.
5. As the student: the request card appears in real time. Tap **Grant Access**. On the professor's side the lock opens and **Download source ZIP** and **Copy clone command** become available.
6. Open the chat from either side. Send messages with `#Bug`, `#Review Needed` or `#Deadline` tags, and watch the sent ✓ → read ✓✓ ticks.

---

## 3. How the key requirements are implemented

### Authentication and OTP
| Who | Input | Verification |
|---|---|---|
| Professor | Phone | **Firebase Phone Auth** (real SMS, or console test numbers for instant testing) |
| Professor | E-mail | E-mail OTP (see below) |
| Student | College e-mail (validated against `STUDENT_EMAIL_DOMAINS`) | E-mail OTP |

Firebase has no built-in e-mail OTP, so there are two modes:
- **Debug builds (`DEV_EMAIL_OTP = true`):** a 6-digit OTP is generated on-device and shown in a "simulated e-mail" banner. Its hash is checked, it expires after 5 minutes, and it allows at most 5 attempts. After a correct OTP the user is signed in with Firebase Email/Password using a derived password. **This is for testing only and is not secure.**
- **Release builds (`DEV_EMAIL_OTP = false`):** the `sendEmailOtp` Cloud Function e-mails the code. `verifyEmailOtp` checks it with a constant-time comparison, limits attempts, and returns a **custom token** that the app uses with `signInWithCustomToken`. This mode needs the functions deployed (see section 4).

**Session persistence:** `SessionViewModel` runs on the splash screen. It reads `FirebaseAuth.currentUser` and the user's `users/{uid}` role, then routes straight to `ProfessorDashboard` or `StudentDashboard`. If you sign in with the wrong role selected, you are rejected with a message.

### Strict source-code access control
This is enforced **on the server**, not just hidden in the UI:
- The Firestore rules stop the professor from ever writing `sourceAccessGranted`. The professor can only set `accessStatus = 'PENDING'`.
- Any **one** team member can flip `PENDING → GRANTED/DENIED`. This runs in a Firestore transaction, so the first decision wins.
- The Storage rules use `firestore.get()` to check `sourceAccessGranted == true` before the professor can read `projects/{id}/source/*`. Firestore stores only Storage *paths*, never public download URLs, so there is no way around the rule.
- The repository *link* is always viewable for review. Its "Copy clone command" button unlocks only after access is granted. The app can't stop a professor from opening a public GitHub repository in a browser. For real enforcement, keep the repository private and share it after approval.

### 3-day automated reminder
- **On device (no server):** WorkManager schedules a one-time job at *deadline − 3 days* for each of a student's projects (`ReminderScheduler.scheduleDeadlineReminders`). A changed deadline replaces the old job. A periodic job also runs every 6 hours as a safety net. Each reminder fires only once per project and deadline.
- **Server push (optional):** the `deadlineReminders` scheduled function sends FCM pushes to every team member and records `reminderSentFor`.

### Private notes
Notes are stored in `projects/{id}/professorNotes`. The rules allow read and write **only** for the project's professor.

### Chat
Messages are stored in `projects/{id}/messages` and delivered through a real-time snapshot listener that includes metadata changes. Each message shows:
- the sender's name and a `Guide`/`Student` role badge
- timestamps
- status: 🕒 sending → ✓ sent → ✓✓ read, tracked with a `readBy` array
- quick issue tags: Bug, Review Needed, Deadline

### Animations
| Feature | Where |
|---|---|
| Slide + fade screen transitions, zoom-fade for root swaps | `ui/theme/Animations.kt` (`NavTransitions`) |
| Spring-animated role switcher with gradient thumb | `RoleSwitcher` |
| OTP boxes that scale on focus, digits that pop in, shake + haptic on a wrong OTP | `OtpInput` |
| Heart bounce with a radial ring and a rose/amber star-particle burst | `HeartBurstButton` |
| Staggered entrance for project folders and chat bubbles (each plays only once) | `Modifier.staggeredEntrance` |
| Pulsing countdown badge or banner when ≤ 3 days remain; drifting gradient background | `CountdownBadge`, `DeadlineBanner`, `GradientBackground` |

---

## 4. Optional: deploy the Cloud Functions (production)
The functions require the Firebase **Blaze** (pay-as-you-go) plan.
```bash
cd functions
cp .env.example .env        # fill in SMTP settings (e.g. a Gmail App Password); never commit .env
npm install
cd ..
firebase deploy --only functions
```
If `SMTP_HOST` is left empty, OTPs are written to the function logs (`firebase functions:log`), which is useful with the emulator.

Then build a **release** variant, where `DEV_EMAIL_OTP = false`. The release build is minified and needs your own signing config. Add the release SHA-1 to Firebase as well.

---

## 5. Firestore data model
```
users/{uid}
  uid, name, email (lowercase), phone, role: PROFESSOR|STUDENT, department, photoUrl, fcmTokens[], createdAt
allowedProfessors/{emailOrPhone}           (admin-managed)
projects/{projectId}
  title, description, professorId, professorName, professorContact,
  memberEmails[], memberNames[], createdAt, deadline, status: ACTIVE|UNDER_REVIEW|COMPLETED, isFavorite,
  reportPath, reportFileName, reportUpdatedAt, repoUrl, sourceZipPath, sourceZipName, sourceUpdatedAt,
  sourceAccessGranted, accessStatus: NONE|PENDING|GRANTED|DENIED, accessRequestedAt,
  accessDecidedByName, accessDecidedAt, reminderSentFor
  ├── messages/{id}        senderId, senderName, senderRole, text, tag, createdAt, readBy[]
  └── professorNotes/{id}  text, createdAt                      (professor-only)
emailOtps/{email}          hash, expiresAt, attempts, lastSentAt (Cloud Functions only)
Storage: projects/{id}/report/report.pdf · projects/{id}/source/source.zip
```

## 6. Troubleshooting
| Problem | Fix |
|---|---|
| `File google-services.json is missing` | Put the file in `app/` and re-sync. |
| Phone OTP: *"This app is not authorized"* / reCAPTCHA appears | Add the debug SHA-1 and SHA-256 in Project settings, then re-download `google-services.json`. |
| `PERMISSION_DENIED` when creating a professor profile | Add the e-mail or phone to `allowedProfessors`. Use a lowercase e-mail, or a phone number with `+` and the country code. |
| Student "domain isn't allowed" | Make sure the domain matches in **both** `build.gradle.kts` and `firestore.rules`. |
| Professor download is still locked after a grant | Republish `storage.rules` and accept the "allow Storage to read Firestore" prompt. |
| No notifications on Android 13+ | Allow the notification permission prompt, or turn notifications on in system settings. |
| Studio suggests AGP/library upgrades | It is safe to accept them. The versions used here are a known-compatible set. |
