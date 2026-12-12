import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.ksp)
}

val localConfig = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}
val catalogUrl = localConfig.getProperty("SUPABASE_URL", "").trim()
val catalogKey = localConfig.getProperty("SUPABASE_KEY", "").trim()
    .takeIf { it.matches(Regex("sb_publishable_[A-Za-z0-9_-]+")) }.orEmpty()

android {

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }
    namespace = "com.example.sporta"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        val httpsUrl = catalogUrl.takeIf { it.matches(Regex("https://[A-Za-z0-9.-]+/?")) }.orEmpty()
        buildConfigField("String", "SUPABASE_URL", "\"" + httpsUrl + "\"")
        buildConfigField("String", "SUPABASE_KEY", "\"" + catalogKey + "\"")
        applicationId = "com.example.sporta"
        minSdk = 29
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
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.gson)
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.gridlayout:gridlayout:1.0.0")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("com.tbuonomo:dotsindicator:5.1.0")
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}