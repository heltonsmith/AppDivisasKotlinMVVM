plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.miapp.appdivisaskotlinmvvm"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.miapp.appdivisaskotlinmvvm"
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
    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // MVVM
    implementation("androidx.core:core-ktx:1.17.0") // O la versión que tengas
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.activity:activity-ktx:1.11.0") // Para el `by viewModels`
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.3") // Para ViewModel y viewModelScope
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.3")  // Para LiveData

    // Dependencias para Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0") // O Moshi si prefieres

    // Dependencia para utilizar coroutines en el ámbito de la actividad
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3") // Para coroutines
}