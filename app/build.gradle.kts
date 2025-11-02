plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.examenparcial2.cliente"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.examenparcial2.cliente"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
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
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
    implementation(libs.lifecycle.runtime)
    implementation(libs.gson)

    // Room
    implementation (libs.room.runtime)
    annotationProcessor (libs.room.compiler)

    // Retrofit + OkHttp
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)

    // WorkManager
    implementation(libs.work.runtime)

    // Compressor de imágenes (opcional)
    implementation(libs.compressor)

    // Permisos y cámara
    implementation(libs.activity.v191)
    implementation(libs.fragment)

    // FileProvider y compat
    implementation(libs.core)
}