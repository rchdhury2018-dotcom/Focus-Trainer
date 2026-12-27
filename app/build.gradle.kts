plugins {
    id("com.android.application")
    id("com.google.gms.google-services")
}

android {
    namespace = "cs477.gmu.p3_rchowdh6"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cs477.gmu.p3_rchowdh6"
        minSdk = 30
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.firebase.database)
    implementation(libs.material)
    testImplementation(libs.junit)
    implementation(platform("com.google.firebase:firebase-bom:35.1.0"))
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

}