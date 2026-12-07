package com.jillesvangurp.kotlinopencage.readme

import com.jillesvangurp.kotlin4example.SourceRepository
import com.jillesvangurp.kotlinopencage.GeosearchClient
import com.jillesvangurp.kotlinopencage.OpencageClient
import com.jillesvangurp.kotlinopencage.getString
import com.jillesvangurp.kotlinopencage.results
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
                +"""
                    Use `countryCode` or `bounds` to restrict forward results and `proximity` to favour nearby matches.
                    Use `additionalRequestParams` for parameters without a named argument. [Geocoding API reference](https://opencagedata.com/api)
                """.trimIndent()

                subSection("Responses and annotations") {
                    +"""
                        `GeocodeResponse` is a `JsonObject`. Use `response.results` for typed matches or read JSON fields directly.
                        `response.rate?.remaining` gives the remaining daily quota when OpenCage returns it. Subscription responses omit `rate`.
                    """.trimIndent()
                    example(runExample = false, reIndent = false) {
                        suspend fun printAddressDetails(client: OpencageClient) {
                            val response = client.geocode("52.5412544, 13.3907717")
                            val match = response.results.firstOrNull()

                            println(match?.components?.postcode)
                            println(match?.annotations.getString("timezone", "name"))
                        }
                    }
                    +"""
                        `geocode` also accepts queries such as `32C-849-5CKC` (DIGIPIN) and `LOCODE:DEBRV` (UN/LOCODE).
                        Annotations include `digipin`, `nuts`, and `roadInfo` when available.
                        Set `roadinfo = true` to match the nearest road. Speed limits in `roadInfo` are strings
                        because OpenCage can return values like `none`.
                    """.trimIndent()
                }
            }
            section("Geosearch") {
                +"""
                    Use `GeosearchClient` to suggest places and postcodes from partial input.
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
                +"""
                    Call `search` from a coroutine and debounce input in your UI before sending requests.
                    Reuse the client across searches and close it when you're done. Use `type = "!village"` to exclude
                    villages. The full response is available as `suggestions.raw`.
                """.trimIndent()
            }
            includeMdFile("outro.md")
        }
        File("README.md").writeText("# Kotlin OpenCage Client\n\n" + readme.value.trimEnd() + "\n")
    }
}
