import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}
val localProps = Properties().apply {
    load(rootProject.file("local.properties").inputStream())
}
val apiKey = localProps.getProperty("GOOGLE_API_KEY") ?: ""
android {
    namespace = "com.example.aiapp"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.aiapp"
        minSdk = 35
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        buildConfigField("String", "GOOGLE_API_KEY", "\"$apiKey\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildFeatures {
            buildConfig = true
        }
        packaging {
            resources {
                excludes += "/META-INF/INDEX.LIST"
                excludes += "/META-INF/DEPENDENCIES"
                // מומלץ גם להחריג קבצי מטא נפוצים נוספים (למקרה שיופיעו):
                excludes += "/META-INF/AL2.0"
                excludes += "/META-INF/LGPL2.1"
                excludes += "/META-INF/NOTICE*"
                excludes += "/META-INF/LICENSE*"
            }
        }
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
    implementation("com.google.genai:google-genai:1.24.0")
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}