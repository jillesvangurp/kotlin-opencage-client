package com.jillesvangurp.kotlinopencage.manual

import com.jillesvangurp.geojson.Geometry
import com.jillesvangurp.geojson.latitude
import com.jillesvangurp.geojson.longitude
import com.jillesvangurp.kotlin4example.Kotlin4Example
import com.jillesvangurp.kotlinopencage.GeosearchClient
import com.jillesvangurp.kotlinopencage.OpencageClient
import com.jillesvangurp.kotlinopencage.TooManyRequestsException
import com.jillesvangurp.kotlinopencage.getLong
import com.jillesvangurp.kotlinopencage.rate
import com.jillesvangurp.kotlinopencage.results
import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeout

internal fun Kotlin4Example.geosearch(searchClient: GeosearchClient) {
    +"""
        Use Geosearch to suggest places and postcodes as a user types, for example
        in a map search box. Use [geocoding](geocoding.md) to look up a complete
        street address or reverse geocode coordinates.
        [OpenCage Geosearch](https://opencagedata.com/geosearch)

        Create a Geosearch key (`oc_gs_…`) in your OpenCage account. For browser
        calls, configure the site domain there so OpenCage allows requests from
        your site. The client sends the key in the `OpenCage-Geosearch-Key` header.
        [OpenCage Geosearch setup](https://github.com/OpenCageData/geosearch#getting-started)
    """.trimIndent()
    section("Suggest places as a user types") {
        +"""
            Create a `GeosearchClient` once for the lifetime of your search UI.
            Call the suspend function `search` from a coroutine.
        """.trimIndent()
        example(runExample = false, reIndent = false) {
            val searchClient = GeosearchClient(apiKey = "oc_gs_YOUR_KEY")
        }
        showOutput(example(reIndent = false) {
            val response = searchClient.search(
                q = "Berl",
                countryCode = "de",
                language = "de",
                type = "city,postcode",
                limit = 5,
            )
            response.results.forEach { println(it.formatted) }
        })
        +"""
            Debounce typing in your UI before calling `search`. OpenCage's widget
            waits for at least three characters. Cancel the previous request or
            ignore its results if the input changes. Treat an empty result list as
            no suggestions and surface request failures separately. When the UI
            is disposed, call `searchClient.close()` to close its HTTP client.
            [OpenCage widget configuration](https://github.com/OpenCageData/geosearch#optional-configuration)
        """.trimIndent()
    }
    section("Scope the suggestions") {
        +"""
            Use `countryCode` for one or more two-letter country codes, `bounds` to
            restrict the search to a viewport, and `proximity` to bias it towards a
            point. The bounding box is in `west, south, east, north` order.
            `type` maps to the wire parameter `_type`. A comma-separated value
            includes those types, and a value such as `!village` excludes a type.
            Use `limit` from 1 to 10 and `language` from `de`, `en`, `es`, `fr`, `it`,
            and `pt`. Use `additionalRequestParams` for parameters without a named
            argument. [OpenCage Geosearch options](https://github.com/OpenCageData/geosearch#1-options)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = searchClient.search(
                q = "Berl",
                bounds = doubleArrayOf(13.08, 52.33, 13.77, 52.68),
                proximity = Geometry.Point.of(lat = 52.52, lon = 13.39),
                type = "!village",
                limit = 3,
            )
            response.results.forEach { println(it.name ?: it.formatted) }
        })
    }
    section("Use the selected place") {
        +"""
            Use `formatted` for the label, `geometry` for a map pin, and `bounds`
            when available to frame the place. `name`, `type`, `geometry`, and
            `bounds` are optional. Read `response.raw` for the full JSON response.
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = searchClient.search(q = "Berlin", limit = 1)
            val selected = response.results.firstOrNull()
            selected?.geometry?.coordinates?.let { point ->
                println("${point.latitude}, ${point.longitude}")
            }
            println(selected?.bounds?.joinToString())
            println(response.raw.getLong("total_results"))
        })
    }
}

internal fun Kotlin4Example.httpAndErrors(client: OpencageClient) {
    section("Choose an HTTP engine") {
        +"""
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
        """.trimIndent()
    }
    section("Configure and close the HTTP client") {
        +"""
            Pass a Ktor `HttpClient` as `httpClient` to set timeouts or use an
            engine explicitly. Reuse it across requests. On the JVM, `use` is
            convenient for a short job. In a server, keep the client for the
            application's lifetime and close it during shutdown.
            [Ktor request timeouts](https://ktor.io/docs/client-timeout.html)
        """.trimIndent()
        example(runExample = false, reIndent = false) {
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
        }
        +"""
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
        """.trimIndent()
    }
    section("Handle errors and quotas") {
        +"""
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
        """.trimIndent()
        showOutput(example(reIndent = false) {
            try {
                client.geocode(q = "Paris")
            } catch (e: TooManyRequestsException) {
                println("Slow down before trying again (HTTP ${e.code})")
            }
        })
        +"""
            A successful geocoding response may include the daily limit, remaining
            requests, and reset time in `rate`. Subscription responses omit that
            object. Use nullable access when reading it. `resetEpoch` is in Unix
            seconds, and the `resetTime` extension converts it to a Kotlin `Instant`.
            [OpenCage usage limits](https://opencagedata.com/api#rate-limiting)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "Wattstraße 11, 13355 Berlin")
            response.rate?.let { rate ->
                println("${rate.remaining} of ${rate.limit} requests remaining")
                println("Quota resets at Unix time ${rate.resetEpoch}")
            }
        })
    }
    section("Test without a live account") {
        +"""
            Use Ktor's `MockEngine` to supply a response or assert the request
            parameters in tests. The offline examples in this manual use it.
            For live HTTP integration tests, OpenCage documents keys that return
            fixed geocoding responses or specific errors.
            [Ktor client testing](https://ktor.io/docs/client-testing.html) ·
            [OpenCage test keys](https://opencagedata.com/api#testingkeys)
        """.trimIndent()
        showOutput(example(reIndent = false) {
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
        })
    }
}
