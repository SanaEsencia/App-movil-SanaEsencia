plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

android {
    namespace = "cl.sanaesencia.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.sanaesencia.app"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    // Firma de la version release con el keystore del equipo (APK y AAB firmados)
    signingConfigs {
        create("release") {
            storeFile = file("../keystore/sanaesencia.jks")
            storePassword = "sanaesencia123"
            keyAlias = "sanaesencia"
            keyPassword = "sanaesencia123"
        }
    }

    buildTypes {
        release {
            // Sin optimización: con ella activada la versión release se cerraba al abrir
            optimization {
                enable = false
            }
            // Usa la firma de arriba al generar la version release
            signingConfig = signingConfigs.getByName("release")
        }
    }

    buildTypes {
        release {
            // Sin optimización: con ella activada la versión release se cerraba al abrir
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
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    // Guía 9: Window Size Classes
    implementation(libs.androidx.compose.material3.window.size)
    // Guía 10: navegación
    implementation(libs.androidx.navigation.compose)
    // Guías 11 y 13: ViewModel compartido con viewModel()
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // Guía 12: persistencia local
    implementation(libs.androidx.datastore.preferences)
    // Íconos (Icons.Default.Menu, Home, Person...)
    implementation(libs.androidx.compose.material.icons.core)
    // Estado y tareas en segundo plano (guías 10, 11 y 12)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    // Room: base de datos local
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    // Permite que JUnit 5 también ejecute las pruebas antiguas escritas con JUnit 4
    testRuntimeOnly(libs.junit.vintage.engine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}