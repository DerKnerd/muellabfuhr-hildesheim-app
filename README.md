This is a Kotlin Multiplatform project targeting Android, iOS.

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/sharedLogic](./sharedLogic/src) is for the code that will be shared between app targets in the project.
  The most important subfolder is [commonMain](./sharedLogic/src/commonMain/kotlin). If preferred, you
  can add code to the platform-specific folders here too.

* [/sharedUI](./sharedUI/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./sharedUI/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./sharedUI/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./sharedUI/src/jvmMain/kotlin)
    folder is the appropriate location.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Android end-to-end tests

- Run tests on connected Android devices: `./gradlew :androidApp:connectedDebugAndroidTest`
- Run the complete emulator matrix: `./gradlew :androidApp:androidE2eMatrixGroupDebugAndroidTest`

The managed emulator matrix runs phone and tablet profiles on API 28 and API 37, the API levels verified by the E2E suite. It uses Google APIs system images for the app's maps integration; install the API 28 x86 and API 37 x86_64 system images through Android SDK Manager before running the full matrix.

### Running iOS UI tests

Run the end-to-end UI suite on the iPhone Duo, latest iPhone, and 11-inch iPad simulators:

```sh
for destination in \
  'platform=iOS Simulator,name=iPhone Duo,OS=latest' \
  'platform=iOS Simulator,name=iPhone 18 Pro,OS=latest' \
  'platform=iOS Simulator,name=iPad Pro 11-inch (M5),OS=latest'
do
  xcodebuild test \
    -project iosApp/iosApp.xcodeproj \
    -scheme iOSE2E \
    -destination "$destination" \
    -parallel-testing-enabled NO \
    CODE_SIGNING_ALLOWED=NO || exit 1
done
```

The UI tests set the `firstSync` preference at launch so they can exercise the app without depending on a live data sync.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…