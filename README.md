# PekSeries

Android TV-series tracker: follow shows, see what airs next, and get a push when
a new episode lands.

| | |
|---|---|
| **Language** | Kotlin |
| **UI** | Jetpack Compose, Material 3 |
| **Architecture** | Clean Architecture, MVVM, multi-module |
| **DI** | Hilt (KSP) |
| **Data** | Retrofit + Gson, Room, DataStore, Firestore |
| **Backend** | Firebase Auth, Firestore, Cloud Messaging, Cloud Functions |
| **Build** | Gradle 9.4 · AGP 9.2 · Kotlin 2.2 · Java 17 · minSdk 26 · targetSdk 36 |

See [ARCHITECTURE.md](ARCHITECTURE.md) for the module graph and the reasoning
behind it.

## Getting started

**1. Clone and add your secrets**

The code that all Pek apps share is in its own repository,
[pek-platform](https://github.com/AxmedStark/pek-platform). This one links to a
commit of it, in the folder `pek-platform`. Load it after cloning, and again
whenever a pull changed the link:

```bash
git submodule update --init
```

```bash
cp secrets.properties.example secrets.properties
```

Fill in `TMDB_API_KEY` from https://www.themoviedb.org/settings/api. The signing
keys can stay empty — release builds simply assemble unsigned without them.

**2. Add Firebase config**

Download `google-services.json` from the Firebase console into `app/`. It is
gitignored, so every developer supplies their own.

**3. Build**

```bash
./gradlew assembleDevDebug
```

## Build variants

Two flavors (`dev`, `prod`) times two main build types gives four variants.
The `dev` ones have a DEV badge on the icon.

| Variant | Notes |
|---|---|
| `devDebug` | Day-to-day development. Chucker + verbose logging, `-DEV` version suffix. |
| `devRelease` | Minified dev build — use this to check R8 has not broken anything. |
| `prodDebug` | Like the Google Play build, but debuggable. No Chucker and no request log. |
| `prodRelease` | What ships to Google Play. Minified, shrunk, signed when keys are present. |

A third build type, `benchmark`, is `release` signed with the debug key, so it
installs on any phone. It exists for the [startup benchmark](#startup-benchmark).

`dev` has its own application id, `az.pekstudios.pekseries.debug`, so it installs
next to a `prod` build. Both are Android apps in the same Firebase project and
have to be in `google-services.json`. If the build says "No matching client
found", download the file again. `prodDebug` and the version from Google Play have
the same id but different keys, so one has to be removed before the other installs.

They also share the database: with the same account, both show the same shows and
both get the notifications.

## Versioning

`version.properties` at the repo root is the single source of truth.

```properties
VERSION_MAJOR=1
VERSION_MINOR=10
VERSION_PATCH=1
VERSION_BUILD=61
```

`versionCode = MAJOR*100_000_000 + MINOR*100_000 + PATCH*1_000 + BUILD`, which
is monotonic and readable. CI takes `VERSION_BUILD` (1 to 999) from the tag; the rest are bumped by hand
when cutting a release. Every change is recorded in [CHANGELOG.md](CHANGELOG.md).

## Secrets

Nothing secret is committed. Every key resolves **from the environment first**,
falling back to the gitignored `secrets.properties`, so CI exports variables
rather than writing credentials to disk.

| Key | Purpose |
|---|---|
| `TMDB_API_KEY` | TMDB catalogue requests |
| `PEKSERIES_KEYSTORE_FILE` | Upload keystore path |
| `PEKSERIES_KEYSTORE_PASSWORD` | Keystore password |
| `PEKSERIES_KEY_ALIAS` | Signing key alias |
| `PEKSERIES_KEY_PASSWORD` | Signing key password |

Also gitignored: `google-services.json`, `firebase-key.json`, `*.jks`.

## Common commands

```bash
./gradlew assembleDevDebug          # build for development
./gradlew test                      # all unit tests
./gradlew lintDevDebug              # lint
./gradlew :koverHtmlReportCoverage  # test coverage, opens from build/reports/kover/htmlCoverage
./gradlew detekt                    # Kotlin code checks, rules in pek-platform/config/detekt.yml
./gradlew spotlessApply             # format the code, rules in .editorconfig
./gradlew recordRoborazziDebug      # save new pictures of the shared parts
./gradlew assembleProdRelease       # minified release build
./gradlew bundleProdRelease         # AAB for Play Store
```

To change shared code, open a pull request in
[pek-platform](https://github.com/AxmedStark/pek-platform#change-something), then
move the link here. Dependabot suggests that once a week.

Verify a deep link without waiting for a real push:

```bash
adb shell am start -a android.intent.action.VIEW -d "pekseries://show/1"
```

## CI/CD

Four GitHub Actions workflows:

| Workflow | Trigger | What it does |
|---|---|---|
| [`pr.yml`](.github/workflows/pr.yml) | PR / push to `main` | three jobs at the same time: all unit tests with coverage, `devDebug` with lint, and `prodRelease` to prove R8 has not broken Gson/Room reflection. `Build, test and lint` passes when all three did |
| [`release.yml`](.github/workflows/release.yml) | tag `rel-*`, or manual | check the commit, build a **signed** `bundleProdRelease`, verify the signature, wait for approval, upload to Google Play |
| [`qa.yml`](.github/workflows/qa.yml) | tag `test-*` | build `devDebug` and `prodDebug` and send both to the testers |
| [`deploy-firebase.yml`](.github/workflows/deploy-firebase.yml) | change in `functions/`, `firestore.rules` or `firebase.json` on `main`, or manual | test the push job, wait for approval, deploy it and the Firestore rules |

Secrets are exported as environment variables rather than written to disk —
build-logic reads the environment before `secrets.properties`, so no credential
lands on the runner. `google-services.json` and the keystore are the exceptions
(their tools can only read files); both are materialised from base64 secrets and
deleted in an `always()` step.

### Required repository secrets

Settings → Secrets and variables → Actions.

| Secret | Used by | How to produce it |
|---|---|---|
| `TMDB_API_KEY` | release, QA | From your TMDB account |
| `GOOGLE_SERVICES_JSON_BASE64` | release, QA | `base64 -i app/google-services.json \| pbcopy` |
| `PEKSERIES_KEYSTORE_BASE64` | release | `base64 -i upload.jks \| pbcopy` |
| `PEKSERIES_KEYSTORE_PASSWORD` | release | Keystore password |
| `PEKSERIES_KEY_ALIAS` | release | Signing key alias |
| `PEKSERIES_KEY_PASSWORD` | release | Signing key password |
| `QA_KEYSTORE_BASE64` | QA, stored in the `qa` environment | See [Test builds for QA](#test-builds-for-qa) |
| `PLAY_SERVICE_ACCOUNT_JSON` | release, stored in the `play-store` environment | JSON key of a Google Cloud service account that is invited in Play Console → Users and permissions (paste whole file) |

### Test builds for QA

Push a tag `test-<version>.<build number>`, on any commit, also before the merge:

```bash
git tag test-1.11.83.1 && git push origin test-1.11.83.1
```

About ten minutes later the testers get `devDebug` and `prodDebug` in Firebase App
Tester, with the tag and the changes of this version. Raise the last number for the next
build: `test-1.11.83.2`. The version must match `version.properties`. A `test-` tag
never reaches Google Play.

Both can be installed at the same time. The one with the DEV badge on the icon is
`devDebug`, which also has Chucker.

Set up once:

1. Firebase console → App Distribution → **Get started**, once for each of the two Android apps (choose the app at the top).
2. In Google Cloud Shell, in a clone of this repo. Run it again to add testers:

```bash
bash .github/scripts/setup-qa-build.sh <project-id> <tester email>
```

3. Settings → Environments → New environment, named `qa`, open only to tags `test-*`. Add the two variables that the script prints.
4. Add the debug key that Firebase already knows, so that Google sign-in works in the test builds:

```bash
base64 -i ~/.android/debug.keystore | gh secret set QA_KEYSTORE_BASE64 --env qa --repo AxmedStark/PekSeries
```

### Release approval, set up once

Settings → Environments → New environment, named `play-store`:

1. Turn on **Required reviewers** and add yourself. Leave "Prevent self-review" off if you work alone.
2. Add `PLAY_SERVICE_ACCOUNT_JSON` under the environment's secrets.

A release without this approval rule is refused.

### Cutting a release

1. Bump `VERSION_MAJOR` / `MINOR` / `PATCH` in `version.properties` and update `CHANGELOG.md`.
2. Tag and push:

```bash
git tag rel-1.11.83.1 && git push origin rel-1.11.83.1
```

3. Wait for the build, then open the run on GitHub and approve the upload.

The release is refused if the commit is not on `main`, CI has not passed on it,
the tag does not match `version.properties`, or `CHANGELOG.md` has no entry for
the version. The rules are in `.github/scripts/check-release.sh`.

The last number of the tag is the build number, from 1 to 999. Raise it for every
upload of the same version, because Google Play takes each `versionCode` only
once. It has nothing to do with the numbers of the `test-` tags. A tag goes to the **internal** track; run the
workflow by hand, with a new build number, to choose another. Production goes to 10% of users first unless
you choose another share. Raise it in Play Console once the release looks healthy.

The `mapping.txt` is uploaded to Play alongside the bundle so crash reports are
deobfuscated, and kept as a build artifact for 90 days. Crashlytics gets its own
copy during the build.

## Startup benchmark

`:benchmark` opens the app ten times from a cold start and measures how long the
first frame and the loaded Home screen take. Use a real phone, emulator numbers
mean nothing. Keep it charged and unlocked.

```bash
./gradlew :app:installProdBenchmark :benchmark:installBenchmark
```

Open the app once and sign in, otherwise it measures the login screen. If the
install fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`, the phone has a build
signed with another key: uninstall that one first, which signs you out. Then:

```bash
adb shell am instrument -w -e class az.pekstudios.pekseries.benchmark.StartupBenchmark az.pekstudios.pekseries.benchmark/androidx.test.runner.AndroidJUnitRunner
```

Do not use `connectedCheck` here: it removes the app afterwards, sign-in included.

Compare only runs from the same phone and network. Since 1.11.28 "loaded" means
the saved shows are on screen, not that the server has answered. An error screen
counts as loaded too.

## Baseline profile

`app/src/main/baseline-prof.txt` lists the code the main screens run, so the phone
compiles it at install time and not while the user waits. The file is recorded,
never edited by hand. Record it again after a big change to these screens or an
upgrade of Compose.

It needs a phone with Android 14 or newer, unlocked and signed in: on older ones
the recording would remove the app first. It only opens and scrolls screens. R8
renames classes, so record on a build without it:

```bash
./gradlew :app:installProdBenchmark :benchmark:installBenchmark -Ppek.keepNames=true
```

```bash
adb shell am instrument -w -e class az.pekstudios.pekseries.benchmark.BaselineProfileGenerator az.pekstudios.pekseries.benchmark/androidx.test.runner.AndroidJUnitRunner
```

```bash
adb shell cat /sdcard/Android/media/az.pekstudios.pekseries.benchmark/BaselineProfileGenerator_mainScreens-baseline-prof.txt > app/src/main/baseline-prof.txt
```

Then install the normal build again and run the [startup benchmark](#startup-benchmark).

## Crash reports

Release builds send crashes to Firebase Crashlytics, together with errors logged
through `Timber.e` with an exception. Warnings are added to the next report as
notes. Debug builds send nothing, see `app/src/debug/AndroidManifest.xml`.

A release built by hand does not upload its `mapping.txt`, so its crashes are not
readable. Add `-Ppek.uploadCrashMapping=true` if you need them to be.

## Cloud Functions

The push backend lives in `functions/`. `checkNewEpisodes` runs on the hour,
reads the TVMaze schedules and sends a high-priority data message to the
`show_{id}` topic for every episode of the last hour. TVMaze lists TV per
country, so only the countries in `TV_COUNTRIES` (`functions/episodes.js`) are
covered; streaming is worldwide.

A run that can't load every schedule fails before it sends anything, and Google
repeats it up to five times within the hour. From five minutes after the hour a
repeat goes ahead without the missing schedules, unless all of them are missing.
An outage of about 45 minutes or more still loses that hour.

Google sends an email when a run loses notifications, and when no run has
finished for almost two hours. A failure that a repeat fixes sends none. Set it
up once: in Google Cloud Shell, as project owner, run
`bash .github/scripts/setup-push-alert.sh <project-id>` from a clone of this repo.
It ends with a test email, which can take up to 15 minutes.

```bash
cd functions && npm install
npm test
```

The function and `firestore.rules` are deployed by GitHub Actions: merge a
change, then approve the run. Edits made in the Firebase console are overwritten
by the next deploy. Set it up once:

1. Settings → Environments → New environment, named `firebase`. Turn on **Required reviewers** and add yourself.
2. In Google Cloud Shell, as project owner, run `bash .github/scripts/setup-firebase-deploy.sh <project-id>` from a clone of this repo.
3. Add the two values it prints under the environment's **variables**. They are not secret.

No key is stored: Google accepts only approved runs of this repo's `main`.

## Testing

Unit tests cover the domain, data, UI and feature modules. The shared fakes live
in `:core:testing`, which also brings the test tools of `:platform:testing`, so a
module under test only needs `testImplementation(projects.core.testing)`.

```bash
./gradlew test
```

The tests of `:platform:ui` and `:core:ui` also draw their shared parts and
compare them with the pictures in `src/test/pictures` of the module. If one
fails, the old and new look are side by side in its `build/outputs/roborazzi`
(on CI: in the `test-reports` artifact). If the change is wanted, save the new
pictures with `./gradlew recordRoborazziDebug` and commit them.

## License

All rights reserved. The code is public to read, not to reuse: see [LICENSE](LICENSE).
