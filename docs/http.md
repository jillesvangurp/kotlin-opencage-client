# HTTP, errors and quotas

[Manual](README.md)

## Choose an HTTP engine

The [installation example](../README.md#install) uses Ktor's Java engine
on the JVM. In a Kotlin Multiplatform project, keep the dependencies
shared by all targets in `commonMain`. Add an engine dependency for each
platform you use. `HttpClient()` can select an engine from the dependencies
available on that platform. [Ktor engine selection](https://ktor.io/docs/client-engines.html)

Where the code runs | Example Ktor engine dependency |
--- | --- |
JVM server, including Spring | `ktor-client-java` |
Android | `ktor-client-okhttp` |
iOS or macOS with Kotlin/Native | `ktor-client-darwin` |
Kotlin/JS | `ktor-client-js` |
Kotlin/Wasm JS | `ktor-client-wasm-js` |
Linux with Kotlin/Native | `ktor-client-curl` |
Windows with Kotlin/Native | `ktor-client-winhttp` |

Published targets are JVM (Java 21 bytecode), JavaScript, Wasm JS,
Linux x64 and ARM64, Windows x64, macOS ARM64, and iOS ARM64. The Android
build consumes the JVM artifact and needs a toolchain that can consume
that bytecode. The iOS artifact targets ARM64 devices.

The Wasm JS target can run in browsers and Node.js. The standalone D8
runner cannot resolve npm dependencies such as `@js-joda/core`, so this
project uses browser and Node.js runners. CI uses Java 25 LTS. The
JavaScript and Wasm Node tests use Node 26 LTS.

## Configure and close the HTTP client

Pass a Ktor `HttpClient` as `httpClient` to set timeouts or use an
engine explicitly. Reuse it across requests. On the JVM, `use` is
convenient for a short job. In a server, keep the client for the
application's lifetime and close it during shutdown.
[Ktor request timeouts](https://ktor.io/docs/client-timeout.html)

```kotlin
suspend fun lookup(apiKey: String, address: String): String? {
    return HttpClient(Java) {
        install(HttpTimeout) {
            requestTimeoutMillis = 5_000
        }
    }.use { http ->
        val client = OpencageClient(apiKey = apiKey, httpClient = http)
        client.geocode(q = address).results.firstOrNull()?.formatted
    }
}
```

Close the Ktor client you supply to `OpencageClient` yourself.
`GeosearchClient.close()` closes its Ktor client, including one you
passed in. Give Geosearch its own client if it has a separate lifetime.

For a proxy or a test service, `baseUrl` is the prefix before
`/v1/json` for `OpencageClient`, and the complete search endpoint for
`GeosearchClient`. The clients decode the raw response body as JSON.

Keep the geocoding key on your backend when shipping a public app or
website. Keep the client's `logging` option off for live geocoding
traffic, where the key and query are in the URL.
[Protecting your OpenCage geocoding key](https://opencagedata.com/guides/how-to-protect-your-api-key)

## Handle errors and quotas

The two clients throw typed `OpenCageException` subclasses for the
following HTTP responses. The exception exposes the status in `code`
and the body in `response`.

HTTP status | Kotlin exception | What to check |
--- | --- | --- |
400 | `BadRequestException` | Query and parameters |
401 | `KeyException` | Key and service |
402 | `QuotaException` | Account quota |
403 | `ForbiddenException` | Key status and access restrictions |
408 | `TimeoutException` | Server timeout |
429 | `TooManyRequestsException` | Request frequency |

Network failures and client-side timeouts can also surface as Ktor
exceptions. Other HTTP failures and invalid response bodies can raise
`IllegalStateException`. Keep retry decisions with the caller. Slow
down after a 429 and wait for quota to reset after a quota failure.
[OpenCage response codes](https://opencagedata.com/api#codes)

```kotlin
try {
    client.geocode(q = "Paris")
} catch (e: TooManyRequestsException) {
    println("Slow down before trying again (HTTP ${e.code})")
}
```

```text
Slow down before trying again (HTTP 429)
```

A successful geocoding response may include the daily limit, remaining
requests, and reset time in `rate`. Subscription responses omit that
object. Use nullable access when reading it. `resetEpoch` is in Unix
seconds, and the `resetTime` extension converts it to a Kotlin `Instant`.
[OpenCage usage limits](https://opencagedata.com/api#rate-limiting)

```kotlin
val response = client.geocode(q = "Wattstraße 11, 13355 Berlin")
response.rate?.let { rate ->
    println("${rate.remaining} of ${rate.limit} requests remaining")
    println("Quota resets at Unix time ${rate.resetEpoch}")
}
```

```text
2499 of 2500 requests remaining
Quota resets at Unix time 1796688000
```

## Test without a live account

Use Ktor's `MockEngine` to supply a response or assert the request
parameters in tests. The offline examples in this manual use it.
For live HTTP integration tests, OpenCage documents keys that return
fixed geocoding responses or specific errors.
[Ktor client testing](https://ktor.io/docs/client-testing.html) ·
[OpenCage test keys](https://opencagedata.com/api#testingkeys)

```kotlin
HttpClient(MockEngine) {
    engine {
        addHandler { request ->
            check(request.url.parameters["q"] == "NOWHERE-INTERESTING")
            respond(
                """
                {
                  "results": [],
                  "total_results": 0,
                  "status": {"code": 200, "message": "OK"}
                }
                """.trimIndent(),
            )
        }
    }
}.use { http ->
    val client = OpencageClient(apiKey = "test-key", httpClient = http)
    val response = client.geocode(q = "NOWHERE-INTERESTING")
    println(response.results.isEmpty())
}
```

```text
true
```
