import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val localConfig = Properties().apply {
    val configFile = rootProject.file("local.properties")
    if (configFile.exists()) configFile.inputStream().use { load(it) }
}
val apiBaseUrl = localConfig.getProperty("BOOKLOOP_API_BASE_URL", "https://booklooop.onrender.com/api/v1/")

android {
    namespace = "com.bookloop.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.bookloop.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.3.0-preview"
        buildConfigField("String", "BOOKLOOP_API_BASE_URL", "\"$apiBaseUrl\"")
        val configKeys = listOf("FIREBASE_ANDROID_API_KEY", "FIREBASE_ANDROID_APP_ID", "FIREBASE_PROJECT_ID", "FIREBASE_SENDER_ID")
        configKeys.forEach { key ->
            val value = localConfig.getProperty(key, "")
            val quoted = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
            buildConfigField("String", key, quoted)
        }
        buildConfigField("boolean", "ENABLE_RAZORPAY_TEST", (localConfig.getProperty("ENABLE_RAZORPAY_TEST", "false") == "true").toString())
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2025.10.00"))
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.9.5")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation(platform("com.google.firebase:firebase-bom:34.5.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.razorpay:checkout:1.6.40")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
