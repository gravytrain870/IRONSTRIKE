# Iron Strike

An original offline Android 2D run-and-gun arcade game. All graphics are drawn in Java with Android Canvas; no external assets, copyrighted game sprites, network service, or game engine are required.

## Build on GitHub

1. Create a new repository named `IronStrike` on GitHub.
2. Extract the project ZIP. Upload the contents, not an enclosing `IronStrike` folder, to the repository root. `settings.gradle`, `build.gradle`, `gradle.properties`, `app/`, `tests/` and `.github/` must sit at the root. Hidden files/folders must be included. GitHub web upload may not include `.github/`; if missing, use Add file > Create new file and type `.github/workflows/build.yml`, then copy its contents from the ZIP and commit. Do not put it inside `app/`.
3. Open Actions > Build Iron Strike APK. If it did not run automatically, select Run workflow on the main branch. The workflow runs Java gameplay tests and builds an Android debug APK.
4. Open a successful workflow run, scroll to Artifacts and download `Iron-Strike-APK`. Extract the artifact ZIP and install `app-debug.apk` on your Android device. Android may prompt you to permit installs from your browser or file manager.

## Play

- Left/right: move. Jump over gaps and onto ledges.
- FIRE: hold for continuous shooting. UP + FIRE aims up; combine with movement to aim diagonally. DUCK crouches on the ground or aims down in the air.
- Pick up S for spread shot, R for rapid fire and + for health.
- Three lives and three hit points per life. Reach checkpoints to respawn farther into the stage. Defeat the boss and run to the exit to advance.
- Pause using the upper-right icon. High scores are saved locally. Current mission progress is not saved after the app process is killed.
- Optional physical keyboard: arrows or WASD, Space to jump, X to fire, Enter to start/pause. Basic digital gamepad buttons are supported.

## Local build

Requires JDK 17, Gradle 8.9, Android SDK platform 35 and build tools 34.0.0. Open the project in Android Studio with these installed, or run `gradle assembleDebug` from the root. The project deliberately uses the GitHub Gradle setup action instead of a bundled Gradle wrapper.

## Test the simulation without Android

```sh
mkdir -p /tmp/iron-tests
javac -d /tmp/iron-tests app/src/main/java/com/ironstrike/game/StageGame.java tests/StageGameTest.java
java -cp /tmp/iron-tests com.ironstrike.game.StageGameTest
```

Version 1 is single-player, with three environments, procedural 2D graphics and no audio. The simulation tests passed in the creation environment. Full Android compilation and on-device testing have not been performed there because the Android SDK is unavailable.
