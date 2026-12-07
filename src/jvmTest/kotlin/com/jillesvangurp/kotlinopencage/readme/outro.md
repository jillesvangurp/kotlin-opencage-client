## Manual

- [Geocoding](docs/geocoding.md) covers forward and reverse lookups, search filters, DIGIPIN, and UN/LOCODE.
- [Reading results](docs/results.md) covers address fields, coordinates, confidence, metadata, and raw JSON.
- [Annotations](docs/annotations.md) covers time zones, location codes, and road data.
- [Geosearch](docs/geosearch.md) covers autocomplete, filtering, and map selection.
- [HTTP, errors and quotas](docs/http.md) covers platform setup, client lifecycle, failures, and testing.

## Development

Run the JVM tests that use mocked responses with `./gradlew jvmTest --tests '*ApiContractTest' --tests '*ResponseTest'`. The live tests need a geocoding key in `OPENCAGE_KEY` or an `opencageApiKey` entry in `local.properties`.

Regenerate the README and manual with `./gradlew jvmTest --tests '*GenerationTest' --rerun`. Both generators work without an OpenCage API key. [README source](src/jvmTest/kotlin/com/jillesvangurp/kotlinopencage/readme) · [Manual source](src/jvmTest/kotlin/com/jillesvangurp/kotlinopencage/manual)
