## Development

Run the JVM tests that use mocked responses with `./gradlew jvmTest --tests '*ApiContractTest' --tests '*ResponseTest'`. The live tests need a geocoding key in `OPENCAGE_KEY` or an `opencageApiKey` entry in `local.properties`.

Edit the README source and run `./gradlew jvmTest --tests '*ReadmeGenerationTest'` to regenerate this file without an API key. [README source](src/jvmTest/kotlin/com/jillesvangurp/kotlinopencage/readme)
