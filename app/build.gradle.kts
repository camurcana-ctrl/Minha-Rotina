plugins {
    id("com.android.application")
}

// Cada vez que o GitHub gera o APK, o número da versão sobe sozinho.
val buildNumber = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

android {
    namespace = "com.minharotina.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.minharotina.app"
        minSdk = 26
        targetSdk = 34
        versionCode = buildNumber
        versionName = "1.$buildNumber"
        // Repositório onde o app procura versões novas (preenchido pelo GitHub).
        resValue("string", "update_repo", System.getenv("GITHUB_REPOSITORY") ?: "")
    }

    // Assinatura fixa: sem ela, o Android não deixaria instalar uma versão nova por cima da antiga.
    signingConfigs {
        create("rotina") {
            storeFile = file("rotina.keystore")
            storePassword = "rotina123"
            keyAlias = "rotina"
            keyPassword = "rotina123"
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfig = signingConfigs.getByName("rotina")
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("rotina")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
