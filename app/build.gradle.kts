import java.net.URI
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

// CI passes the run number so every build has a higher version than the last one.
val buildNumber: Int = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

android {
    namespace = "com.utkarshkabra.mangalsarthi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.utkarshkabra.mangalsarthi"
        minSdk = 26
        targetSdk = 36
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
    }

    signingConfigs {
        create("release") {
            val ksFile = System.getenv("MS_KEYSTORE_FILE")
            if (ksFile != null && file(ksFile).exists()) {
                storeFile = file(ksFile)
                // trim(): secrets pasted into GitHub often carry a stray newline
                storePassword = System.getenv("MS_KEYSTORE_PASSWORD")?.trim()
                keyAlias = System.getenv("MS_KEY_ALIAS")?.trim()
                keyPassword = System.getenv("MS_KEY_PASSWORD")?.trim()
            } else {
                // Local builds without the release key fall back to the debug key.
                val debug = getByName("debug")
                storeFile = debug.storeFile
                storePassword = debug.storePassword
                keyAlias = debug.keyAlias
                keyPassword = debug.keyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
    implementation("androidx.navigation:navigation-compose:2.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
}

// Mukta (text) and Yatra One (occasion names), both SIL Open Font License, made for Devanagari.
// They are downloaded at build time from the Google Fonts repository, pinned to one commit and
// checked by SHA-256, so this repo holds no binary font files.
val fontsCommit = "4662aa00aa3cbe69de11428b65ead922c2ab9683"
val fontFiles = listOf(
    Triple("mukta_regular", "ofl/mukta/Mukta-Regular.ttf", "2958e4af564507df2a856164df6f9978dacb03f999a4f34a0c269dc8a4de9688"),
    Triple("mukta_medium", "ofl/mukta/Mukta-Medium.ttf", "4db18bd8f19582607e8a6af0c4bf158b4b3378b426e42ad39d444d216c70074c"),
    Triple("mukta_semibold", "ofl/mukta/Mukta-SemiBold.ttf", "f437fb098f8f29acb8628617cb2682f0780ef22fa8b0443de1f66090c36e510a"),
    Triple("mukta_bold", "ofl/mukta/Mukta-Bold.ttf", "7d22891cd57507b04af95a67ffaf59b7073b3595a27d1cfbbcefb418de820a12"),
    Triple("yatra_one", "ofl/yatraone/YatraOne-Regular.ttf", "c47a94a4edf30f4eae0ca1c84777f4b70bc350221b6249de6b64fefdded2d3cd"),
)

val fetchFonts by tasks.registering {
    val dir = layout.projectDirectory.dir("src/main/res/font").asFile
    outputs.dir(dir)
    // Always run: it only checks the files and downloads the ones missing or damaged.
    outputs.upToDateWhen { false }
    doLast {
        dir.mkdirs()
        fun sha256(f: File): String =
            MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") { "%02x".format(it) }
        for ((res, path, sum) in fontFiles) {
            val out = File(dir, "$res.ttf")
            if (out.exists() && sha256(out) == sum) continue
            val url = "https://raw.githubusercontent.com/google/fonts/$fontsCommit/$path"
            URI(url).toURL().openStream().use { input -> out.outputStream().use { input.copyTo(it) } }
            check(sha256(out) == sum) { "Font file $path did not match its checksum" }
        }
    }
}

tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(fetchFonts) }
