package com.jillesvangurp.kotlinopencage.manual

import com.jillesvangurp.kotlin4example.ExampleOutput
import com.jillesvangurp.kotlin4example.Kotlin4Example
import com.jillesvangurp.kotlin4example.SourceRepository
import com.jillesvangurp.kotlinopencage.GeosearchClient
import com.jillesvangurp.kotlinopencage.OpencageClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import java.io.File
import kotlin.test.Test

class ManualGenerationTest {
    @Test
    fun `generate manual`() {
        val sources = SourceRepository(
            repoUrl = "https://github.com/jillesvangurp/kotlin-opencage-client",
            sourcePaths = setOf("src/jvmTest/kotlin"),
        )
        val docs = File("docs").apply { mkdirs() }
        HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    when (val query = request.url.parameters["q"]) {
                        "Paris" -> respond(temporarilyLimited, HttpStatusCode.TooManyRequests)
                        "Berl", "Berlin" -> respond(berlinSuggestions)
                        "NOWHERE-INTERESTING" -> respond(noMatches)
                        "32C-849-5CKC" -> respond(digipinMatch)
                        "LOCODE:DEBRV" -> respond(locodeMatch)
                        "Wattstraße 11, 13355 Berlin", "Wattstraße 11", "52.5412544, 13.3907717" ->
                            respond(berlinMatch)
                        else -> error("No manual example response for $query")
                    }
                }
            }
        }.use { http ->
            val client = OpencageClient(apiKey = "test-key", httpClient = http)
            val searchClient = GeosearchClient(apiKey = "oc_gs_test", httpClient = http)
            val chapters = listOf(
                Triple("geocoding.md", "Geocoding", sources.md { geocoding(client) }),
                Triple("results.md", "Reading results", sources.md { results(client) }),
                Triple("annotations.md", "Annotations", sources.md { annotations(client) }),
                Triple("geosearch.md", "Geosearch", sources.md { geosearch(searchClient) }),
                Triple("http.md", "HTTP, errors and quotas", sources.md { httpAndErrors(client) }),
            )
            for ((file, title, page) in chapters) {
                val markdown = "# $title\n\n[Manual](README.md)\n\n${page.value.trimEnd()}\n"
                docs.resolve(file).writeText(markdown)
            }
            docs.resolve("README.md").writeText(
                sources.md {
                    +"# OpenCage Kotlin client manual"
                    +"""
                        Start with the Gradle setup and runnable JVM program. The chapters use
                        sample API responses. The code snippets run in a coroutine and use
                        imports from `com.jillesvangurp.kotlinopencage`, with geometry types
                        and coordinate helpers from `com.jillesvangurp.geojson`.
                        [Installation and first lookup](../README.md#install)
                    """.trimIndent()
                    +chapters.joinToString("\n") { (file, title) -> "- [$title]($file)" }
                }.value.trimEnd() + "\n"
            )
        }
    }
}

internal fun Kotlin4Example.showOutput(example: ExampleOutput<*>) {
    example.result.getOrThrow()
    mdCodeBlock(example.stdOut, "text")
}
