plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.android.compose.screenshot)
}

android {
    namespace = "dev.schattauer.composepreview"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.schattauer.composepreview"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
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
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    // material:1.13.0 references viewpager2 styleable attrs (for TabLayout-ViewPager2 integration).
    // With android.nonTransitiveRClass=true and no <androidx.viewpager2.widget.ViewPager2> in any
    // XML layout, AGP's resource linker emits a PARTIAL androidx.viewpager2.R class (only
    // R$styleable) in compile_and_runtime_r_class_jar — missing R$attr and all other inner types.
    implementation("com.google.android.material:material:1.13.0")
    // lib brings viewpager2:1.1.0-beta02 as a transitive dep. The corresponding AAR's compiled
    // R.jar (extracted by AarToRClassTransform and placed in testRuntimeRClassJars) contains a
    // FULL viewpager2.R$attr whose InnerClasses bytecode lists R as its enclosing class. When the
    // renderer calls Class.getSimpleName() on R$attr, the JVM's getDeclaringClass0() loads the
    // PARTIAL R from mainAllClassPath — which does NOT list R$attr — triggering the error.
    implementation(project(":lib"))
    debugImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
}
