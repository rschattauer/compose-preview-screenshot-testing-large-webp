# Repro: IncompatibleClassChangeError in Compose Preview Screenshot Testing

Minimal reproduction for [issuetracker.google.com/issues/516260743](https://issuetracker.google.com/issues/516260743).

## Summary

When `android.nonTransitiveRClass=true` is set and a library module brings `androidx.viewpager2:viewpager2:1.1.0-beta02` as a transitive dependency of the app (while the app depends directly on `com.google.android.material:material:1.13.0` which references viewpager2 styleable attrs), AGP's resource linker emits a *partial* `androidx.viewpager2.R` class in the app's `compile_and_runtime_r_class_jar`. This partial `R` contains only `R$styleable` in its `InnerClasses` bytecode attribute. Simultaneously, when a release R8 task is present in the same Gradle invocation, `AarToRClassTransform` is registered and places a *full* `viewpager2-1.1.0-beta02-R.jar` (extracted from the AAR, all inner classes present) into `testRuntimeRClassJars`. During screenshot rendering, `StandaloneRenderModelModule.initializeLibraryResourceIds` calls `Class.getSimpleName()` on `androidx.viewpager2.R$attr` from the full jar. The JVM's `getDeclaringClass0()` loads `R` from the main class path — the partial one — finds that `R$attr` is absent from `R`'s `InnerClasses` attribute, and throws `IncompatibleClassChangeError`.

## Versions

| Component | Version |
|---|---|
| Android Gradle Plugin | 9.2.1 |
| Kotlin | 2.3.20 |
| Compose Screenshot Testing Plugin | `com.android.compose.screenshot` 0.0.1-alpha15 |
| `compileSdk` | 36 |
| `androidx.viewpager2:viewpager2` | 1.1.0-beta02 (via `:lib`) |
| `com.google.android.material:material` | 1.13.0 (direct app dep) |

## Reproduce

```bash
./gradlew :app:minifyReleaseWithR8 :app:updateDebugScreenshotTest \
  --rerun-tasks --no-configuration-cache
```

Both tasks **must** be in the same invocation. The R8 task registers `AarToRClassTransform`, which then populates `testRuntimeRClassJars` with the full viewpager2 R.jar before the screenshot task resolves its configurations.

## Expected result

`./gradlew :app:updateDebugScreenshotTest` succeeds (or records screenshots).

## Actual result

```
> Task :app:updateDebugScreenshotTest FAILED

dev.schattauer.composepreview.GreetingPreviewScreenshotTestKt >
  GreetingPreviewScreenshotTest > initializationError FAILED

Caused by: java.lang.IncompatibleClassChangeError:
    androidx.viewpager2.R and androidx.viewpager2.R$attr disagree on InnerClasses attribute
    at java.base/java.lang.Class.getDeclaringClass0(Native Method)
    at java.base/java.lang.Class.isTopLevelClass(Class.java:1973)
    at java.base/java.lang.Class.getSimpleBinaryName(Class.java:1958)
    at java.base/java.lang.Class.getSimpleName0(Class.java:1795)
    at java.base/java.lang.Class.getSimpleName(Class.java:1786)
    at com.android.tools.render.StandaloneRenderModelModule
           .initializeLibraryResourceIds(StandaloneRenderModelModule.kt:116)
```

## Project structure

```
app/          – Android application with one @Preview composable and isMinifyEnabled=true
lib/          – Android library that depends on viewpager2:1.1.0-beta02 (no ViewPager2 XML)
```

## Why each ingredient is required

| Ingredient | Role |
|---|---|
| `android.nonTransitiveRClass=true` | Each module gets its own R. Without it the app would get a merged (full) R for viewpager2, hiding the conflict. |
| `material:1.13.0` as a **direct** app dep | Material's TabLayout styleable attributes reference viewpager2 attrs. With no ViewPager2 widget in any XML layout, the resource linker generates only `R$styleable` for the viewpager2 namespace — a *partial* R. |
| `viewpager2:1.1.0-beta02` in `:lib` (transitive, NOT a direct app dep) | Makes viewpager2 transitive in the app. A direct app dep causes AGP to generate a full R for viewpager2, eliminating the partial/full mismatch. The AAR's compiled R.jar contains a full `R$attr` whose `InnerClasses` bytecode records `R` as its enclosing class. |
| No `<androidx.viewpager2.widget.ViewPager2>` in any XML layout | Prevents the resource linker from generating a full viewpager2 R (which would also eliminate the mismatch). |
| `isMinifyEnabled = true` for release | Causes `:app:minifyReleaseWithR8` to exist as a task, triggering AGP's lazy configure action that registers `AarToRClassTransform`. |
| Both `:minifyReleaseWithR8` and `:updateDebugScreenshotTest` in the **same** invocation | Gradle configures all tasks together. R8's configure action registers `AarToRClassTransform` before the screenshot task resolves `testRuntimeRClassJars`, so the full viewpager2 R.jar ends up in that file collection. |
