# Altyn TLS PQC Fix

LSPosed / Modern Xposed (`libxposed` API `102`) module that fixes the TLS handshake error (`CertPathValidatorException: Trust anchor for certification path not found`) on Android 17 in the **Altyn-i** (`kz.altyn.portalmobile`) banking app.

## Root Cause

On Android 17, `Conscrypt` enables the post-quantum hybrid TLS 1.3 key exchange group **`X25519MLKEM768`** by default (`FLAG_TLS_PQC_DEFAULT_NAMED_GROUPS`), which increases the `ClientHello` size to ~1410 bytes.

When connecting to `altyn-i.kz` (`ddos-guard`) with `X25519MLKEM768` over TLS 1.3, the server sends only the leaf certificate (`CN=altyn-i.kz`) and omits the intermediate CA (`CN=Sectigo Public Server Authentication CA DV R36`). Because Android's `TrustManagerImpl` does not fetch missing intermediates over AIA, TLS verification fails with `CertPathValidatorException` and the app shows a misleading certificate/update error.

When `X25519MLKEM768` is excluded (using classical groups `X25519`, `P-256`, `P-384`), the server immediately returns the full 4-certificate chain and verification succeeds.

## How It Works

Scoped strictly to `kz.altyn.portalmobile`, [`ModuleMain`](app/src/main/java/dev/altyn/pqc/ModuleMain.java):
1. Sets `jdk.tls.namedGroups` to `"X25519,P-256,P-384"` for Conscrypt's `NativeSsl`.
2. Hooks `com.android.org.conscrypt.Platform.isPqcDefaultEnabled()` via `libxposed` API `102` to return `false`.

Certificate validation (`TrustManager`) and certificate pinning inside the app remain completely intact.

## Usage

1. Install the APK from **Releases** (`altyn-pqc-fix.apk`).
2. Enable **Altyn TLS PQC Fix** in **LSPosed Manager** (`libxposed` API 102+).
3. Confirm `kz.altyn.portalmobile` is checked in the module scope.
4. Force-stop and reopen **Altyn-i**.

## Building

Open the project in Android Studio (or run Gradle with Android SDK 36 & JDK 17) to build against `io.github.libxposed:api:102.0.0`.
