plugins {
    alias(libs.plugins.android.application)
}
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.example.interfaceuser"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.interfaceuser"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    packaging {
        resources {
            merges.add("META-INF/CONTRIBUTORS.md")
            merges.add("META-INF/LICENSE.md")
            merges.add("META-INF/NOTICE.md")
        }
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation("com.google.firebase:firebase-firestore:27.2.0")
    implementation(libs.material)
    implementation("com.atilika.kuromoji:kuromoji-ipadic:0.9.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}