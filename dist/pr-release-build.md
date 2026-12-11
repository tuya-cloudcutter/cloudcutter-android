`./gradlew assembleRelease` does not compile on `master`, and the release workflow cannot publish anything from a fork (and would fail on the canonical repo too, because of the first problem).

## Problems

1. **Release variant doesn't compile.** `App.kt` and `NetworkModule.kt` reference Stetho, but the dependency is declared as `debugImplementation`, so `compileReleaseKotlin` fails with `Unresolved reference: Stetho` / `StethoInterceptor`.
2. **The workflow cannot sign anything outside the canonical repo.** The `r0adkll/sign-android-release` step needs `KEY_STORE`, `KEY_ALIAS`, `KEY_STORE_PASSWORD` and `KEY_ALIAS_PASSWORD` secrets. They only exist upstream, so every tag pushed to a fork dies at the signing step.
3. **`android-actions/setup-android@v2` no longer works.** It runs `sdkmanager tools`, and the `tools` package is no longer in the SDK repository index:
   ```
   Warning: Failed to find package 'tools'
   Error: The process '.../sdkmanager' failed with exit code 1
   ```
   The step fails before the build even starts.
4. **The build step used `build-type: assemble`**, which builds the release variant through `lintVitalRelease` - a task that currently fails on a pre-existing `NullSafeMutableLiveData` error (addressed in the stacked PR that follows this one).

## Changes

- Stetho is now a regular `implementation` dependency, but it is only *initialized* in `App.kt` and only *installed* as a network interceptor in `NetworkModule.kt` when `BuildConfig.DEBUG` is set, so release builds stay clean.
- The workflow is rewritten with current action versions (`checkout@v7`, `setup-java@v6`, `setup-android@v4`, `softprops/action-gh-release@v3`, `upload-artifact@v4`), explicitly installing `platforms;android-33` and `build-tools;33.0.1`.
- Signing falls back to a generated throwaway key when `KEY_STORE` is not configured, with a warning annotation. With the secrets present, the real release key is used exactly as before.
- The APK is still zipaligned and signed with `apksigner`, and the signature is verified (`--print-certs`) before publishing.
- The release is now created by `softprops/action-gh-release` with `generate_release_notes: true`, so GitHub also attaches the source archives for the tag.
- The release step gets `permissions: contents: write`, and `workflow_dispatch` was added so a release can be retried without moving a tag.

## Verification

- `./gradlew :app:assembleRelease -x lintVitalRelease` now succeeds locally (AGP 7.3.0, JDK 17).
- The same workflow ran on a fork and published a complete release from a tag push: https://github.com/jakubhegr18-design/cloudcutter-android/releases/tag/v0.6.2 (APK produced by CI, signature verified, source archives attached).

The `-x lintVitalRelease` flag is temporary: it is only there because of the `DataViewModel` lint error, which a stacked PR fixes. Once both are in, the flag can be dropped.
