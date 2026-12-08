# LiveWatchlist

My submission for the Android real-time watchlist assignment. The app shows 10 instruments with prices streaming live from Binance's public WebSocket. A row flashes green when its price goes up and red when it goes down.

<img src="docs/watchlist.png" width="300" alt="Watchlist screen" />

## Running it

You need Android Studio (recent stable, the project uses AGP 8.13), JDK 17 and a device or emulator on Android 8.0+ with internet access.

```bash
./gradlew :app:installDebug
./gradlew :app:testDebugUnitTest
```

No API key is needed. Everything comes from Binance's public market-data endpoints (`data-api.binance.vision` and `data-stream.binance.vision`).

I went with crypto pairs instead of stocks because the brief mentions Binance and crypto trades all day, every day. Stock feeds are closed in the evening and on weekends, and free stock WebSockets like Finnhub need an API key, so whoever reviews this might open the app and see nothing moving. If a stock feed is needed later, only the two data source classes have to change.

## How it's structured

I used MVVM with a Clean Architecture split, all in one module for now:

- `domain`: models, repository interfaces and use cases. Plain Kotlin, no Android imports.
- `data`: the WebSocket and REST sources, Room, DataStore and the repository implementations.
- `presentation`: the Compose screen, ViewModel and UI models.
- `core` and `service` hold shared pieces (DI setup, security helpers, formatting) and the optional foreground service.

Hilt wires everything together, and the ViewModel only knows about use cases and interfaces.

The data path works like this. The repository opens one WebSocket subscribed to `aggTrade` (every trade, for the live price) and `miniTicker` (24h open/high/low, for the % change) for all 10 symbols. Each tick is folded into an in-memory map of quotes held in a `StateFlow`. The UI doesn't get every tick, though: the map is sampled every 250 ms, so the screen gets at most 4 updates a second no matter how busy the market is.

The repository output is shared with `shareIn(WhileSubscribed(5000))`, so the screen and the background service use the same socket. It stays open through a rotation and closes a few seconds after the app goes to the background. When the app starts, a REST call fills in prices and the sparkline history straight away, and the last known prices are cached in Room so a cold start isn't empty.

The socket reconnects by itself, with exponential backoff (1s, 2s, 4s… up to 30s, with some jitter). It stops trying while the phone is offline and reconnects as soon as the network is back.

## Keeping the list smooth

This was the main focus of the task, so here is what I did:

- Ticks are batched into 250 ms frames in the repository, as described above.
- JSON parsing happens on OkHttp's thread, and number formatting runs on `Dispatchers.Default`. The main thread only gets finished strings.
- UI models are `@Immutable` and use `ImmutableList`. The mapper hands back the same object for rows that haven't changed, so Compose skips them.
- The `LazyColumn` uses stable keys (the symbol).
- The flash, the price colour change, the arrow rotation and the "Live" pulse all read their animated values inside draw or `graphicsLayer` lambdas. The animations themselves therefore don't cause recompositions; a row only recomposes when its price actually changes.
- Prices use tabular figures, so the text doesn't jump sideways as digits change.

You can check this with the Layout Inspector's recomposition counter: rows go up when prices change, and the rest of the screen stays at zero.

## Security

Since the assignment is for a financial app, I added the basics I'd expect in production:

- Cleartext traffic is disabled, and the two Binance hosts are certificate-pinned (with an expiry date on the pins so an old build doesn't break if certificates rotate).
- The Room database is encrypted with SQLCipher. Its key is generated randomly and stored wrapped by an Android Keystore key.
- Settings are stored in DataStore, encrypted with the Keystore.
- Backups are off. In release builds screenshots are blocked with `FLAG_SECURE` (I left it off in debug so I could record a demo).
- Overlay windows are hidden, and there's a simple warning banner for rooted devices.
- The ongoing notification hides prices on the lock screen.

## Background ticker

The bell button turns on an optional foreground service (`dataSync`) that keeps prices in a notification while the app is in the background. It doesn't open its own socket; it just subscribes to the same shared flow as the screen.

## Tests

There are 23 unit tests covering the quote reducer, up/down detection, the sparkline buckets, the WebSocket message parser, the backoff policy, the formatter, and the main use case (with Turbine).

## Trade-offs and things I'd do next

- The 250 ms window is a judgement call between "feels live" and doing less work. It's one value in `MarketConfig`. Because of it, if a price goes up and back down within the same window, the user only sees the net change.
- Prices are `BigDecimal` so exchange values are never rounded. The sparkline uses `Double` because it doesn't need exact digits.
- One Gradle module felt right for a single screen. The packages already follow the layers, so splitting into `:domain`, `:data` and `:feature` modules later should be easy.
- Room is only a cache, written every 5 seconds, not a price history.
- I stayed on AGP 8.13 / compileSdk 36 because the newest Compose releases need AGP 9 and SDK 37, and I wanted the project to open in the current stable Android Studio.
- With more time I'd add UI tests, Play Integrity for the device check, and a detail screen per instrument.
