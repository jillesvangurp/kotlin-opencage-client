# Kotlin OpenCage Client

[![Build](https://github.com/jillesvangurp/kotlin-opencage-client/actions/workflows/pr_master.yaml/badge.svg)](https://github.com/jillesvangurp/kotlin-opencage-client/actions/workflows/pr_master.yaml)

A Kotlin Multiplatform client for [OpenCage](https://opencagedata.com/). Geocode an address, reverse geocode coordinates, or use Geosearch to suggest places and postcodes as a user types.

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

For a multiplatform project, put the client, JSON, and geometry dependencies in `commonMain`. Add a Ktor HTTP engine for each target that uses the client. Published targets include JVM, JavaScript, Wasm JS, Linux x64 and ARM64, Windows x64, macOS ARM64, and iOS ARM64. [Ktor engine documentation](https://ktor.io/docs/http-client-engines.html)

Upgrading from 1.x? See the [2.0 migration notes](https://github.com/jillesvangurp/kotlin-opencage-client/releases/tag/2.0.0#migration-from-1x).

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

Use `countryCode` or `bounds` to restrict forward results and `proximity` to favour nearby matches.
Use `additionalRequestParams` for parameters without a named argument. [Geocoding API reference](https://opencagedata.com/api)

### Responses and annotations

`GeocodeResponse` is a `JsonObject`. Use `response.results` for typed matches or read JSON fields directly.
`response.rate?.remaining` gives the remaining daily quota when OpenCage returns it. Subscription responses omit `rate`.

```kotlin
suspend fun printAddressDetails(client: OpencageClient) {
    val response = client.geocode("52.5412544, 13.3907717")
    val match = response.results.firstOrNull()

    println(match?.components?.postcode)
    println(match?.annotations.getString("timezone", "name"))
}
```

`geocode` also accepts queries such as `32C-849-5CKC` (DIGIPIN) and `LOCODE:DEBRV` (UN/LOCODE).
Annotations include `digipin`, `nuts`, and `roadInfo` when available.
Set `roadinfo = true` to match the nearest road. Speed limits in `roadInfo` are strings
because OpenCage can return values like `none`.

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

## Development

Run the JVM tests that use mocked responses with `./gradlew jvmTest --tests '*ApiContractTest' --tests '*ResponseTest'`. The live tests need a geocoding key in `OPENCAGE_KEY` or an `opencageApiKey` entry in `local.properties`.

Edit the README source and run `./gradlew jvmTest --tests '*ReadmeGenerationTest'` to regenerate this file without an API key. [README source](src/jvmTest/kotlin/com/jillesvangurp/kotlinopencage/readme)
