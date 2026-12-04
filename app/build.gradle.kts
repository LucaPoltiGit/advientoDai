import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// Repo privado de los videos y clave de solo lectura: viven en local.properties (fuera de Git).
val localProperties: Properties = Properties().apply {
    rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use(::load)
}

android {
    namespace = "com.adviento.calendario"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.adviento.calendario"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "1.1.0"
        buildConfigField("String", "VIDEOS_REPO", "\"${localProperties.getProperty("videos.repo", "")}\"")
        buildConfigField("String", "VIDEOS_TOKEN", "\"${localProperties.getProperty("videos.token", "")}\"")
    }
    // Firma de la versión final: la clave y sus datos viven en local.properties (fuera de Git).
    val releaseStore = localProperties.getProperty("release.storeFile")?.let(rootProject::file)?.takeIf { it.isFile }
    signingConfigs {
        if (releaseStore != null) {
            create("release") {
                storeFile = releaseStore
                storePassword = localProperties.getProperty("release.storePassword")
                keyAlias = localProperties.getProperty("release.keyAlias")
                keyPassword = localProperties.getProperty("release.keyPassword")
            }
        }
    }
    buildTypes {
        debug {
            // La de prueba (con Tester) se instala aparte de la final, sin pisarla.
            applicationIdSuffix = ".prueba"
        }
        release {
            // Sin clave (otra PC), se arma igual pero sin firmar.
            signingConfig = signingConfigs.findByName("release")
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
    testOptions {
        unitTests.all { test ->
            // `-PverificarContenido` (o `=N` para revisar hasta el día N) activa ContenidoRealTest.
            val verificar = providers.gradleProperty("verificarContenido")
            test.systemProperty("adviento.verificarContenido", verificar.getOrElse("no"))
            test.inputs.dir("src/main/assets")
            if (verificar.isPresent) test.testLogging.showStandardStreams = true
        }
    }
}

kotlin {
    compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.lottie.compose)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
