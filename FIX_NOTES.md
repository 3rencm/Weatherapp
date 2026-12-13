# Fix notes

> **This fork was fixed with AI assistance.** The diagnosis, the code changes and the home screen
> widget in this repository were produced by an AI coding agent (MiniMax Code), not by hand. The
> original project is [furkanaskin/Weatherapp](https://github.com/furkanaskin/Weatherapp) by
> Furkan Aşkın, which is licensed under the MIT license and remains the upstream project. Review
> the diff before you use it.

The app did not work anymore. There were two independent problems.

## 1. The city search was dead (Algolia Places was shut down)

`SearchCitiesRemoteDataSource` used `com.algolia.search.saas.places.PlacesClient`, which talks to
`places-dsn.algolia.net`. That host no longer resolves, so every search failed with
`Can't find '<city>'. Please try another one.` (this is the exact error reported in
[upstream issue #40](https://github.com/furkanaskin/Weatherapp/issues/40)).

Because the first screen of the app is "pick a city", nothing could be reached after the splash
screen, which made the whole app look broken.

**Fix:** the search now uses the OpenWeatherMap geocoding API
(`https://api.openweathermap.org/geo/1.0/direct`) with the API key that is already part of the
project, so no new credentials are needed. The Algolia dependency, its models and its keys were
removed.

## 2. The project could not even be built

* `maven.fabric.io` answers `403 Forbidden` and Bintray/JCenter is empty, so
  `com.mikhaellopez:rxanimation`, `com.loopeer.lib:shadow` and
  `com.algolia:algoliasearch-android` could not be resolved and the build failed during
  dependency resolution.
  `RxAnimation` and `Shadow` are now shipped as local `.aar` files in `app/libs`, so the build no
  longer depends on a repository that is gone.
* `kotlin-reflect` and `moshi-kotlin` were not used by the app (Moshi codegen adapters are used),
  but their multi-release jar made the R8 release build fail with
  `Type ... is defined multiple times`. Both were removed.
* `-XX:MaxPermSize=2048m` in `gradle.properties` is not a valid JVM option on JDK 17, so the
  Gradle daemon refused to start with the JDK that current Android Studio versions ship. Removed.
* All traffic now goes over `https`, so `android:usesCleartextTraffic` was dropped from the
  manifest.

## How to verify

```bash
./gradlew assembleDebug assembleRelease testDebugUnitTest
```

* debug APK: `app/build/outputs/apk/debug/weatherapp-debug.apk`
* release APK: `app/build/outputs/apk/release/weatherapp-release.apk`

The release build is signed with the debug key, exactly like the upstream release workflow did, so
the APK can be installed directly.

## Note about the API key

`Constants.NetworkService.API_KEY_VALUE` is the key that was already committed in this
repository. It still works for both the forecast and the geocoding endpoints, but it is a public
key with a public quota. For a fork of your own, create a key at
<https://home.openweathermap.org/api_keys> and replace it there.

## Home screen widget

`WeatherWidgetProvider` adds a home screen widget that shows the current weather of the selected
city: city name, temperature, the weather icon and the time of the last update.

* Add it from the launcher: long press the home screen → **Widgets** → **Weatherapp**.
* It reads the city that was selected in the app, so open the app and pick a city at least once.
* It refreshes every 30 minutes, when the user taps the refresh button in the widget and right
  after a new city is selected in the app.
* Tapping the widget opens the app.

The widget is a plain `AppWidgetProvider` with `RemoteViews`, so it works with the toolchain of
this project (AGP 4.2 / API 30) and does not need Glance or a newer compile SDK.
