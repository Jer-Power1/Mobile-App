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

1. Clone the GitHub repository into a suitable workspace
   if you do not already have a local copy:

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

## Application Architecture

The application uses the Model-View-Presenter (MVP) architecture
for its main movie management and map features.

MVP separates the application into three main responsibilities.

### Model

The model manages application data and storage.

- Movie.kt represents an individual movie.
- MovieList.kt manages the movie collection.
- MovieList handles creating, retrieving, updating and deleting movies.
- MovieList also manages JSON loading and saving.
- Movie validates movie details before they are saved.

### View

The view manages the user interface and user interactions.

- Displays movie information.
- Handles button clicks and input fields.
- Displays validation messages and dialogs.
- Renders maps and markers.
- Passes user actions to the presenter.

### Presenter

The presenter manages application logic and communicates
between the view and model.

- Retrieves movie data from the model.
- Handles movie creation and editing.
- Handles movie filtering and deletion.
- Validates selected locations.
- Supplies information to the view.

The home screen remains a simple activity because it mainly
handles navigation between application features.

### Project Structure

The main Kotlin source code is located in:

app/src/main/java/org/setu/movieapp/

| Package | Responsibility |
| --- | --- |
| main | Application startup and shared application data |
| models | Movie data, validation and JSON persistence |
| helpers | Theme preference management |
| views.home | Home screen and navigation drawer |
| views.addedit | Movie creation and editing |
| views.movielist | Movie list, filtering and deletion |
| views.mappicker | Cinema location selection |
| views.maplist | Saved cinema locations and movie details |

### Example MVP Workflow

When the user saves a movie:

1. AddEditView receives the save button click.
2. AddEditPresenter handles the save request.
3. The presenter checks the entered movie details.
4. MovieList creates or updates the movie.
5. The model saves the updated collection to JSON.
6. The presenter instructs the view to display the result.

This separation makes the application easier to maintain
and allows model validation to be tested independently.

## JSON Persistence

Movie data is stored locally in a file named movie_list.json.

The file is located in the application's internal storage.

Gson converts the movie collection into JSON when saving
and converts the JSON back into Movie objects when loading.

When the application starts:

1. MovieApplication initialises the application.
2. AppData initialises the shared MovieList.
3. MovieList attempts to load the saved JSON file.
4. Saved movies are validated and made available to the application.

The collection is saved after successful create, update
and delete operations.

AtomicFile is used to reduce the risk of incomplete file writes.

If saved data cannot be loaded, the application reports an error
and blocks changes to avoid overwriting the existing saved file.

## Cinema Map Implementation

The application uses osmdroid to display OpenStreetMap maps.

Each movie can optionally contain latitude and longitude values
representing a selected cinema location.

The user can select a location manually by interacting with
the map or by requesting the current device location.

Location permissions are requested when required.

The selected coordinates are returned to the movie form
and saved with the movie details.

The cinema map displays markers for movies with valid
saved locations.

Selecting a marker displays the associated movie title,
description, release date and poster.

The map automatically adjusts its position and zoom to
display saved cinema locations.

## Validation

Validation is performed before movie data is saved.

The application checks:

- Movie titles cannot be empty or contain only whitespace.
- A release date must be selected.
- Release days must be whole numbers between 1 and 31.
- Release months must be whole numbers between 1 and 12.
- Latitude must be between -90 and 90.
- Longitude must be between -180 and 180.
- Both coordinates must be present when a location is saved.
- Invalid numerical values are rejected.

Movie posters, descriptions and cinema locations are optional.

Validation messages are displayed using centralised
Android string resources.

## Theme Management

The application supports light and dark modes.

The selected theme is saved using SharedPreferences
and restored when the application starts.

Separate colour resources are provided in the values
and values-night resource folders.

The application uses a Material 3 DayNight theme.

User-facing strings, colours and formatted messages are
centralised in XML resources to improve maintainability.

## Testing

### Unit Testing

The project contains 20 JUnit model tests in MovieTest.kt.

The tests cover:

- Valid movie details.
- Empty and blank movie titles.
- Invalid release days and months.
- Fractional and invalid numerical dates.
- Minimum and maximum release date values.
- Optional cinema locations.
- Valid and invalid coordinates.
- Missing latitude or longitude values.
- Copying movie objects without changing the original.

### Build Verification

The following Gradle tasks are used to verify the application:

    .\gradlew.bat assembleDebug
    .\gradlew.bat testDebugUnitTest
    .\gradlew.bat lintDebug

