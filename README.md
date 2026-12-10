# LandMarkApp

LandMarkApp is an Android application for viewing and managing geographic landmarks. It uses the project’s remote REST API and presents landmark records on an OpenStreetMap map and in a list.

## Features

- Browse server-provided landmarks on a map centered on Bangladesh.
- Browse landmark titles, coordinates, and available images in a list.
- Create a landmark with a title, latitude, longitude, and optional image selected with Android’s photo picker.
- Edit a landmark’s title and coordinates, or delete it from the map marker sheet.
- Validate required titles and coordinate formats and ranges before sending requests.
- Show retry controls when the map or records request fails.

Image selection and upload are available when creating a record. Editing an existing record does not replace its image because the current update request sends only the ID, title, latitude, and longitude.

## Technologies

- Kotlin and Android SDK (minSdk 23, compileSdk 36)
- AndroidX Fragments, Activity Result APIs, and RecyclerView
- Material Components
- Retrofit, Gson, and OkHttp for REST requests
- Glide for image loading
- OSMDroid for map display

Direct dependency versions are pinned in gradle/libs.versions.toml.

## Project structure

~~~text
app/src/main/java/com/cse489/landmarkapp/
  ApiClient.kt                 Retrofit setup and API base URL
  Landmark.kt                  Landmark response model
  LandmarkApi.kt               GET, POST, PUT, and DELETE requests
  LandmarkAdapter.kt           Records list adapter
  LandmarkInputValidator.kt    Shared form validation
  LandmarkImageUrl.kt          Image URL resolution
  NewEntryFragment.kt          Create form and image upload
  OverviewFragment.kt          Map, marker actions, and editing
  RecordsFragment.kt           Landmark list
~~~

The single MainActivity hosts three fragments. The map and records screens fetch landmarks with GET; creating, editing, and deleting use the corresponding API request in LandmarkApi.

## Requirements

- Android Studio with Android SDK Platform 36 installed
- JDK 17 or newer to run the Gradle/Android Gradle Plugin build
- Internet access for Gradle dependency downloads, map tiles, and API requests

The app’s Java and Kotlin bytecode targets remain Java 11; this is separate from the JDK used to run Gradle.

## Build and run

1. Clone this repository and open it in Android Studio.
2. Install Android SDK Platform 36 when prompted.
3. Use JDK 17 or newer for the Gradle JDK setting.
4. Sync Gradle, then run the app configuration on a device or emulator.

From the repository root, a debug APK can also be built with:

~~~powershell
.\gradlew.bat assembleDebug
~~~

The app uses the API base URL https://labs.anontech.info/cse489/t3/, declared in ApiClient.kt. It does not require a local API key or password. Requests and map tiles require an internet connection.

## API requests

The API endpoint is https://labs.anontech.info/cse489/t3/api.php.

| Operation | Request |
| --- | --- |
| Read | GET /api.php |
| Create | POST /api.php as multipart form data with title, lat, lon, and optional image |
| Update | PUT /api.php as URL-encoded id, title, lat, and lon |
| Delete | DELETE /api.php?id={id} |

The app uses the existing endpoint and request formats in this repository. It does not control the availability or behavior of the remote service.

## Testing

Run local validation tests with:

~~~powershell
.\gradlew.bat testDebugUnitTest
~~~

Run the navigation smoke test on a connected Android device or emulator with:

~~~powershell
.\gradlew.bat connectedDebugAndroidTest
~~~

Build the debug variant with assembleDebug. Android Studio can also run the app’s lintDebug task.

## Known limitations

- The API endpoint is fixed in ApiClient.kt; there is no in-app server configuration.
- Images can be selected and sent when creating a record, but existing images cannot be changed through the current edit form.
- Images are not resized before upload.
- New-entry coordinates are entered manually; GPS lookup and offline storage are not implemented.
- Map tiles and landmark records are unavailable without a network connection.
- This repository does not currently include screenshots or a declared software license.
