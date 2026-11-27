import java.util.Properties
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.jetbrains.compose)
}

val keystoreFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystoreFile.exists()) keystoreFile.inputStream().use { load(it) }
}

android {
    namespace = "com.bassmd.bihua"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bassmd.bihua"
        minSdk = 29
        targetSdk = 36
        versionCode = 23
        versionName = "1.1.2"
        ndk {
            // The tablet and phone are arm64. Dropping emulator ABIs keeps the
            // local model runtime from doubling the APK size.
            abiFilters += listOf("arm64-v8a")
        }
    }

    signingConfigs {
        if (keystoreFile.exists()) {
            create("release") {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // Keep native debug symbols out of the APK but available as a
            // separate Play Console upload for crash analysis.
            ndk {
                debugSymbolLevel = "FULL"
            }
            // A personal release build is signed with the upload key when
            // keystore.properties exists, otherwise with the debug key so
            // `assembleRelease` still produces an installable APK.
            signingConfig = if (keystoreFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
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

    androidResources {
        noCompress += "db"
    }

    // The KMP Android target keeps Kotlin in androidDebug, but AGP's manifest
    // merger only reads the standard build-type source set. Point it at the
    // debug-only receiver manifest so the local journey harness can reach it.
    sourceSets.getByName("debug").manifest.srcFile(
        "src/androidDebug/AndroidManifest.xml",
    )

    sourceSets.getByName("main").assets.srcDir(
        layout.buildDirectory.dir("generated/legalAssets"),
    )
    sourceSets.getByName("main").assets.srcDir(
        layout.buildDirectory.dir("generated/googleNoticeAssets"),
    )

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }

    lint {
        // The Compose lint bundled for the KMP mix reports valid `remember`
        // blocks that return a collection as Unit. Keep the rest of the checks.
        disable += "RememberReturnType"
        // The bundled LiveData detector crashes on the Kotlin 2.2 analysis API.
        // Bihua has no LiveData; keep the check disabled until AGP is upgraded.
        disable += "NullSafeMutableLiveData"
    }
}

kotlin {
    androidTarget {
        compilerOptions {
            freeCompilerArgs.add("-Xskip-metadata-version-check")
        }
    }

    // The iOS app links this framework from Xcode. Android keeps its
    // application plugin and source layout; the port starts here.
    iosArm64()
    iosSimulatorArm64()

    targets.withType<KotlinNativeTarget>().configureEach {
        binaries.framework {
            baseName = "BihuaKit"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.materialIconsExtended)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.datetime)
            implementation(libs.kotlinx.serialization.json)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }

        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.appcompat)
            implementation(libs.androidx.datastore.preferences)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.okhttp)
            implementation(libs.okhttp.tls)
            implementation(libs.androidx.work.ktx)
            implementation(libs.androidx.window)
            implementation(libs.mlkit.digital.ink)
            implementation(libs.kotlinx.coroutines.play.services)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.lifecycle.runtime.compose)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.foundation)
            implementation(libs.androidx.material.icons.extended)
            implementation(libs.androidx.ui)
            implementation(libs.androidx.ui.graphics)
            implementation(libs.androidx.ui.tooling.preview)
            implementation(libs.androidx.material3)
        }

        androidUnitTest.dependencies {
            implementation(libs.junit)
            implementation(libs.robolectric)
            implementation(libs.androidx.test.core)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation("androidx.compose.ui:ui-test-junit4")
        }

        // Compose Multiplatform artifacts are only on the iOS targets for the
        // P0 spike, so the Android dependency graph is unchanged.
        iosMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(libs.kotlinx.coroutines.core)
        }
    }
}

// Licence texts are generated into the APK/AAB instead of being a second,
// hand-copied set under src/androidMain/assets. The repository notices are the
// single source of truth, and the Google SDK AARs carry their own per-library
// third_party_licenses files that the merge step would otherwise drop.
val legalAssetsDir = layout.buildDirectory.dir("generated/legalAssets")
val googleNoticeAssetsDir = layout.buildDirectory.dir("generated/googleNoticeAssets")

val syncLegalAssets = tasks.register("syncLegalAssets") {
    val notices = rootProject.file("THIRD_PARTY_NOTICES.md")
    val texts = rootProject.file("licenses")
    inputs.file(notices)
    inputs.dir(texts)
    outputs.dir(legalAssetsDir)
    doLast {
        val out = legalAssetsDir.get().dir("licenses").asFile
        out.deleteRecursively()
        out.mkdirs()
        notices.copyTo(File(out, notices.name), overwrite = true)
        texts.listFiles()
            .orEmpty()
            .filter { it.isFile }
            .forEach { it.copyTo(File(out, it.name), overwrite = true) }
    }
}

val extractGoogleNoticeAssets = tasks.register("extractGoogleNoticeAssets") {
    val runtime = configurations.named("releaseRuntimeClasspath")
    val aarFiles = runtime.map { configuration ->
        configuration.resolvedConfiguration.resolvedArtifacts
            .filter { it.file.extension == "aar" }
            .filter { it.moduleVersion.id.group.startsWith("com.google.") }
            .map { it.file }
            .sortedBy { it.name }
    }
    inputs.files(aarFiles)
    outputs.dir(googleNoticeAssetsDir)
    doLast {
        val out = googleNoticeAssetsDir.get().dir("licenses/google").asFile
        out.deleteRecursively()
        out.mkdirs()
        aarFiles.get().forEach { aar ->
            val module = aar.nameWithoutExtension
            project.zipTree(aar)
                .matching { include("third_party_licenses.txt", "third_party_licenses.json") }
                .files
                .sortedBy { it.name }
                .forEach { source ->
                    if (source.length() > 0L) {
                        source.copyTo(File(out, "$module-${source.name}"), overwrite = true)
                    }
                }
        }
    }
}

tasks.named("preBuild") {
    dependsOn(syncLegalAssets, extractGoogleNoticeAssets)
}

// Android-only debug dependencies stay on the AGP configuration; the KMP
// variant source sets do not create an androidDebug container in this setup.
dependencies {
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
