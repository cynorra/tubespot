# Release keystore

`tubespot-release.jks` and the sibling `../keystore.properties` file are the signing
credentials for Play Store releases. **Neither file is committed to git** (see `.gitignore`).

## This is genuinely important

If this keystore is lost, or its password forgotten, **it is impossible to publish an update
to an app already live on Play Store under the same listing** — Google Play requires every
update to be signed with the same certificate as the original upload (unless you're enrolled
in Play App Signing and only lose your *upload* key, which can be reset via Google's process;
losing the app signing key itself is unrecoverable either way).

**Back this up now, somewhere durable and separate from this repo/machine**: a password
manager, an encrypted archive in cloud storage, etc. Do this before the first Play Console
upload.

## Setting up on another machine

1. Copy `tubespot-release.jks` into this `keystore/` directory.
2. Create `keystore.properties` at the repo root (next to `settings.gradle`) with:
   ```properties
   storeFile=../keystore/tubespot-release.jks
   storePassword=<store password>
   keyAlias=tubespot
   keyPassword=<key password>
   ```
3. `gradlew assembleRelease` will now produce a signed APK. Without `keystore.properties`,
   release builds skip signing (unsigned APK — fine for local testing, not for Play Console).
