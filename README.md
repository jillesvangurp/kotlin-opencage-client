# Kotlin OpenCage Client

[![Build](https://github.com/jillesvangurp/kotlin-opencage-client/actions/workflows/pr_master.yaml/badge.svg)](https://github.com/jillesvangurp/kotlin-opencage-client/actions/workflows/pr_master.yaml)

A Kotlin Multiplatform client for [OpenCage](https://opencagedata.com/). Geocode an address, reverse geocode coordinates, or use Geosearch to suggest places and postcodes as a user types.

## Kotlin Multiplatform

Kotlin Multiplatform lets you write location code once in Kotlin and compile it for different platforms.

- In a Compose Multiplatform app, share location search and map-selection logic across iOS, Android, and web.
- In a Spring backend on the JVM, geocode customer addresses for delivery or show the nearest store.
- In a web page built with Kotlin/JS or Kotlin/Wasm, add place suggestions to a search field and use the selected result to position the map.

For public apps and websites, keep the geocoding API key on your backend. Your app can call that backend for address lookups and use a separate Geosearch key for browser suggestions.

## Install

Add these repositories and dependencies to a Kotlin/JVM project using Kotlin 2.4.21 and Java 21 or newer.

```kotlin
repositories {
    mavenCentral()
    maven("https://maven.tryformation.com/releases")
}

dependencies {
    implementation("com.jillesvangurp:kotlin-opencage-client:2.0.0")
    implementation("io.ktor:ktor-client-java:3.6.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")
    implementation("com.github.jillesvangurp:geogeometry:3.6.1")
}
```

For a multiplatform project, put the client, JSON, and geometry dependencies in `commonMain`. Add a Ktor HTTP engine for each target that uses the client. [Supported targets and engine setup](docs/http.md#choose-an-http-engine)

See the release notes for migration from 1.x. [OpenCage Kotlin client 2.0](https://github.com/jillesvangurp/kotlin-opencage-client/releases/tag/2.0.0)

## Geocoding

Set `OPENCAGE_KEY` to your geocoding API key and run this as a Kotlin/JVM program.
[Protecting your OpenCage API key](https://opencagedata.com/guides/how-to-protect-your-api-key)

Pass an address or place name to `geocode` for a forward lookup.
For a reverse lookup, pass coordinates as `latitude, longitude`.

```kotlin
import com.jillesvangurp.geojson.latitude
import com.jillesvangurp.geojson.longitude
import com.jillesvangurp.kotlinopencage.OpencageClient
import com.jillesvangurp.kotlinopencage.results
import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java

suspend fun main() {
    val apiKey = checkNotNull(System.getenv("OPENCAGE_KEY")) {
        "Set OPENCAGE_KEY"
    }
    HttpClient(Java).use { http ->
        val client = OpencageClient(apiKey = apiKey, httpClient = http)

        val forward = client.geocode(
            q = "Wattstraße 11, 13355 Berlin",
            countryCode = "de",
            limit = 1,
        )
        val point = forward.results.firstOrNull()?.geometry?.coordinates
        println(point?.let { "${it.latitude}, ${it.longitude}" } ?: "No match")

        val reverse = client.geocode("52.5412544, 13.3907717")
        println(reverse.results.firstOrNull()?.formatted ?: "No match")
    }
}
```

Example output

```text
52.5412642, 13.3905952
Ahoy! Berlin, Wattstraße 11, 13355 Berlin, Germany
```

See [Geocoding](docs/geocoding.md) for search filters, location codes, and request options.

## Geosearch

Use `GeosearchClient` to suggest places and postcodes from partial input.
Create a separate `oc_gs_…` key in your OpenCage account and configure your domain there for browser requests.
[OpenCage Geosearch](https://github.com/OpenCageData/geosearch)

```kotlin
val searchClient = GeosearchClient(apiKey = "oc_gs_YOUR_KEY")
try {
    val suggestions = searchClient.search(
        q = "Berl",
        countryCode = "de",
        language = "de",
        type = "city,postcode",
        limit = 5,
    )
    suggestions.results.forEach { println(it.formatted) }
} finally {
    searchClient.close()
}
```

Call `search` from a coroutine and debounce input in your UI before sending requests.
Reuse the client across searches and close it when you're done. Use `type = "!village"` to exclude
villages. The full response is available as `suggestions.raw`.

## Manual

- [Geocoding](docs/geocoding.md) covers forward and reverse lookups, search filters, DIGIPIN, and UN/LOCODE.
- [Reading results](docs/results.md) covers address fields, coordinates, confidence, metadata, and raw JSON.
- [Annotations](docs/annotations.md) covers time zones, location codes, and road data.
- [Geosearch](docs/geosearch.md) covers autocomplete, filtering, and map selection.
- [HTTP, errors and quotas](docs/http.md) covers platform setup, client lifecycle, failures, and testing.

## Development

Run the JVM tests that use mocked responses with `./gradlew jvmTest --tests '*ApiContractTest' --tests '*ResponseTest'`. The live tests need a geocoding key in `OPENCAGE_KEY` or an `opencageApiKey` entry in `local.properties`.

Regenerate the README and manual with `./gradlew jvmTest --tests '*GenerationTest' --rerun`. Both generators work without an OpenCage API key. [README source](src/jvmTest/kotlin/com/jillesvangurp/kotlinopencage/readme) · [Manual source](src/jvmTest/kotlin/com/jillesvangurp/kotlinopencage/manual)
