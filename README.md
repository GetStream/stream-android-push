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

Releases are signed with the `Stream signing GPG key <support@getstream.io>`, available on [keyserver.ubuntu.com](https://keyserver.ubuntu.com) and [keys.openpgp.org](https://keys.openpgp.org). Its fingerprint is:

```
8D7A 3921 31F5 C43D C622  3BF9 CDED 0C9A 7CB9 25F7
```

Releases before 2026-11-13 are signed with the previous key, `23FAA776A6D5DC9E`, which was revoked on that date.
