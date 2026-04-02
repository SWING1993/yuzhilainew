plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
}

android {
    namespace ="com.common"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    buildFeatures {
        viewBinding = true
    }

//    packagingOptions {
//        resources {
//            excludes += "/META-INF/AL2.0"
//            excludes += "/META-INF/LGPL2.1"
//        }
//    }
}

dependencies {
    implementation(libs.androidx.design)
    implementation(libs.tengxun.mmkv)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.5.1")
}
