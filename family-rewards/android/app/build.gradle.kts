plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ru.udavkaa.familycircle"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "ru.udavkaa.familycircle"
        minSdk = 26
        targetSdk = 34
        versionCode = 3
        versionName = "0.3.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    signingConfigs {
        create("familyUpload") {
            storeFile = rootProject.file("family-upload.p12")
            storeType = "PKCS12"
            storePassword = providers.environmentVariable("FAMILY_KEYSTORE_PASSWORD").orNull
            keyAlias = providers.environmentVariable("FAMILY_KEY_ALIAS").orNull
            keyPassword = providers.environmentVariable("FAMILY_KEY_PASSWORD").orNull
        }
    }

    buildTypes {
        debug {
            if (rootProject.file("family-upload.p12").exists()) {
                signingConfig = signingConfigs.getByName("familyUpload")
            }
        }
        release {
            isMinifyEnabled = false
            if (rootProject.file("family-upload.p12").exists()) {
                signingConfig = signingConfigs.getByName("familyUpload")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources.excludes += "META-INF/*"
    }
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.graphics)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.coroutines.android)
    implementation(libs.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation("androidx.compose.material:material-icons-extended:1.7.5")

    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.junit)
}
