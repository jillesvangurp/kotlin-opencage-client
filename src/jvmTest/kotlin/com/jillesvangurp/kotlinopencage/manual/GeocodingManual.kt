package com.jillesvangurp.kotlinopencage.manual

import com.jillesvangurp.geojson.Geometry
import com.jillesvangurp.geojson.latitude
import com.jillesvangurp.geojson.longitude
import com.jillesvangurp.kotlin4example.Kotlin4Example
import com.jillesvangurp.kotlinopencage.DEFAULT_PRETTY_JSON
import com.jillesvangurp.kotlinopencage.OpencageClient
import com.jillesvangurp.kotlinopencage.digipin
import com.jillesvangurp.kotlinopencage.getArray
import com.jillesvangurp.kotlinopencage.getLong
import com.jillesvangurp.kotlinopencage.getString
import com.jillesvangurp.kotlinopencage.licenses
import com.jillesvangurp.kotlinopencage.nuts
import com.jillesvangurp.kotlinopencage.request
import com.jillesvangurp.kotlinopencage.results
import com.jillesvangurp.kotlinopencage.roadInfo
import com.jillesvangurp.kotlinopencage.status
import com.jillesvangurp.kotlinopencage.timestamp
import com.jillesvangurp.kotlinopencage.totalResults
import kotlinx.serialization.json.JsonObject

