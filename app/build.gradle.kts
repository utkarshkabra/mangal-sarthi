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

// Firebase settings for live sync. CI passes the google-services.json from the GOOGLE_SERVICES_JSON secret,
// so it is never in this public repo. Without it the app builds as before and live sync is simply off.
val firebase: Map<String, String> = run {
    val text = System.getenv("GOOGLE_SERVICES_JSON")?.takeIf { it.isNotBlank() }
        ?: file("google-services.json").takeIf { it.exists() }?.readText()
        ?: return@run emptyMap()
    @Suppress("UNCHECKED_CAST")
    val json = groovy.json.JsonSlurper().parseText(text) as Map<String, Any?>
    val project = json["project_info"] as Map<String, Any?>
    val client = (json["client"] as List<Map<String, Any?>>).first { c ->
        val info = c["client_info"] as Map<String, Any?>
        (info["android_client_info"] as Map<String, Any?>)["package_name"] == "com.utkarshkabra.mangalsarthi"
    }
    mapOf(
        "projectId" to project["project_id"].toString(),
        "appId" to (client["client_info"] as Map<String, Any?>)["mobilesdk_app_id"].toString(),
        "apiKey" to ((client["api_key"] as List<Map<String, Any?>>).first()["current_key"]).toString(),
    )
}

android {
    namespace = "com.utkarshkabra.mangalsarthi"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.utkarshkabra.mangalsarthi"
        minSdk = 26
        targetSdk = 36
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
        buildConfigField("String", "FB_PROJECT_ID", "\"${firebase["projectId"].orEmpty()}\"")
        buildConfigField("String", "FB_APP_ID", "\"${firebase["appId"].orEmpty()}\"")
        buildConfigField("String", "FB_API_KEY", "\"${firebase["apiKey"].orEmpty()}\"")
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

    // Two versions from the same code:
    //  - github: the APK on GitHub releases. Updates itself from GitHub, can tick many contacts at once,
    //    and uses exact alarms without asking.
    //  - play: the Google Play version (an AAB). Play does its updates, so it has no updater and no
    //    install permission; contacts come one at a time through Android's own picker (no contacts
    //    permission); exact alarms need the user's yes in Settings, else reminders come a little late.
    // Same app id and signing key, so either one updates the other with all plans kept.
    flavorDimensions += "store"
    productFlavors {
        create("github") {
            dimension = "store"
            buildConfigField("boolean", "SELF_UPDATE", "true")
            buildConfigField("boolean", "BULK_CONTACTS", "true")
        }
        create("play") {
            dimension = "store"
            buildConfigField("boolean", "SELF_UPDATE", "false")
            buildConfigField("boolean", "BULK_CONTACTS", "false")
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
    // Live sync (Firestore) and the anonymous phone ID that the access rules check.
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
    // Checks live plans every ~15 minutes when the app is closed.
    implementation("androidx.work:work-runtime-ktx:2.10.1")
    // Guest list import, all on the phone: text out of PDFs (Apache PDFBox), and reading photos and
    // scanned pages with Google's on-device text reader (Hindi and English; the model comes through Play services).
    implementation("com.tom-roush:pdfbox-android:2.0.27.0") {
        exclude(group = "org.bouncycastle")
    }
    implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.1")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-devanagari:16.0.1")
}

// Mukta (text) and Tiro Devanagari (large headings; its Marathi cut for Marathi), all SIL Open Font License.
// They are downloaded at build time from the Google Fonts repository, pinned to one commit and
// checked by SHA-256, so this repo holds no binary font files.
val fontsCommit = "4662aa00aa3cbe69de11428b65ead922c2ab9683"
val fontFiles = listOf(
    Triple("mukta_regular", "ofl/mukta/Mukta-Regular.ttf", "2958e4af564507df2a856164df6f9978dacb03f999a4f34a0c269dc8a4de9688"),
    Triple("mukta_medium", "ofl/mukta/Mukta-Medium.ttf", "4db18bd8f19582607e8a6af0c4bf158b4b3378b426e42ad39d444d216c70074c"),
    Triple("mukta_semibold", "ofl/mukta/Mukta-SemiBold.ttf", "f437fb098f8f29acb8628617cb2682f0780ef22fa8b0443de1f66090c36e510a"),
    Triple("mukta_bold", "ofl/mukta/Mukta-Bold.ttf", "7d22891cd57507b04af95a67ffaf59b7073b3595a27d1cfbbcefb418de820a12"),
    Triple("tiro_hindi", "ofl/tirodevanagarihindi/TiroDevanagariHindi-Regular.ttf", "d2abcb4d352f0bfab91632df5d9c8173882073c182e662fa731a5a738e6681d7"),
    Triple("tiro_marathi", "ofl/tirodevanagarimarathi/TiroDevanagariMarathi-Regular.ttf", "8e1d4edf924c0685f1383d0d37aa7c4662103d2e485e53b535b4528af5acd966"),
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

// Older CI runs "assembleRelease" and picks up outputs/apk/release/app-release.apk. With two versions
// that file no longer exists, so also put the GitHub version's APK there, and build the Play bundle
// (outputs/bundle/playRelease/app-play-release.aab) in the same run.
val copyGithubApk by tasks.registering(Copy::class) {
    from(layout.buildDirectory.file("outputs/apk/github/release/app-github-release.apk"))
    into(layout.buildDirectory.dir("outputs/apk/release"))
    rename { "app-release.apk" }
}
tasks.matching { it.name == "assembleGithubRelease" }.configureEach { finalizedBy(copyGithubApk) }
tasks.matching { it.name == "assembleRelease" }.configureEach { dependsOn("bundlePlayRelease") }
