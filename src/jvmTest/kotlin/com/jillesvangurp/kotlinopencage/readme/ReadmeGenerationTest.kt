package com.jillesvangurp.kotlinopencage.readme

import com.jillesvangurp.kotlin4example.SourceRepository
import com.jillesvangurp.kotlinopencage.GeosearchClient
import com.jillesvangurp.kotlinopencage.OpencageClient
import com.jillesvangurp.kotlinopencage.getString
import com.jillesvangurp.kotlinopencage.manual.berlinMatch
import com.jillesvangurp.kotlinopencage.manual.showOutput
import com.jillesvangurp.kotlinopencage.results
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import java.io.File
import kotlin.test.Test

class ReadmeGenerationTest {
    @Test
    fun `generate docs`() {
        val sources = SourceRepository(
            repoUrl = "https://github.com/jillesvangurp/kotlin-opencage-client",
            sourcePaths = setOf("src/jvmTest/kotlin"),
        )
        val readme = sources.md {
            includeMdFile("intro.md")
            section("Geocoding") {
                +"""
                    Set `OPENCAGE_KEY` to your geocoding API key and run this as a Kotlin/JVM program.
                    [Protecting your OpenCage API key](https://opencagedata.com/guides/how-to-protect-your-api-key)

                    Pass an address or place name to `geocode` for a forward lookup.
                    For a reverse lookup, pass coordinates as `latitude, longitude`.
                """.trimIndent()
                exampleFromSnippet(
                    sourceFileName = "com/jillesvangurp/kotlinopencage/readme/GeocodingExample.kt",
                    snippetId = "geocoding-example",
                    reIndent = false,
                )
                +"Example output"
                mdCodeBlock(
                    """
                    52.5412642, 13.3905952
                    Ahoy! Berlin, Wattstraße 11, 13355 Berlin, Germany
                    """.trimIndent(),
                    "text",
                )
                +"See [Geocoding](docs/geocoding.md) for search filters and location codes, or [Reverse geocoding](docs/geocoding.md#reverse-geocoding) for labelling a map pin."
            }
            section("Show an event in the venue's time zone") {
                +"""
                    Look up the venue's time zone and use it to display an event time stored in UTC.
                    Add the `com.jillesvangurp.kotlinopencage.getString` import to the JVM example above
                    and use the same `client` inside the coroutine.
                    [More annotation examples](docs/annotations.md)
                """.trimIndent()
                HttpClient(MockEngine) {
                    engine { addHandler { respond(berlinMatch) } }
                }.use { http ->
                    val client = OpencageClient(apiKey = "test-key", httpClient = http)
                    showOutput(example(reIndent = false) {
                        val venue = client.geocode(q = "52.5412544, 13.3907717")
                            .results.firstOrNull()
                        val zone = venue?.annotations.getString("timezone", "name")
                        if (zone != null) {
                            val start = java.time.Instant.parse("2027-07-14T16:00:00Z")
                            val localStart = start.atZone(java.time.ZoneId.of(zone))
                            println("${localStart.toLocalTime()} ${localStart.zone}")
                        }
                    })
                }
            }
            section("Geosearch") {
                +"""
                    Suggest a city or postcode while the user types in a map search box.
                    Create a separate `oc_gs_…` key in your OpenCage account and configure your domain there for browser requests.
                    [OpenCage Geosearch](https://github.com/OpenCageData/geosearch)
                """.trimIndent()
                example(runExample = false, reIndent = false) {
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
                }
                +"Example suggestion"
                mdCodeBlock("Berlin, Deutschland", "text")
                +"""
                    Call `search` from a coroutine and debounce input in your UI before sending requests.
                    Reuse the client across searches and close it when you're done.
                    [Use the selected place on a map](docs/geosearch.md#use-the-selected-place)
                """.trimIndent()
            }
            includeMdFile("outro.md")
        }
        File("README.md").writeText("# Kotlin OpenCage Client\n\n" + readme.value.trimEnd() + "\n")
    }
}
