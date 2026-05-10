# WeatherSnap 🌤️

A polished Android weather app built as an intern assignment. WeatherSnap lets users search live weather for any city, capture a photo with a custom CameraX screen, compress the image, add notes, and save the full report locally.

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository Pattern |
| State | StateFlow + Sealed UI States |
| DI | Hilt |
| Navigation | Navigation Compose |
| Network | Retrofit + Gson + OkHttp |
| Local DB | Room |
| Camera | CameraX |
| Images | Coil |
| Async | Coroutines |

---

## Setup & Run

### Prerequisites
- Android Studio Hedgehog or newer (2023.1.1+)
- JDK 17
- Android device or emulator with API 26+

### Steps

1. **Clone or unzip** the project
2. **Open** in Android Studio: `File → Open → WeatherSnap/`
3. **Wait** for Gradle sync to complete (first sync downloads ~200MB of dependencies)
4. **Connect** a device or start an emulator
5. **Run** the app: `Run → Run 'app'` or press `Shift+F10`

> No API keys needed. The app uses Open-Meteo which is completely free.

---

## App Flow

```
Weather Screen
  → Search city (2+ letters triggers autocomplete)
  → Select city → live weather loads
  → Tap "Create Report"

Create Report Screen
  → Tap "Capture Photo" → opens Custom Camera
  → Custom Camera: tap "Capture" → image saved & compressed
  → Back to Create Report: see image + original/compressed sizes
  → Add optional notes
  → Tap "Save Report" → saves to Room DB

Saved Reports Screen
  → Shows all reports with image, weather, sizes, timestamp, notes
```

---

## Architecture

```
UI Layer (Compose Screens)
     ↕ StateFlow
ViewModel Layer (Hilt @HiltViewModel)
     ↕ suspend / Flow
Repository Layer (interfaces + impls)
     ↕
[Retrofit APIs] + [Room DAO] + [File System]
```

### Package Structure

```
com.weathersnap/
├── di/                    # Hilt modules
├── data/
│   ├── remote/            # Retrofit APIs + DTOs
│   ├── local/             # Room DB, DAO, Entity
│   └── repository/        # Repository implementations
├── domain/model/          # Pure domain models
├── ui/
│   ├── navigation/        # NavGraph + Screen routes
│   ├── weather/           # Weather screen + ViewModel
│   ├── createreport/      # Create Report screen + ViewModel
│   ├── camera/            # CameraX screen
│   ├── reports/           # Saved Reports screen + ViewModel
│   ├── components/        # Reusable composables
│   └── theme/             # Material 3 theme
└── util/                  # ImageCompressor, FormatUtils, WeatherCodeMapper
```

---

## Features

### Weather Screen
- City search input with 2+ letter trigger
- 400ms debounce on search to reduce API calls
- In-memory cache for suggestions (avoids repeated calls for same query)
- Animated suggestions dropdown (expand/collapse)
- 4 weather states: Loading, Success, Error, Idle
- Shows temperature, condition, humidity, wind speed, pressure

### Create Report Screen
- Full weather snapshot display
- Photo preview area with animated reveal after capture
- Original vs Compressed image size display
- Notes input field
- Save to Room DB, navigate to reports on success

### Custom Camera Screen
- Pure CameraX implementation (no camera app intent)
- Live back camera preview
- Capture → saves to app files dir → compresses automatically
- Compression: JPEG quality 60%, max 1280×1280px
- Returns compressed path + original/compressed sizes to caller

### Saved Reports Screen
- Room DB Flow → auto-updates on new reports
- Full report card: image, weather, stats, sizes, timestamp, notes
- Empty state with guidance message
- Smooth animated transitions between states

---

## API

| Endpoint | Usage |
|----------|-------|
| `https://geocoding-api.open-meteo.com/v1/search` | City autocomplete |
| `https://api.open-meteo.com/v1/forecast` | Current weather |

Weather fields fetched: `temperature_2m, weathercode, relativehumidity_2m, windspeed_10m, surface_pressure`

---

## Network Logging

OkHttp `HttpLoggingInterceptor` is added **only in debug builds** (`BuildConfig.DEBUG`). No logs in release.

---

## Screen Recording Checklist

1. ✅ Type 3+ letters → see animated city suggestions
2. ✅ Tap a city → weather card appears with all fields
3. ✅ Tap "Create Report" → navigate to create report screen
4. ✅ Tap "Capture Photo" → Custom Camera screen opens
5. ✅ Tap "Capture" → photo taken, compressed, returned
6. ✅ See original vs compressed sizes in create report
7. ✅ Enter notes in the field
8. ✅ Tap "Save Report" → navigates to saved reports
9. ✅ See the saved report card with all details
