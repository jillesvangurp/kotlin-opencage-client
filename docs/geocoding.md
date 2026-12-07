# Geocoding

[Manual](README.md)

Use `OpencageClient.geocode` from a coroutine. The sample `client` is the
`OpencageClient` from the [JVM quick start](../README.md#geocoding).

## Find coordinates for an address or place

Include the city, postcode, or country when you know it. Forward geocoding
can return several candidates, ordered by relevance. Use `limit` to cap
the returned list at 1–100 results. [OpenCage query guide](https://opencagedata.com/api#forward)

```kotlin
val response = client.geocode(q = "Wattstraße 11, 13355 Berlin", limit = 1)
val point = response.results.firstOrNull()?.geometry?.coordinates
if (point != null) {
    println("${point.latitude}, ${point.longitude}")
}
```

```text
52.5412642, 13.3905952
```

## Restrict or bias a forward search

`countryCode` restricts results to two-letter country codes such as `de` or
`de,at,ch`. `bounds` restricts results to a rectangle in
`west, south, east, north` order. `proximity` favours nearby results within
those constraints. Use named `lat` and `lon` arguments for the point.
[OpenCage request parameters](https://opencagedata.com/api#optional-params)

```kotlin
val response = client.geocode(
    q = "Wattstraße 11",
    countryCode = "de",
    bounds = doubleArrayOf(13.08, 52.33, 13.77, 52.68),
    proximity = Geometry.Point.of(lat = 52.54, lon = 13.39),
    language = "de",
    limit = 3,
)
response.results.forEach { println(it.formatted) }
```

```text
Wattstraße 11, 13355 Berlin, Deutschland
```

## Reverse geocoding

Use a reverse lookup to label a dropped map pin or turn a GPS fix into
a nearby address. Call the same `geocode` function with decimal
coordinates in `latitude, longitude` order. GeoJSON stores positions in
the opposite order, so use the named coordinate extensions to build `q`.
[OpenCage reverse geocoding](https://opencagedata.com/api#q-param)

```kotlin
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
```

```text
Wattstraße 11, 13355 Berlin, Deutschland
11 m from the pin
```

A reverse lookup returns up to one result. Its `geometry` describes
the matched location and can differ from the original point.
`distanceFromQ?.meters` tells you how far apart the two points are when
OpenCage supplies the distance. Keep the original coordinates if the
label is for a pin whose position the user chose.
[OpenCage reverse response format](https://opencagedata.com/api#reverse-resp)

Use `addressOnly` to prefer an address with fewer place names, or
`language` to prefer a language. For the nearest road and its driving
details, see [road annotations](annotations.md#nearest-road-and-driving-information).

## Handle a missing match

Forward and reverse lookups can both return a successful response with
an empty list. Check `firstOrNull()` before using a result. The request
below exercises that case.
[OpenCage no-result responses](https://opencagedata.com/api#no-results)

```kotlin
val response = client.geocode(q = "NOWHERE-INTERESTING")
println(response.results.firstOrNull()?.formatted ?: "No match")
```

```text
No match
```

## Look up a DIGIPIN or UN/LOCODE

Pass a DIGIPIN directly as `q`. OpenCage converts it to coordinates and
runs a reverse lookup. Prefix a UN/LOCODE with `LOCODE:`.
[OpenCage DIGIPIN support](https://blog.opencagedata.com/post/digipin-support) ·
[UN/LOCODE queries](https://opencagedata.com/api#forward)

```kotlin
val digipin = client.geocode(q = "32C-849-5CKC")
println(digipin.results.firstOrNull()?.formatted)

val port = client.geocode(q = "LOCODE:DEBRV")
println(port.results.firstOrNull()?.formatted)
```

```text
32C-849-5CKC, Taj Ganj, Agra, India
Bremerhaven, Germany
```

## Set request options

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

## Geocode a list of locations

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