internal fun Kotlin4Example.geocoding(client: OpencageClient) {
    +"""
        Use `OpencageClient.geocode` from a coroutine. The sample `client` is the
        `OpencageClient` from the [JVM quick start](../README.md#geocoding).
    """.trimIndent()
    section("Find coordinates for an address or place") {
        +"""
            Include the city, postcode, or country when you know it. Forward geocoding
            can return several candidates, ordered by relevance. Use `limit` to cap
            the returned list at 1–100 results. [OpenCage query guide](https://opencagedata.com/api#forward)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "Wattstraße 11, 13355 Berlin", limit = 1)
            val point = response.results.firstOrNull()?.geometry?.coordinates
            if (point != null) {
                println("${point.latitude}, ${point.longitude}")
            }
        })
    }
    section("Restrict or bias a forward search") {
        +"""
            `countryCode` restricts results to two-letter country codes such as `de` or
            `de,at,ch`. `bounds` restricts results to a rectangle in
            `west, south, east, north` order. `proximity` favours nearby results within
            those constraints. Use named `lat` and `lon` arguments for the point.
            [OpenCage request parameters](https://opencagedata.com/api#optional-params)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(
                q = "Wattstraße 11",
                countryCode = "de",
                bounds = doubleArrayOf(13.08, 52.33, 13.77, 52.68),
                proximity = Geometry.Point.of(lat = 52.54, lon = 13.39),
                language = "de",
                limit = 3,
            )
            response.results.forEach { println(it.formatted) }
        })
    }
    section("Reverse geocoding") {
        +"""
            Use a reverse lookup to label a dropped map pin or turn a GPS fix into
            a nearby address. Call the same `geocode` function with decimal
            coordinates in `latitude, longitude` order. GeoJSON stores positions in
            the opposite order, so use the named coordinate extensions to build `q`.
            [OpenCage reverse geocoding](https://opencagedata.com/api#q-param)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val pin = Geometry.Point.of(lat = 52.5412544, lon = 13.3907717)
            val point = checkNotNull(pin.coordinates)
            val response = client.geocode(
                q = "${point.latitude}, ${point.longitude}",
                addressOnly = true,
                language = "de",
            )
            val match = response.results.firstOrNull()
            println(match?.formatted ?: "No address found")
            match?.distanceFromQ?.let { println("${it.meters} m from the pin") }
        })
        +"""
            A reverse lookup returns up to one result. Its `geometry` describes
            the matched location and can differ from the original point.
            `distanceFromQ?.meters` tells you how far apart the two points are when
            OpenCage supplies the distance. Keep the original coordinates if the
            label is for a pin whose position the user chose.
            [OpenCage reverse response format](https://opencagedata.com/api#reverse-resp)

            Use `addressOnly` to prefer an address with fewer place names, or
            `language` to prefer a language. For the nearest road and its driving
            details, see [road annotations](annotations.md#nearest-road-and-driving-information).
        """.trimIndent()
    }
    section("Handle a missing match") {
        +"""
            Forward and reverse lookups can both return a successful response with
            an empty list. Check `firstOrNull()` before using a result. The request
            below exercises that case.
            [OpenCage no-result responses](https://opencagedata.com/api#no-results)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "NOWHERE-INTERESTING")
            println(response.results.firstOrNull()?.formatted ?: "No match")
        })
    }
    section("Look up a DIGIPIN or UN/LOCODE") {
        +"""
            Pass a DIGIPIN directly as `q`. OpenCage converts it to coordinates and
            runs a reverse lookup. Prefix a UN/LOCODE with `LOCODE:`.
            [OpenCage DIGIPIN support](https://blog.opencagedata.com/post/digipin-support) ·
            [UN/LOCODE queries](https://opencagedata.com/api#forward)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val digipin = client.geocode(q = "32C-849-5CKC")
            println(digipin.results.firstOrNull()?.formatted)

            val port = client.geocode(q = "LOCODE:DEBRV")
            println(port.results.firstOrNull()?.formatted)
        })
    }
    section("Set request options") {
        +"""
            Kotlin argument | OpenCage parameter | Effect |
            --- | --- | --- |
            `language` | `language` | Prefer a language such as `de` or `pt-BR`, or use `native`. |
            `addressOnly` | `address_only` | Prefer an address without a point-of-interest name. |
            `abbrv` | `abbrv` | Request abbreviated address text. |
            `noAnnotations` | `no_annotations` | Omit annotations, with an exception for road information. |
            `noDedupe` | `no_dedupe` | Keep results OpenCage would normally deduplicate. |
            `noRecord` | `no_record` | Ask OpenCage to omit the query contents from its logs. |
            `roadinfo` | `roadinfo` | Match the nearest road and request extra road details. |
            `addRequest` | `add_request` | Include request metadata in the response. |
            `pretty` | `pretty` | Ask the server to format the wire JSON for readability. |

            The client sends a named Boolean flag as `1` when true and omits it otherwise.
            Use `additionalRequestParams` with OpenCage wire names for options without a
            named argument. For example, `mapOf("address_only" to 1)` sends the same flag
            as `addressOnly = true`. Supply each parameter once.
            [OpenCage request parameters](https://opencagedata.com/api#optional-params)
        """.trimIndent()
    }
    section("Geocode a list of locations") {
        +"""
            OpenCage accepts one location per API request. Read CSV or spreadsheet
            rows in your application, reuse the same client, and call
            `geocode(q = address)` for each row. Your
            application controls how many requests are in flight, paces requests
            to your plan's rate limit, and tracks results and failures per row.
            [OpenCage high-volume geocoding guide](https://opencagedata.com/guides/how-to-geocode-more-quickly) ·
            [Handling errors and quotas](http.md#handle-errors-and-quotas)

            For a one-off CSV or spreadsheet, upload the file in the OpenCage
            dashboard and download the processed rows.
            [OpenCage spreadsheet upload guide](https://opencagedata.com/tutorials/geocode-a-spreadsheet)
        """.trimIndent()
    }
}

internal fun Kotlin4Example.results(client: OpencageClient) {
    section("Read address fields and coordinates") {
        +"""
            `GeocodeResponse.results` contains typed `GeocodeResult` values. Use
            `formatted` for display and `components` for fields such as `postcode`,
            `countryCode`, and `type` (the API's `_type`). The fields present vary
            by country and by the kind of place matched. For example, village or
            town results may have their own component instead of `city`.
            [OpenCage address components](https://opencagedata.com/api#components)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "Wattstraße 11, 13355 Berlin", limit = 1)
            val match = response.results.firstOrNull()
            val address = match?.components
            println(address?.postcode)
            println(address?.city ?: address?.town ?: address?.village)

            match?.geometry?.coordinates?.let { point ->
                println("${point.latitude}, ${point.longitude}")
            }
            println(match?.bounds?.joinToString())
        })
        +"""
            Coordinates use WGS 84. The GeoJSON point stores `longitude, latitude`,
            and the optional bounding box uses `west, south, east, north`. Use the
            `latitude` and `longitude` extensions when displaying coordinates.
            [OpenCage response format](https://opencagedata.com/api#response)

            Use `confidence` to judge how tightly the point represents the matched
            feature. A city can be a relevant match and still have a low score because
            it covers a large area. Check `components.type` and the address fields
            against what your application needs, and keep the API's relevance order.
            [OpenCage confidence and ranking](https://opencagedata.com/api#confidence)
        """.trimIndent()
    }
    section("Read metadata and unmodelled fields") {
        +"""
            `GeocodeResponse` is also the full `JsonObject`. Use typed extensions
            such as `status`, `totalResults`, and `timestamp`, or read individual
            fields with the JSON helpers. Use `addRequest = true` to include request
            metadata, and select individual fields when logging diagnostics.
            [OpenCage request metadata](https://opencagedata.com/api#add_request-param)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(
                q = "52.5412544, 13.3907717",
                language = "de",
                addressOnly = true,
                addRequest = true,
            )
            println(response.status.code)
            println(response.totalResults)
            println(response.timestamp.createdUnix)
            println(response.request.getString("language"))

            val rawMatch = response.getArray("results")?.firstOrNull() as? JsonObject
            println(rawMatch.getString("components", "_type"))
            println(rawMatch.getLong("confidence"))
        })
        +"""
            The JSON helpers follow object keys. For an array, call `getArray` and
            then select an element. Use `DEFAULT_PRETTY_JSON` to format local
            diagnostics, or your own `Json` configuration to serialize the response.
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "52.5412544, 13.3907717")
            println(DEFAULT_PRETTY_JSON.encodeToString(response["status"]))
        })
        +"""
            Read `response.licenses` for attribution links. OpenCage explains the
            data sources and attribution requirements separately.
            [OpenCage credits and attribution](https://opencagedata.com/credits)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "52.5412544, 13.3907717")
            response.licenses.forEach { println(it.url) }
        })
    }
}

internal fun Kotlin4Example.annotations(client: OpencageClient) {
    +"""
        Annotations describe the returned point. Coverage varies by field, location,
        and account. Use `noAnnotations = true` when you only need the address or
        coordinates. A request with `roadinfo = true` can still return road information.
        [OpenCage annotation reference](https://opencagedata.com/api#annotations)
    """.trimIndent()
    section("Timezone and other JSON annotations") {
        +"Annotations are a nullable `JsonObject`. Use the server's keys when reading fields such as `timezone.name`."
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "52.5412544, 13.3907717")
            val annotations = response.results.firstOrNull()?.annotations
            println(annotations.getString("timezone", "name"))
        })
    }
    section("DIGIPIN and NUTS codes") {
        +"""
            Read the DIGIPIN from `annotations.digipin` when present. For a lookup by
            DIGIPIN, the match can also carry `components.digipin`. For supported
            European regions, `annotations.nuts` exposes the optional `nuts0` through
            `nuts3` codes. [OpenCage DIGIPIN support](https://blog.opencagedata.com/post/digipin-support) ·
            [OpenCage NUTS coverage](https://opencagedata.com/api#annotations)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val result = client.geocode(q = "32C-849-5CKC").results.firstOrNull()
            println(result?.annotations?.digipin ?: result?.components?.digipin)

            val berlin = client.geocode(q = "52.5412544, 13.3907717")
            val nuts = berlin.results.firstOrNull()?.annotations?.nuts
            println(nuts?.nuts3)
        })
    }
    section("Nearest road and driving information") {
        +"""
            Set `roadinfo = true` when the road itself is the target of the lookup.
            `roadInfo` can include the road name and reference, driving side, speed
            units, speed limits, restrictions, tolls, and tunnel information.
            [OpenCage road information](https://opencagedata.com/api#roadinfoann)
        """.trimIndent()
        showOutput(example(reIndent = false) {
            val response = client.geocode(q = "52.5412544, 13.3907717", roadinfo = true)
            val road = response.results.firstOrNull()?.annotations?.roadInfo
            println(road?.road)
            val speed = road?.maxSpeed
            val units = road?.speedIn
            if (speed != null && units != null) {
                println(speed.toDoubleOrNull()?.let { "$speed $units" } ?: speed)
            }
        })
        +"""
            Speed limits and restrictions can contain text such as `none` or a
            conditional expression. Handle missing fields and keep the original
            strings. Road data is crowdsourced and can be incomplete or out of date.
            Use `roadInfo.raw` and `nuts.raw` to read additional fields.
        """.trimIndent()
    }
}
