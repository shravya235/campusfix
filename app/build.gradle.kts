import java.net.URI

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val configuredApiUrl = providers.gradleProperty("campusFixApiUrl").orNull
val debugApiUrl = configuredApiUrl ?: "http://localhost:5000/"
val releaseApiUrl = providers.gradleProperty("campusFixReleaseApiUrl").orNull
    ?: configuredApiUrl?.takeIf { it.startsWith("https://") }
    ?: "https://campusfix.invalid/"

fun apiUrlLiteral(value: String, allowHttp: Boolean): String {
    val uri = URI(value)
    require(uri.host != null && uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null &&
        (uri.scheme == "https" || (allowHttp && uri.scheme == "http")) &&
        (uri.rawPath.isEmpty() || uri.rawPath == "/")) {
        "Campus Fix API URL must be an HTTP(S) origin. Release builds require HTTPS."
    }
    return "\"" + value.trimEnd('/') + "/\""
}

android {
    // ==== ADB reverse for debug builds ==== 
    // Enable automatic port forwarding so localhost:5000 on the device maps to the host.
    val enableAdbReverse = providers.gradleProperty("enableAdbReverse").orNull?.toBoolean() ?: true
    tasks.register<Exec>("adbReverse") {
        onlyIf { enableAdbReverse }
        doFirst {
            val adbFile = adbExecutable
            if (adbFile.exists()) {
                executable = adbFile.absolutePath
            }
        }
        commandLine = listOf("adb", "reverse", "tcp:5000", "tcp:5000")
        isIgnoreExitValue = true
        doLast {
            logger.lifecycle("✅ adb reverse applied for the currently connected device.")
        }
    }
    // Ensure the reverse runs before the debug variant's pre‑build step.
    tasks.matching { it.name == "preDebugBuild" }.configureEach {
        dependsOn("adbReverse")
    }
    // ==== End of ADB reverse ====

    namespace = "com.campusfix"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.campusfix"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_BASE_URL", apiUrlLiteral(debugApiUrl, allowHttp = true))
        }
        release {
            buildConfigField("String", "API_BASE_URL", apiUrlLiteral(releaseApiUrl, allowHttp = false))
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
}

dependencies {
    // AndroidX Core & UI
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.cardview)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)

    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)

    // Image loading
    implementation(libs.glide)

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
