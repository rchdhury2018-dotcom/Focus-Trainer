# Focus-Trainer

Focus Trainer is an Android application designed to help users structure and track focused work sessions. Users configure check-in intervals and focus/penalty multipliers, complete a session, and review their performance over time. The app also includes a leaderboard and a community advice feature.

## Features

- **Account creation and login:** Users create an account with a name, email address, and password. Firebase Authentication handles account registration and sign-in.
- **Custom focus sessions:** Configure the initial check-in interval, focus multiplier, unfocused penalty, and minimum check-in interval.
- **Saved default configuration:** Save a configuration to Firebase Realtime Database and load it when starting a default session.
- **Focus session tracking:** Complete a focus session and track successful and unsuccessful check-ins.
- **Session history:** View saved records, delete an individual record, or clear the record history.
- **Leaderboard:** Compare performance with other users.
- **Community advice:** Eligible top contenders can submit advice. Users can browse advice and rate it with a like or dislike. Advice is ordered using its net value of likes.
- **Notifications:** Submitting advice triggers a notification using the app's advice notification channel.

## Technologies

- Java
- Android SDK
- AndroidX / AppCompat
- Firebase Authentication
- Firebase Realtime Database
- Android notification APIs

## Project structure

The uploaded source archive contains the app's Java source and Android resources. The main package is:

`cs477.gmu.p3_rchowdh6`

Important Java classes:

| Class | Responsibility |
|---|---|
| `MainActivity` | Home screen, login/logout, and navigation |
| `create_acct` | Account registration |
| `FocusSession` | Session configuration and default configuration handling |
| `FocusScreen` | Runs the focus session and records check-in results |
| `DatabaseOpenHelper` | Reads and writes user configurations, records, and advice in Firebase |
| `Records` | Displays and manages a user's session history |
| `LeaderBoard` | Displays leaderboard rankings and can change in realtime |
| `advice_screen` | Displays and allows users to rate submitted advice |
| `advice_input_screen` | Accepts and submits advice |
| `PlayerScore` | Represents a user's score for leaderboard sorting |

The `res` directory contains the app layouts, drawable assets, launcher icons, values, and notification audio resources.

## Focus session configuration

A session uses four configurable values:

- **First check-in:** 15 seconds, 1 minute, 2 minutes, or 3 minutes.
- **Focus multiplier:** 1x, 1.5x, 2x, or 4x.
- **Unfocused penalty:** 1x, 0.25x, or 0.5x.
- **Minimum check-in interval:** 15 seconds, 30 seconds, 1 minute, or the first check-in interval.

The app generates a sample schedule from the selected values. Focused check-ins increase the next interval according to the multiplier, while an unfocused check-in applies the penalty. The minimum interval prevents the calculated interval from dropping below the selected threshold.

## Firebase data

The app uses Firebase Authentication to identify users and Firebase Realtime Database to store application data.

The code stores user-specific information under each user's UID:

- `name`
- `records`
- `configurations/default`

A session record includes its date/time, configuration values, successful check-in count, and unsuccessful check-in count.

Community advice is stored separately under the root-level `feedback` node. Advice entries include the submitter's name, advice text, timestamp, and like/dislike data.

## Setup

1. Open Android Studio and create or open an Android application project.
2. Use the package name `cs477.gmu.p3_rchowdh6`, and add the provided Java files under the matching package.
3. Add the provided resource directories and files to the app's `src/main/res` directory. Add the provided manifest declarations to the app manifest.
4. Connect the Android project to a Firebase project.
5. Register the Android app in Firebase using the application's package name and add the Firebase-generated `google-services.json` file to the app module.
6. Enable **Email/Password** sign-in in Firebase Authentication.
7. Create and configure a Firebase Realtime Database, and ensure its security rules allow authenticated users to access only the data they are authorized to use. The shared `feedback` feature also needs appropriate authenticated access.
8. Add the required AndroidX and Firebase dependencies and Google Services Gradle plugin to the Gradle configuration.
9. Build and run the app on an Android device or emulator.

The app requests the `POST_NOTIFICATIONS` permission in its manifest. On Android versions that require runtime notification permission, grant it to receive advice-submission notifications.

## Notes

- A Firebase project and valid Firebase configuration are required; the app will not function fully without them.
- Do not commit `google-services.json` or other credentials to a public repository unless you have reviewed the associated security implications.
- Firebase Realtime Database security rules should enforce access control. Client-side checks alone are not a substitute for database rules.
