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

## Setup Instructions

### 1. Get TMDB API Key

1. Create an account at [https://www.themoviedb.org/](https://www.themoviedb.org/)
2. Go to your account settings → API
3. Request an API key (choose "Developer" option)
4. Copy your API key

### 2. Configure API Key

Open `app/build.gradle.kts` and replace `YOUR_TMDB_API_KEY` with your actual API key:

```kotlin
buildConfigField("String", "TMDB_API_KEY", "\"your_actual_api_key_here\"")
```

### 3. Build and Run

```bash
./gradlew assembleDebug
```

Or open the project in Android Studio and run the app.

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

## License

MIT License
