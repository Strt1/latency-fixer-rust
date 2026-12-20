# latency-fixer-rust

## Android APK

The Android APK has no launcher icon or UI. After installation, its boot receiver
tries to run the bundled ARM64 Rust binary as root on `BOOT_COMPLETED`. Root
access through Magisk is required; grant it when prompted. The binary and its
log are stored in `/data/adb/zero-latency/`.

Because Android does not deliver boot broadcasts to an app that has never been
launched, start the hidden setup activity once after installing the signed APK:

```sh
adb shell am start -n zero.latency/.SetupActivity
```

This also triggers the first root request. Allow it in Magisk, then the app will
apply the tweaks automatically on later boots.

GitHub Actions builds an **unsigned** APK when a version tag is pushed and
attaches it to a GitHub Release. Unsigned APKs cannot be installed until you
sign them yourself. For example, with Android SDK Build Tools installed:

```sh
apksigner sign --ks my-release-key.jks \
  --out zero-latency.apk zero-latency-v0.1.0-unsigned.apk
apksigner verify zero-latency.apk
```

Create and push a tag to publish a release:

```sh
git tag v0.1.0
git push origin v0.1.0
```
