# Flow Sample

[![CI](https://github.com/halilozel1903/FlowSample/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/FlowSample/actions/workflows/ci.yml)

Kotlin `Flow`, `LiveData`, `StateFlow` and `SharedFlow` next to each other on one Jetpack Compose screen, so you can see how they differ.

| Flow, LiveData, StateFlow and SharedFlow on one screen |
| :---: |
| <img src="docs/screenshots/event.png" width="220" alt="Flow, LiveData, StateFlow and SharedFlow on one screen"> |

## Which one to use

| | Holds a value | A new collector gets | Use it for |
| --- | --- | --- | --- |
| `Flow` | No | The whole sequence, from the start | A stream of values that is produced on demand |
| `LiveData` | Yes | The current value | Existing code, mostly with Java and XML layouts |
| `StateFlow` | Always | The current value | Screen state |
| `SharedFlow` | No, unless you set `replay` | Only what is sent from now on | One-time events, such as a message |

## What the screen shows

- **Flow**: a countdown from 13. `filter` and `map` turn it into the squares of the multiples of four. `mapLatest` needs two seconds for each number, but the next number arrives after one second and cancels it, so only the last one gets through.
- **LiveData and StateFlow**: the buttons count up. Turn the phone and both values are still there.
- **SharedFlow**: the button sends an event, and the screen shows it once in a snackbar.

All of it is in [`FlowViewModel.kt`](app/src/main/java/com/halil/ozel/flowsample/FlowViewModel.kt). The screen collects with `collectAsStateWithLifecycle`, which stops while the app is in the background.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/FlowSample.git
cd FlowSample
./gradlew installDebug
```

The app needs Android 8.0 (API 26) or newer. `./gradlew testDebugUnitTest` runs the unit tests.
