import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

fun urlApi(propiedad: String, predeterminada: String, permiteHttp: Boolean): String {
    val url = providers.gradleProperty(propiedad).getOrElse(predeterminada).trim()
    val uri = URI.create(url)
    require(uri.host != null && uri.userInfo == null && uri.query == null && uri.fragment == null &&
        (uri.scheme == "https" || permiteHttp && uri.scheme == "http")) {
        "Configura $propiedad con una URL válida y sin credenciales"
    }
    return url.trimEnd('/') + "/"
}

val urlApiDebug = urlApi("logollingApiUrl", "http://100.114.119.37:8080/", permiteHttp = true)
val urlApiRelease = urlApi("logollingApiUrlRelease", "https://logolling.invalid/", permiteHttp = false)

android {
    namespace = "com.marponlac.logolling"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.marponlac.logolling"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "API_URL", "\"$urlApiDebug\"")
        }
        release {
            buildConfigField("String", "API_URL", "\"$urlApiRelease\"")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.gson)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation.compose)
    implementation(libs.constraintlayout.compose)

    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    // Conversión JSON
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

}