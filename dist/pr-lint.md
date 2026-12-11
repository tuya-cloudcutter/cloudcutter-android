`./gradlew assembleRelease` still fails on `master` after the release-build fixes in #11, because `lintVitalRelease` runs as part of it:

```
app/src/main/java/io/github/cloudcutter/ui/base/DataViewModel.kt:19: Error: Expected non-nullable value [NullSafeMutableLiveData from androidx.lifecycle]
			data.postValue(loadDataImpl())
```

## Cause

`DataViewModel<T>` stores its result in `MutableLiveData<T>`, and `T` is an unbounded type parameter, so it may be a nullable type. Lint's `NullSafeMutableLiveData` check cannot tell the difference and treats the value as nullable, which fails the release lint task and blocks the APK.

## Fix

- `T` is now bounded with `T : Any`, so the view model can only ever hold a non-null value. All existing subclasses already use non-null types (`List<ProfileBase>`, `List<DeviceBase>`, `List<Dump>`).
- The remaining warning is a lint limitation with generic *Java* types - as the check itself documents, Kotlin cannot enforce null-safety through a Java type parameter. `loadData()` is therefore annotated with `@SuppressLint("NullSafeMutableLiveData")` and a comment explaining why.
- Since the lint task passes now, the workflow added in #11 no longer needs `-x lintVitalRelease`, so the flag is dropped.

## Verification

- `./gradlew :app:assembleRelease`, with lint, now succeeds locally (AGP 7.3.0, JDK 17) - `lintVitalRelease` runs and passes instead of being skipped.

## Note

This is stacked on #11 (the workflow and Stetho changes come from that branch). Only the last commit, "Fix the NullSafeMutableLiveData lint error blocking release builds", belongs to this PR; after #11 is merged GitHub will reduce the diff to just that commit. #11 should be merged first.
