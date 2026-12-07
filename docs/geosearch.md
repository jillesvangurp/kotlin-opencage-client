# Geosearch

[Manual](README.md)

Use Geosearch to suggest places and postcodes as a user types, for example
in a map search box. Use [geocoding](geocoding.md) to look up a complete
street address or reverse geocode coordinates.
[OpenCage Geosearch](https://opencagedata.com/geosearch)

Create a Geosearch key (`oc_gs_…`) in your OpenCage account. For browser
calls, configure the site domain there so OpenCage allows requests from
your site. The client sends the key in the `OpenCage-Geosearch-Key` header.
[OpenCage Geosearch setup](https://github.com/OpenCageData/geosearch#getting-started)

## Suggest places as a user types

Create a `GeosearchClient` once for the lifetime of your search UI.
Call the suspend function `search` from a coroutine.

```kotlin
val searchClient = GeosearchClient(apiKey = "oc_gs_YOUR_KEY")
```

```kotlin
val response = searchClient.search(
    q = "Berl",
    countryCode = "de",
    language = "de",
    type = "city,postcode",
    limit = 5,
)
response.results.forEach { println(it.formatted) }
```

```text
Berlin, Deutschland
```

Debounce typing in your UI before calling `search`. OpenCage's widget
waits for at least three characters. Cancel the previous request or
ignore its results if the input changes. Treat an empty result list as
no suggestions and surface request failures separately. When the UI
is disposed, call `searchClient.close()` to close its HTTP client.
[OpenCage widget configuration](https://github.com/OpenCageData/geosearch#optional-configuration)

## Scope the suggestions

Use `countryCode` for one or more two-letter country codes, `bounds` to
restrict the search to a viewport, and `proximity` to bias it towards a
point. The bounding box is in `west, south, east, north` order.
`type` maps to the wire parameter `_type`. A comma-separated value
includes those types, and a value such as `!village` excludes a type.
Use `limit` from 1 to 10 and `language` from `de`, `en`, `es`, `fr`, `it`,
and `pt`. Use `additionalRequestParams` for parameters without a named
argument. [OpenCage Geosearch options](https://github.com/OpenCageData/geosearch#1-options)

```kotlin
val response = searchClient.search(
    q = "Berl",
    bounds = doubleArrayOf(13.08, 52.33, 13.77, 52.68),
    proximity = Geometry.Point.of(lat = 52.52, lon = 13.39),
    type = "!village",
    limit = 3,
)
response.results.forEach { println(it.name ?: it.formatted) }
```

```text
Berlin
```

## Use the selected place

Use `formatted` for the label, `geometry` for a map pin, and `bounds`
when available to frame the place. `name`, `type`, `geometry`, and
`bounds` are optional. Read `response.raw` for the full JSON response.

```kotlin
val response = searchClient.search(q = "Berlin", limit = 1)
val selected = response.results.firstOrNull()
selected?.geometry?.coordinates?.let { point ->
    println("${point.latitude}, ${point.longitude}")
}
println(selected?.bounds?.joinToString())
println(response.raw.getLong("total_results"))
```

```text
52.51704, 13.38886
13.08835, 52.33824, 13.76116, 52.67551
1
```
