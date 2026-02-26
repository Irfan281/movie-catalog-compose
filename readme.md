# Movie Catalog Compose

A modern Android movie catalog app built with Jetpack Compose that displays movies from The Movie Database (TMDB) API. Users can browse movies by category, view details, and save favorites to a local database.

## Features

- **Browse Movies**: View movies in 4 categories (Now Playing, Popular, Top Rated, Upcoming)
- **Movie Details**: View detailed information including overview, rating, runtime, genres, budget, and revenue
- **Favorites**: Save movies to favorites using Room database
- **Offline Support**: Favorites are persisted locally
- **Modern UI**: Built with Material 3 and Jetpack Compose

## Tech Stack

- **UI Framework**: Jetpack Compose with Material 3
- **Navigation**: Navigation Compose with type-safe navigation
- **Dependency Injection**: Dagger Hilt
- **Networking**: Retrofit + OkHttp + Kotlinx Serialization
- **Image Loading**: Coil
- **Local Database**: Room
- **Async Operations**: Kotlin Coroutines + Flow
- **Build**: Gradle with Kotlin DSL + Version Catalog

## Project Structure

```
app/src/main/java/com/example/moviecatalogcompose/
├── data/
│   ├── local/           # Room database, DAOs, entities
│   ├── remote/          # Retrofit API, interceptors
│   └── repository/      # Repository implementations
├── domain/
│   ├── model/           # Data models (Movie, MovieDetail, FavoriteMovie)
│   └── repository/      # Repository interfaces
├── di/                  # Dependency injection modules
├── ui/
│   ├── components/      # Reusable UI components
│   ├── home/            # Home screen with category tabs
│   ├── favorite/        # Favorites screen
│   ├── detail/          # Movie detail screen
│   ├── navigation/      # Navigation routes
│   └── theme/           # App theme and colors
└── MainActivity.kt      # Main activity with navigation setup
```

## Requirements

- **Android Studio**: Ladybug (2024.2.1) or newer
- **JDK**: 17 or higher
- **Android SDK**: API 36
- **Minimum Android Version**: API 24 (Android 7.0)

## Setup Instructions

### 1. Get TMDB API Key

1. Create an account at [https://www.themoviedb.org/](https://www.themoviedb.org/)
2. Go to your account settings → API
3. Request an API key (choose "Developer" option)
4. Copy your API key

### 2. Configure API Key

1. Copy the example secrets file:
   ```bash
   cp secrets.properties.example secrets.properties
   ```

2. Open `secrets.properties` and add your TMDB API key:
   ```properties
   tmdb_api_key=your_actual_api_key_here
   ```

> **Note:** `secrets.properties` is gitignored - your API key will NOT be committed to version control. The `secrets.properties.example` file is committed as a template for other developers.

### 3. Build and Run

#### Option A: Command Line

```bash
# 1. Make sure you have the secrets.properties file created
cat secrets.properties

# 2. Build the debug APK
./gradlew assembleDebug

# 3. Install to connected device/emulator
./gradlew installDebug
```

#### Option B: Android Studio

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Select your device/emulator from the dropdown
4. Click **Run** (▶️) or press `Shift+F10`

> **Note:** If you see "API key not configured" errors, make sure you've created the `secrets.properties` file with your TMDB API key.

## Screenshots

| Home Screen | Movie Detail | Favorites |
|:-----------:|:------------:|:---------:|
| ![Home](screenshots/home.png) | ![Detail](screenshots/detail.png) | ![Favorites](screenshots/favorites.png) |

> **Note:** Add your screenshots to the `screenshots/` folder with the filenames:
> - `home.png` - Home screen with movie categories
> - `detail.png` - Movie detail screen
> - `favorites.png` - Favorites screen

## API Reference

This app uses [The Movie Database (TMDB) API](https://developers.themoviedb.org/3).

## Troubleshooting

### "API key is invalid" error
- Make sure you've created `secrets.properties` file in the project root
- Verify the API key format: `tmdb_api_key=your_key_here` (no quotes)
- Check that you copied the entire API key from TMDB

### "secrets.properties file not found" error
- Create the file: `cp secrets.properties.example secrets.properties`
- Add your API key to the file

### Gradle sync fails
- Make sure you're using JDK 17: `java -version`
- Try: `File → Invalidate Caches / Restart` in Android Studio
- Or run: `./gradlew clean build`

## License

MIT License
