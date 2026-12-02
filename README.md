# Stream Android Push

[![Release](https://img.shields.io/github/v/release/GetStream/stream-android-push)](https://github.com/GetStream/stream-android-push/releases)

Releases are published to the [Stream Maven repository](https://browse.stream-io-repo.com/releases/stream-android-push). Add it to your `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://stream-io-repo.com") {
            content { includeGroup("io.getstream") }
        }
    }
}
```

Earlier versions remain available from Maven Central.
