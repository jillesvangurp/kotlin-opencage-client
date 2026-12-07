# Annotations

[Manual](README.md)

Annotations describe the returned point. Coverage varies by field, location,
and account. Use `noAnnotations = true` when you only need the address or
coordinates. A request with `roadinfo = true` can still return road information.
[OpenCage annotation reference](https://opencagedata.com/api#annotations)

## Timezone and other JSON annotations

Annotations are a nullable `JsonObject`. Use the server's keys when reading fields such as `timezone.name`.

```kotlin
val response = client.geocode(q = "52.5412544, 13.3907717")
val annotations = response.results.firstOrNull()?.annotations
println(annotations.getString("timezone", "name"))
```

```text
Europe/Berlin
```

## DIGIPIN and NUTS codes

Read the DIGIPIN from `annotations.digipin` when present. For a lookup by
DIGIPIN, the match can also carry `components.digipin`. For supported
European regions, `annotations.nuts` exposes the optional `nuts0` through
`nuts3` codes. [OpenCage DIGIPIN support](https://blog.opencagedata.com/post/digipin-support) ·
[OpenCage NUTS coverage](https://opencagedata.com/api#annotations)

```kotlin
val result = client.geocode(q = "32C-849-5CKC").results.firstOrNull()
println(result?.annotations?.digipin ?: result?.components?.digipin)

val berlin = client.geocode(q = "52.5412544, 13.3907717")
val nuts = berlin.results.firstOrNull()?.annotations?.nuts
println(nuts?.nuts3)
```

```text
32C-849-5CKC
DE300
```

## Nearest road and driving information

Set `roadinfo = true` when the road itself is the target of the lookup.
`roadInfo` can include the road name and reference, driving side, speed
units, speed limits, restrictions, tolls, and tunnel information.
[OpenCage road information](https://opencagedata.com/api#roadinfoann)

```kotlin
val response = client.geocode(q = "52.5412544, 13.3907717", roadinfo = true)
val road = response.results.firstOrNull()?.annotations?.roadInfo
println(road?.road)
val speed = road?.maxSpeed
val units = road?.speedIn
if (speed != null && units != null) {
    println(speed.toDoubleOrNull()?.let { "$speed $units" } ?: speed)
}
```

```text
Wattstraße
30 km/h
```

Speed limits and restrictions can contain text such as `none` or a
conditional expression. Handle missing fields and keep the original
strings. Road data is crowdsourced and can be incomplete or out of date.
Use `roadInfo.raw` and `nuts.raw` to read additional fields.
