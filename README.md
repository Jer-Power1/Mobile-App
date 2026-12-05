# Movie Vault

## Project Overview

Movie Vault is an Android application developed using Kotlin and
Android Studio for the Mobile App Development CA2 assignment
at South East Technological University (SETU).

The application allows users to manage a personal movie collection,
keep track of release dates and save cinema locations using an
interactive map.

The project was developed incrementally using the Placemark
laboratory exercises as a foundation, with additional features
adapted to suit the movie application.

## Features

### Movie Management

- Add new movies.
- View saved movies in a RecyclerView.
- Edit existing movie details.
- Delete movies with a confirmation dialog.
- Select movie release dates using a DatePicker.
- Filter movies by release month.
- Select movie posters from device storage.
- Validate movie details before saving.

### Cinema Locations

- Select cinema locations using OpenStreetMap.
- Select the current device location.
- Save latitude and longitude coordinates with movies.
- Display saved cinema locations on an interactive map.
- View movie details by selecting map markers.
- Edit movies directly from the cinema map.

### Data Persistence

- Store movie data locally using JSON.
- Automatically load saved movies when the app starts.
- Preserve movie data after restarting the application.
- Save the selected theme using SharedPreferences.

### User Interface

- Material 3 application theme.
- Custom splash screen.
- Navigation drawer.
- Light and dark modes.
- Consistent colours, buttons and movie cards.
- Centralised XML string and colour resources.

## Technologies Used

| Technology | Purpose |
| --- | --- |
| Kotlin | Application programming language |
| Android Studio | Development environment |
| Android SDK | Android application development |
| XML | Layouts, themes and resources |
| Material Design | User interface components |
| RecyclerView | Displaying movie collections |
| Gson | JSON data persistence |
| osmdroid | OpenStreetMap integration |
| Timber | Application logging |
| SharedPreferences | Theme preference persistence |
| JUnit | Unit testing |
| Git and GitHub | Version control and project management |

## Installation

### Requirements

- Android Studio
- Android SDK 37
- Android emulator or physical Android device
- Minimum Android API level 25
- Internet connection for loading map tiles

### Running the Application

1. Clone the GitHub repository:

   git clone https://github.com/Jer-Power1/Mobile-App.git

2. Open the project in Android Studio.
3. Allow Gradle to synchronise the project dependencies.
4. Select an Android emulator or physical device.
5. Click Run to build and launch the application.

## Using Movie Vault

1. Open the application.
2. Select Add a Movie.
3. Enter a movie title and description.
4. Select a release date.
5. Optionally select a movie poster and cinema location.
6. Save the movie.
7. Open Explore My Movies to view the collection.
8. Tap a movie to edit it or long press to delete it.
9. Open View Cinema Map to explore saved cinema locations.
10. Use the navigation drawer to switch between light and dark modes.