plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)

    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")

    id("com.google.dagger.hilt.android")
}

android {
    flavorDimensions += "distributor"

    productFlavors {
        create("play") {
            dimension = "distributor"
            buildConfigField("String", "DISTRIBUTOR", "\"Google Play\"")
        }

        create("fdroid") {
            dimension = "distributor"
            buildConfigField("String", "DISTRIBUTOR", "\"F-Droid\"")
        }

        create("github") {
            dimension = "distributor"
            buildConfigField("String", "DISTRIBUTOR", "\"Github\"")
        }

        create("dev") {
            dimension = "distributor"
            buildConfigField("String", "DISTRIBUTOR", "\"dev build\"")
        }
    }

    buildFeatures {
        buildConfig = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    signingConfigs {
        if (project.hasProperty("signRelease")) {
            create("release") {
                storeFile = file("../release.jks")
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }

        if (project.hasProperty("signReleasePlay")) {
            create("release") {
                storeFile = file("../google-upload-release.jks")
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }

            isMinifyEnabled = true
            isShrinkResources = true

            if (project.hasProperty("signRelease") || project.hasProperty("signReleasePlay")) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    namespace = "dev.tulis.readbear"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "dev.tulis.readbear"
        minSdk = 24
        targetSdk = 37
        versionCode = 29
        versionName = "v0.9.7"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }

    lint {
        abortOnError = false
    }
}

dependencies {
    implementation(libs.material3)
    androidTestImplementation("tools.fastlane:screengrab:2.1.1")
    androidTestImplementation("androidx.test:rules:1.6.1")

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.animation.core)
//    implementation(libs.androidx.compose.animation.core)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.material3)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("androidx.activity:activity-compose:1.10.1")

    implementation(platform(
        "androidx.compose:compose-bom:2025.07.00"
    ))

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")

    implementation("io.coil-kt.coil3:coil-compose:3.5.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.5.0")



    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.datastore:datastore-preferences:1.1.7")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation("androidx.navigation:navigation-compose:2.9.0")

    implementation("androidx.room:room-runtime:2.8.0")
    implementation("androidx.room:room-ktx:2.8.0")
    ksp("androidx.room:room-compiler:2.8.0")


    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.animation:animation-core")

    implementation("com.google.dagger:hilt-android:2.59.2")
    ksp("com.google.dagger:hilt-android-compiler:2.59.2")

    implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    implementation("io.github.yuroyami:kitepdf:0.9.0")
    implementation("io.github.yuroyami:kitepdf-compose-viewer:0.9.0")

    implementation("androidx.appcompat:appcompat-resources:1.8.0")
    implementation("dev.nucleusframework:pdfium:155.0.8057.0")

    implementation("com.positiondev.epublib:epublib-core:3.1") {
        exclude(group = "net.sf.kxml", module = "kxml2")
        exclude(group = "xmlpull", module = "xmlpull")
    }

    implementation("org.jsoup:jsoup:1.21.2")

    implementation("net.engawapg.lib:zoomable:2.13.0")

    implementation("androidx.core:core-splashscreen:1.2.0")

//    implementation("sh.calvin.reorderable:reorderable:3.1.0")
    implementation("io.github.tulis12:reorderable:3.2.1-tulis.1")

    implementation("me.rmyhal.contentment:contentment:2.1.0")


    implementation("com.github.FunkyMuse:Crashy:1.2.0")

    implementation("me.saket.telephoto:zoomable:0.19.0")
    implementation("me.saket.telephoto:zoomable-peek-overlay:0.19.0")
}
