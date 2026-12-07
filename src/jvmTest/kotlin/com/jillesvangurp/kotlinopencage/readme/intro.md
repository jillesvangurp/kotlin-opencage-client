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
