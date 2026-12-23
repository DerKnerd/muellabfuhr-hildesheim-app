import com.android.build.api.dsl.ManagedVirtualDevice
import org.jetbrains.kotlin.util.removeSuffixIfPresent

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.serialization)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.dependency.analysis)
    alias(libs.plugins.google.android.libraries.mapsplatform.secrets.gradle.plugin)
}

fun computeVersionName(): String {
    return (System.getenv("CI_COMMIT_TAG") ?: "1.0.0").removeSuffixIfPresent("-android")
}

fun computeVersionCode(): Int {
    val versionSplit = computeVersionName().split(".")
    if (versionSplit.size != 3) {
        throw IllegalArgumentException("The version tag needs to be in the format major.minor.patch")
    }

    val major = versionSplit[0]
    val minor = versionSplit[1]
    val patch = versionSplit[2]

    val versionCode =
        buildString {
            val number =
                ((major.toInt() * 100000) + (minor.toInt() * 10000) + patch.toInt() + (System.getenv("CI_JOB_ID")
                    ?: "1").toInt()).toString(10).padStart(7, '0')
            if (number.length < 8) {
                append(1)
            }
            append(number)
        }.toInt()

    print("Versionname is ${major}.${minor}.${patch}")
    print("Versioncode is $versionCode")

    return versionCode
}

val androidE2eDevices = mutableListOf<ManagedVirtualDevice>()

android {
    namespace = "dev.imanuel.abfuhr"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "dev.imanuel.abfuhr"
        minSdk = 28
        targetSdk {
            version = release(37)
        }
        testInstrumentationRunner = "dev.imanuel.abfuhr.E2eAndroidJUnitRunner"
        versionCode = computeVersionCode()
        versionName = computeVersionName()

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("release") {
            storeFile =
                file(
                    System.getenv("ANDROID_KEY_STOREFILE")
                        ?: "/opt/secure/signing-key-abfuhr.jks"
                )
            storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS") ?: "key0"
            keyPassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
        }
    }

    buildTypes {
        getByName("debug") {
            isDebuggable = true
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName("release") {
            isDebuggable = false
            isMinifyEnabled = true
            isCrunchPngs = true
            isShrinkResources = true
            isProfileable = false
            isJniDebuggable = false
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        viewBinding = true
    }

    testOptions {
        managedDevices {
            localDevices {
                listOf(28, 37).forEach { apiLevel ->
                    androidE2eDevices += create("phoneApi$apiLevel") {
                        device = "Pixel 2"
                        this.apiLevel = apiLevel
                        systemImageSource = "google_apis"
                        testedAbi = if (apiLevel == 28) "x86" else "x86_64"
                    }
                    androidE2eDevices += create("tabletApi$apiLevel") {
                        device = "Pixel Tablet"
                        this.apiLevel = apiLevel
                        systemImageSource = "google_apis"
                        testedAbi = if (apiLevel == 28) "x86" else "x86_64"
                    }
                }
            }
            groups {
                create("androidE2eMatrix") {
                    targetDevices.addAll(androidE2eDevices)
                }
            }
        }
    }

    composeOptions {
        kotlinCompilerExtensionVersion = libs.versions.kotlin.toString()
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)

    implementation(platform(libs.io.insert.koin.bom))
    implementation(libs.io.insert.koin.core)
    implementation(libs.io.insert.koin.compose)
    implementation(libs.io.insert.koin.android)
    implementation(libs.io.insert.koin.androidx.workmanager)

    implementation(libs.accompanist.permissions)

    implementation(libs.androidx.adaptive.android)
    implementation(libs.androidx.compose.material3.adaptive.navigation.suite)
    implementation(libs.compose.material.icons.extended)

    implementation(libs.play.services.location)
    implementation(libs.play.services.maps)

    implementation(libs.google.maps.compose)

    implementation(libs.kotlinx.datetime)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.androidx.glance)
    implementation(libs.androidx.glance.appwidget)

    implementation(libs.material.kolor)

    implementation(project(":sharedLogic"))

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