The combined application build, unit test task and Android
Lint task completed successfully after the string resource
and theme compatibility improvements.

Android Lint reported no blocking errors after the
compatibility fixes. Non-blocking warnings remain.

### Manual Testing Checklist

- Create, edit and delete movies.
- Check title and release date validation.
- Filter movies by release month.
- Select and display movie posters.
- Select cinema locations manually.
- Request the current device location.
- Display saved cinema markers.
- Restart the application and check saved movie data.
- Switch between light and dark modes.
- Restart the application and check the saved theme.

## Version Control

Git and GitHub were used throughout development.

The project uses:

- Incremental commits.
- GitHub issues.
- Feature branches.
- Pull requests.
- Merging completed features into the main branch.

Features were developed in separate stages to maintain
a clear development history.

## Known Limitations

- Movie data is stored locally on the device.
- Firebase and cloud synchronisation are not implemented.
- User authentication is not implemented.
- Map tiles require an internet connection when not cached.
- Current location accuracy depends on device permissions
  and available location providers.
- Movies sharing the same cinema coordinates may have
  overlapping map markers.
- Release dates store the day and month rather than a full year.
- Model validation checks day and month ranges independently.
- Unsaved form data may be lost during activity recreation.
- Automated tests focus on model validation rather than
  complete user interface and location testing.
- Some non-blocking Android Lint warnings remain.

## Future Improvements

Possible future improvements include:

- Cloud storage using Firebase.
- User accounts and authentication.
- Full release dates including the year.
- Automatic movie information and poster retrieval.
- Improved handling of overlapping cinema markers.
- Additional presenter and user interface tests.
- Improved handling of unsaved form state.

These features are not included in the current implementation.

## References

### Module Resources

- Tamas Grosz, SETU Mobile App Development lectures.
- SETU Placemark laboratory exercises.
- Model-View-Presenter lecture slides (mvp.pdf).
- Placemark MVP lecture slides (mvp-placemark.pdf).
- Mobile App Development Assignment 2 specification.

The Placemark laboratory exercises provided the foundation
for application development, navigation, persistence,
maps and architectural organisation.

### Technical Documentation

- Kotlin:
  https://kotlinlang.org/docs/home.html

- Android Developers:
  https://developer.android.com/

- RecyclerView:
  https://developer.android.com/develop/ui/views/layout/recyclerview

- Android DatePicker:
  https://developer.android.com/develop/ui/views/components/pickers

- Android location permissions:
  https://developer.android.com/develop/sensors-and-location/location/permissions

- Android application storage:
  https://developer.android.com/training/data-storage/app-specific

- SharedPreferences:
  https://developer.android.com/training/data-storage/shared-preferences

- Android dark theme:
  https://developer.android.com/develop/ui/views/theming/darktheme

- Android splash screen:
  https://developer.android.com/develop/ui/views/launch/splash-screen

- Android string resources:
  https://developer.android.com/guide/topics/resources/string-resource

- Material Design 3:
  https://m3.material.io/

- Gson:
  https://github.com/google/gson

- osmdroid:
  https://github.com/osmdroid/osmdroid

- OpenStreetMap:
  https://www.openstreetmap.org/

- Timber:
  https://github.com/JakeWharton/timber

- JUnit 4:
  https://junit.org/junit4/

- Git:
  https://git-scm.com/doc

- GitHub:
  https://docs.github.com/

### Map Attribution

Map data is provided by OpenStreetMap contributors.

https://www.openstreetmap.org/copyright

## ## AI Usage and Disclosure

OpenAI ChatGPT was used as a development support tool throughout this project, alongside the SETU lectures and Placemark laboratory exercises.

AI assistance was used for:

- Adapting laboratory examples to the movie application.
- Generating and refining Kotlin and XML code.
- Troubleshooting errors and debugging functionality.
- Understanding MVP architecture and Android development concepts.
- Assisting with unit tests and code improvements.
- Supporting GitHub workflows and project documentation.

The application was developed incrementally, with individual features implemented, integrated and checked throughout development.

I managed the project requirements, feature selection, code integration, build verification and version control using Android Studio and GitHub.

AI was used to support the development process, rather than as an independent replacement for the entire project.

**AI Tool:** OpenAI ChatGPT (https://chatgpt.com/)

## Repository

https://github.com/Jer-Power1/Mobile-App

Developed for the SETU Mobile App Development CA2 assignment.