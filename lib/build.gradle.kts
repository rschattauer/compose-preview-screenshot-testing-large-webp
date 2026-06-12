plugins {
    id("com.android.library")
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.android.compose.screenshot)
}

android {
    namespace = "dev.schattauer.lib"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    // viewpager2:1.1.0-beta02 has an inconsistency in its compiled R.class / R$attr.class:
    // R$attr's InnerClasses attribute lists R as its enclosing class, but R's InnerClasses
    // attribute does not list R$attr when AGP emits only a partial R (see app/build.gradle.kts).
    // This library dep keeps viewpager2 TRANSITIVE in the app (not a direct app dep), which is
    // the condition that triggers the partial R generation.
    implementation("androidx.viewpager2:viewpager2:1.1.0-beta02")
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
}
