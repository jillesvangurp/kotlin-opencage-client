# Reading results

[Manual](README.md)

## Read address fields and coordinates

`GeocodeResponse.results` contains typed `GeocodeResult` values. Use
`formatted` for display and `components` for fields such as `postcode`,
`countryCode`, and `type` (the API's `_type`). The fields present vary
by country and by the kind of place matched. For example, village or
town results may have their own component instead of `city`.
[OpenCage address components](https://opencagedata.com/api#components)

```kotlin
val response = client.geocode(q = "Wattstraße 11, 13355 Berlin", limit = 1)
val match = response.results.firstOrNull()
val address = match?.components
println(address?.postcode)
println(address?.city ?: address?.town ?: address?.village)

match?.geometry?.coordinates?.let { point ->
    println("${point.latitude}, ${point.longitude}")
}
println(match?.bounds?.joinToString())
```

```text
13355
Berlin
52.5412642, 13.3905952
13.39055, 52.54117, 13.39065, 52.54127
```

Coordinates use WGS 84. The GeoJSON point stores `longitude, latitude`,
and the optional bounding box uses `west, south, east, north`. Use the
`latitude` and `longitude` extensions when displaying coordinates.
[OpenCage response format](https://opencagedata.com/api#response)

Use `confidence` to judge how tightly the point represents the matched
feature. A city can be a relevant match and still have a low score because
it covers a large area. Check `components.type` and the address fields
against what your application needs, and keep the API's relevance order.
[OpenCage confidence and ranking](https://opencagedata.com/api#confidence)

## Read metadata and unmodelled fields

`GeocodeResponse` is also the full `JsonObject`. Use typed extensions
such as `status`, `totalResults`, and `timestamp`, or read individual
fields with the JSON helpers. Use `addRequest = true` to include request
metadata, and select individual fields when logging diagnostics.
[OpenCage request metadata](https://opencagedata.com/api#add_request-param)

```kotlin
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
```

```text
200
1
1796601600
de
building
9
```

The JSON helpers follow object keys. For an array, call `getArray` and
then select an element. Use `DEFAULT_PRETTY_JSON` to format local
diagnostics, or your own `Json` configuration to serialize the response.

```kotlin
val response = client.geocode(q = "52.5412544, 13.3907717")
println(DEFAULT_PRETTY_JSON.encodeToString(response["status"]))
```

```text
{
  "code": 200,
  "message": "OK"
}
```

Read `response.licenses` for attribution links. OpenCage explains the
data sources and attribution requirements separately.
[OpenCage credits and attribution](https://opencagedata.com/credits)

```kotlin
val response = client.geocode(q = "52.5412544, 13.3907717")
response.licenses.forEach { println(it.url) }
```

```text
https://opencagedata.com/credits
```
