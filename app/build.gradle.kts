plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.techvisiondz.snooperstop"
    compileSdk = 36

    val hasSigningEnv = !System.getenv("SNOOPERSTOP_KEYSTORE_PATH").isNullOrEmpty() &&
                        !System.getenv("SNOOPERSTOP_KEYSTORE_PASSWORD").isNullOrEmpty() &&
                        !System.getenv("SNOOPERSTOP_KEY_ALIAS").isNullOrEmpty() &&
                        !System.getenv("SNOOPERSTOP_KEY_PASSWORD").isNullOrEmpty()

    if (hasSigningEnv) {
        signingConfigs {
            create("release") {
                storeFile = file(System.getenv("SNOOPERSTOP_KEYSTORE_PATH")!!)
                storePassword = System.getenv("SNOOPERSTOP_KEYSTORE_PASSWORD")!!
                keyAlias = System.getenv("SNOOPERSTOP_KEY_ALIAS")!!
                keyPassword = System.getenv("SNOOPERSTOP_KEY_PASSWORD")!!
            }
        }
    }

    defaultConfig {
        applicationId = "com.techvisiondz.snooperstop"
        minSdk = 36
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasSigningEnv) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    if (!hasSigningEnv) {
        gradle.taskGraph.whenReady {
            val isReleaseBuildRequested = allTasks.any { task ->
                task.name.equals("build", ignoreCase = true) ||
                task.name.equals("assembleRelease", ignoreCase = true) ||
                task.name.equals("bundleRelease", ignoreCase = true) ||
                (task.name.startsWith("publish", ignoreCase = true) && task.name.contains("Release", ignoreCase = true))
            }
            if (isReleaseBuildRequested) {
                throw GradleException(
                    "Production release signing credentials are missing!\n" +
                    "To build a signed release variant, set the following environment variables:\n" +
                    "  - SNOOPERSTOP_KEYSTORE_PATH (e.g. D:\\AndroidSigning\\SnooperStop-release.jks)\n" +
                    "  - SNOOPERSTOP_KEYSTORE_PASSWORD\n" +
                    "  - SNOOPERSTOP_KEY_ALIAS (e.g. snooperstop_release)\n" +
                    "  - SNOOPERSTOP_KEY_PASSWORD\n" +
                    "Debug builds do not require these environment variables."
                )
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
    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(17)
        }
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.play.services.location)
    implementation(libs.play.services.auth)
    implementation(libs.kotlinx.coroutines.play.services)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
