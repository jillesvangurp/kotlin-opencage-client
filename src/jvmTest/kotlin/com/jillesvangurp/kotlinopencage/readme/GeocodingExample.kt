package com.jillesvangurp.kotlinopencage.readme

// geocoding-example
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
// geocoding-example
