import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val signingProperties = Properties()
val externalSigningFile = file("${System.getProperty("user.home")}/.config/RadarRSS/signing.properties")
val projectSigningFile = rootProject.file("signing.properties")
val activeSigningFile = if (externalSigningFile.exists()) externalSigningFile else projectSigningFile
if (activeSigningFile.exists()) {
    activeSigningFile.inputStream().use { signingProperties.load(it) }
}
fun signingValue(key: String, envKey: String): String? =
    signingProperties.getProperty(key) ?: System.getenv(envKey)

val releaseStorePath = signingValue("storeFile", "RADARRSS_STORE_FILE")
val releaseStorePassword = signingValue("storePassword", "RADARRSS_STORE_PASSWORD")
val releaseKeyAlias = signingValue("keyAlias", "RADARRSS_KEY_ALIAS")
val releaseKeyPassword = signingValue("keyPassword", "RADARRSS_KEY_PASSWORD")
val hasReleaseSigning = !releaseStorePath.isNullOrBlank() &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "com.dznasscmd.radarrss.wear"
    compileSdk = 35

    defaultConfig {
        // Must match the phone app applicationId so Play Services Wearable Data Layer syncs properly.
        applicationId = "com.dznasscmd.radarrss"
        minSdk = 30
        targetSdk = 35
        // Distinct versionCode scheme for Wear OS APK alongside phone app releases.
        versionCode = 10001
        versionName = "0.2.1-wear"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(releaseStorePath!!)
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable = true
        }
        // Non-debuggable R8-minified build signed with debug key for smooth sideloading on Galaxy Watch 7
        create("perf") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            matchingFallbacks += listOf("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    // Installs Compose AOT baseline profiles automatically for smoother 60 Hz Watch 7 scrolling.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")

    // Compose for Wear OS
    implementation("androidx.wear.compose:compose-material:1.4.1")
    implementation("androidx.wear.compose:compose-foundation:1.4.1")
    implementation("androidx.wear.compose:compose-navigation:1.4.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material:material-icons-extended")

    // Wear OS Tiles & ProtoLayout
    implementation("androidx.wear.tiles:tiles:1.4.1")
    implementation("androidx.wear.protolayout:protolayout:1.2.1")
    implementation("androidx.wear.protolayout:protolayout-material:1.2.1")
    implementation("com.google.guava:guava:33.3.1-android")

    // Watch Face Complications
    implementation("androidx.wear.watchface:watchface-complications-data-source-ktx:1.2.1")

    // Lightweight image loading & caching for article thumbnails and notification pictures
    implementation("io.coil-kt:coil-compose:2.7.0")

    // Battery-friendly periodic background refresh & breaking-news notifications
    implementation("androidx.work:work-runtime-ktx:2.10.0")

    // Open article on paired phone, native text input & Wearable Data Layer sync
    implementation("androidx.wear:wear-remote-interactions:1.1.0")
    implementation("androidx.wear:wear-input:1.1.0")
    implementation("com.google.android.gms:play-services-wearable:19.0.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    testImplementation("net.sf.kxml:kxml2:2.3.0")
    testImplementation("xmlpull:xmlpull:1.1.3.1")
}
