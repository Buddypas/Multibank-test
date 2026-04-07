# MultiBank — Real-Time Stock Price Tracker

An Android app that displays live price updates for 25 stock symbols via WebSocket, with a sorted feed and per-symbol detail view.

## Note on differences from the tech spec

The technical spec asked for usage of the Postman Echo Websocket service which couldn't connect and as far as my research showed is no longer maintained. I used wss://echo.websocket.org instead.

## Features

- Live price feed for 25 symbols (AAPL, GOOG, TSLA, AMZN, MSFT, NVDA, and more)
- Prices update every 2 seconds via a single shared WebSocket connection
- Feed sorted by price (highest first) with ↑/↓ change indicators
- Detail screen with current price and symbol description
- Connection status indicator with automatic reconnection (linear back-off)
- Light / Dark / System theme toggle

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose (type-safe routes) |
| State | MVI — `MviViewModel<State, Event, Effect>` |
| DI | Hilt |
| Networking | Ktor (WebSocket via OkHttp engine) |
| Serialization | kotlinx.serialization |
| Persistence | DataStore Preferences |
| Testing | JUnit 4 · MockK · kotlinx-coroutines-test · Espresso |

## Module Structure

```
MultiBank/
├── app/                          # Application entry point, screens, nav graph
├── core/
│   ├── kotlin/                   # Coroutine utilities, JSON module, ObservableCache
│   ├── mvi/                      # Base MviViewModel
│   ├── network/                  # Ktor HttpClient, WebSocket connection & reconnection
│   └── preferences/
│       ├── domain/               # KeyValueStorage interface
│       └── data/                 # DataStore implementation
└── feature/
    ├── stocks/
    │   ├── domain/               # StockRepository interface, Stock model
    │   ├── data/                 # StockRepositoryImpl, StockPriceService, WebSocket DTOs
    │   └── presentation/         # Shared UI models, price formatter, UI mapper
    └── settings/
        ├── domain/               # UserSettingsRepository, ThemePreference enum
        └── data/                 # Repository implementation
```

## Architecture

The app follows **MVVM + MVI**. Each screen has a `Contract` file defining `State`, `Event`, and `Effect`, a `ViewModel` that extends `MviViewModel`, and a Compose screen composable that emits events and collects state.

WebSocket data flows through a single shared `WebSocketConnection` → `StockPriceService` → `StockRepository` (cold Flow backed by `ObservableCache`) → ViewModels → UI.

Reconnection uses a linear back-off strategy: each reconnect attempt delays by `reconnectDelayMillis × attemptCount`.

## Build

```bash
./gradlew assembleDebug          # Build debug APK
./gradlew installDebug           # Build and install on device/emulator
./gradlew test                   # Unit tests
./gradlew connectedAndroidTest   # Instrumented tests (requires device/emulator)
./gradlew lint                   # Lint checks
```

**Requirements:** Android Studio with SDK 36 installed; min device API 24.

## WebSocket Endpoint

`wss://echo.websocket.org` — echo server used to simulate live price data. The app generates random prices locally, sends them, and treats the echo as the authoritative update.
