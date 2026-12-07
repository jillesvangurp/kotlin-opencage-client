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
