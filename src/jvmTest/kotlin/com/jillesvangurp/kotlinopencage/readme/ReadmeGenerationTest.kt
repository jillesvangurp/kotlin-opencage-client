package com.jillesvangurp.kotlinopencage.readme

import com.jillesvangurp.kotlin4example.SourceRepository
import com.jillesvangurp.kotlinopencage.GeosearchClient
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
                +"See [Geocoding](docs/geocoding.md) for search filters, location codes, and request options."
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
