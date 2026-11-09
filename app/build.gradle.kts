import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "com.jon.pinchazos"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.jonlabs.pinchazos"
        minSdk = 26
        targetSdk = 37
        // versionCode es el número de commits: cada build tras un commit nuevo es una actualización
        // (Play exige que suba siempre). versionName es lo que ve la gente: se cambia a mano al publicar.
        val commits = providers.exec { commandLine("git", "rev-list", "--count", "HEAD") }
            .standardOutput.asText.get().trim().toInt()
        versionCode = commits
        versionName = "1.0"
    }

    // Clave de subida a la Play Store, solo si existe keystore.properties (no se sube a git):
    // storeFile=…/pinchazos-subida.jks, storePassword=…, keyAlias=pinchazos, keyPassword=…
    val claveSubida = rootProject.file("keystore.properties").takeIf { it.exists() }?.let { f ->
        Properties().apply { f.inputStream().use { load(it) } }
    }
    signingConfigs {
        if (claveSubida != null) {
            create("subida") {
                storeFile = file(claveSubida.getProperty("storeFile"))
                storePassword = claveSubida.getProperty("storePassword")
                keyAlias = claveSubida.getProperty("keyAlias")
                keyPassword = claveSubida.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // La de debug va mucho más lenta (Compose sin optimizar): para el móvil, siempre la release.
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // Firmada con la clave de debug de este ordenador, como las versiones anteriores:
            // así se instala encima sin perder los pinchazos. La de la Play Store llevará su clave de subida.
            signingConfig = if (project.hasProperty("playstore") && claveSubida != null) {
                signingConfigs.getByName("subida")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    // Los textos van en Kotlin y el idioma se elige dentro de la app: que Play no reparta los recursos por
    // idioma, o los de Android (selectores de fecha…) saldrían en el del móvil y no en el elegido.
    bundle {
        language { enableSplit = false }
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
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            // Robolectric necesita acceso a internals de java.base en JDK 17+.
            it.jvmArgs(
                "--add-exports=java.base/jdk.internal.access=ALL-UNNAMED",
                "--add-opens=java.base/java.io=ALL-UNNAMED",
            )
        }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core.ktx)
    testImplementation(libs.kotlinx.coroutines.test)
}
