
# LandmarkApp

LandmarkApp is an Android application developed for the CSE 489 Mobile Application Development midterm lab exam.
The app communicates with a remote REST API to create, read, update, and delete landmark records stored on a backend server.
Each landmark includes a title, geographic coordinates, and an image.
this is the Debugapk version link
https://drive.google.com/file/d/1LCayzKCIwO82nS0BA4CV5AM_aHdw5vD3/view?usp=sharing

The application consists of three main screens accessible through a bottom navigation bar:

1. Overview – Map view of all landmarks
2. Records – List view of all landmarks
3. New Entry – Form for creating new landmarks



## App Summary

LandmarkApp is designed to help users view and manage geographic landmarks in Bangladesh. It retrieves data from the provided REST API and displays it in both map and list formats. Users can add new landmarks, edit existing entries, and delete outdated or incorrect information.
All network interactions are performed through Retrofit, and images are loaded using Glide.

---

## Features

### 1. Navigation and Layout

* Uses a single-activity architecture with multiple fragments.
* Bottom navigation bar provides access to:

  * Map view
  * Records list
  * Landmark creation form

### 2. Map-Based Display (Overview)

* Displays an interactive map centered on Bangladesh.
* All landmarks are shown using custom markers.
* Tapping a marker opens a bottom sheet with:

  * Title
  * Thumbnail image
  * Edit and Delete options
* Updates and deletions refresh the map automatically.

### 3. List-Based Display (Records)

* Uses RecyclerView and CardView to present landmarks cleanly.
* Each list item includes:

  * Title
  * Latitude and longitude
  * Thumbnail image
* Data is loaded directly from the server using GET requests.

### 4. Landmark Creation (New Entry)

* Provides a form with fields for:

  * Title
  * Latitude
  * Longitude
  * Image preview placeholder
* On submission, the app sends a POST request to create the record.
* Shows a Snackbar message on successful creation.

### 5. CRUD Operations

* **Create** – POST request from New Entry screen
* **Read** – GET request on Overview and Records screens
* **Update** – PUT request from the map bottom sheet
* **Delete** – DELETE request from the map bottom sheet

### 6. Error and Feedback Handling

* Snackbar used for confirmation messages.
* AlertDialog used for data load failures.
* Toasts used for secondary status messages.

---

## Technologies Used

* **Kotlin**
* **Android SDK (minSdk 23)**
* **Retrofit + Gson** for networking
* **OkHttp** for HTTP requests
* **Glide** for image loading
* **OSMDroid** for interactive maps
* **RecyclerView / CardView**
* **Material Design components**

---

## REST API Information

Base URL:

```
https://labs.anontech.info/cse489/t3/api.php
```

### GET (Retrieve Landmarks)

* Returns a JSON array containing:

  * id
  * title
  * lat
  * lon
  * image

### POST (Create Landmark)

* Requires multipart/form-data:

  * title
  * lat
  * lon
  * image (optional)

### PUT (Update Landmark)

* Requires x-www-form-urlencoded:

  * id
  * title
  * lat
  * lon
  * image (optional)

### DELETE (Delete Landmark)

* Requires:

  ```
  DELETE /api.php?id={id}
  ```

---

## Setup Instructions

### Requirements

* Android Studio (Giraffe or newer recommended)
* JDK 11
* Internet connection (for API calls and map tiles)

### Steps

1. Clone the repository:

   ```
   git clone https://github.com/Riyad-69/LandmarkApp.git
   ```
2. Open the project in Android Studio.
3. Allow Gradle to download dependencies.
4. Connect a device or open an emulator.
5. Run the project.

The app should start on the Overview (map) screen.

---

## How to Use the Application

### Viewing Landmarks

* Use the Overview tab to see markers on the map.
* Use the Records tab to browse a list of all landmarks.

### Creating a New Landmark

* Open the New Entry tab.
* Enter title, latitude, and longitude.
* Tap “Save Landmark.”
* A Snackbar confirms success.

### Editing a Landmark

* Tap a marker on the map.
* Select “Edit.”
* Modify the values and save.

### Deleting a Landmark

* Tap a marker on the map.
* Select “Delete.”
* The marker and list entry are removed after successful deletion.

---

## Known Limitations

* Image upload (selecting from gallery and uploading via POST) is not fully implemented.
* GPS auto-detection for new entries is not implemented; values must be entered manually.
* Image resizing to 800×600 before upload is not implemented.
* Swipe-to-edit/delete is not implemented in the Records list view.
* Offline caching (Room/SQLite) is not included.
* Some operations still use Toast messages instead of more advanced UI components.

---

## Academic Integrity and Tools Used

* All core logic, UI design, and API integration were written by the student.
* Documentation and official examples were used for:

  * Retrofit configuration
  * Glide usage
  * OSMDroid map implementation
* AI tools were used only for explanation and refinement, and all generated code was reviewed and customized by the student.

---

## Possible Future Improvements

* Implement file picker and image upload in POST and PUT operations.
* Auto-detect user location and autofill coordinates.
* Resize images automatically before sending them to the API.
* Add swipe actions to the Records screen.
* Add offline data caching for improved performance.
