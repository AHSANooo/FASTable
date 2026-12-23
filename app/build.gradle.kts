import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.gms.google.services)
    kotlin("kapt")
}

// Local only, ignored by Git. Read at build time.
val sheetsCredentials = rootProject.file("sheets-service-account.json")
val sheetsCredentialsB64: String =
    if (sheetsCredentials.exists()) Base64.getEncoder().encodeToString(sheetsCredentials.readBytes()) else ""

android {
    namespace = "com.example.fastable"
    compileSdk = 36

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.example.fastable"
        minSdk = 26
        targetSdk = 36
        versionCode = 8
        versionName = "1.0.8"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        multiDexEnabled = true
        buildConfigField("String", "SHEETS_CREDENTIALS_B64", "\"$sheetsCredentialsB64\"")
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
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    sourceSets {
        getByName("main") {
            assets.srcDirs("src/main/assets", "src/assets")
        }
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE",
                "META-INF/LICENSE.txt",
                "META-INF/license.txt",
                "META-INF/NOTICE",
                "META-INF/NOTICE.txt",
                "META-INF/notice.txt",
                "META-INF/ASL2.0",
                "META-INF/*.kotlin_module",
                "META-INF/INDEX.LIST",
                "META-INF/io.netty.versions.properties",
                "META-INF/MANIFEST.MF"
            )
            pickFirsts += setOf(
                "mozilla/public-suffix-list.txt"
            )
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
   // implementation(libs.firebase.auth)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation("com.google.android.gms:play-services-auth:21.2.0")
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.database)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("de.hdodenhof:circleimageview:3.1.0")

    implementation("com.google.firebase:firebase-bom:33.1.0")

    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.8.0")
    implementation("androidx.core:core-ktx:1.10.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.9.0")
    implementation("com.google.firebase:firebase-auth-ktx:22.1.0")
    implementation("androidx.drawerlayout:drawerlayout:1.2.0")

    // Google Sheets API
    implementation("com.google.apis:google-api-services-sheets:v4-rev612-1.25.0")
    implementation("com.google.api-client:google-api-client-android:1.32.1")
    implementation("com.google.auth:google-auth-library-oauth2-http:1.19.0")

    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Gson for JSON parsing
    implementation("com.google.code.gson:gson:2.10.1")

    // Kotlin Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")

    // Lifecycle components
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // RecyclerView
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // Firebase Realtime Database for user data (Free tier: unlimited, auto-created)
    implementation("com.google.firebase:firebase-database-ktx:20.3.0")

    // Firebase Cloud Messaging for push notifications
    implementation("com.google.firebase:firebase-messaging-ktx:23.4.0")

    // Firebase Remote Config for app updates
    implementation("com.google.firebase:firebase-config-ktx:21.6.0")

    // WorkManager for scheduling notifications
    implementation("androidx.work:work-runtime-ktx:2.9.0")

    //glide for image loading
    implementation("com.github.bumptech.glide:glide:4.15.1")
    kapt("com.github.bumptech.glide:compiler:4.15.1")

    // Picasso for better image loading/caching
    implementation("com.squareup.picasso:picasso:2.8")

    // Apache POI for Excel reading (optimized for Android)
    implementation("org.apache.poi:poi:5.2.3")
    implementation("org.apache.poi:poi-ooxml:5.2.3") {
        exclude(group = "org.apache.logging.log4j")
        exclude(group = "xml-apis")
        exclude(group = "stax")
    }

    // MultiDex support
    implementation("androidx.multidex:multidex:2.0.1")

    // Core library desugaring for backward compatibility
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.0.4")

}

// >> GIT_ALL_IN_ONE:preBuildStartApi
tasks.named("preBuild") { dependsOn(rootProject.tasks.named("startApi")) }
// << GIT_ALL_IN_ONE:preBuildStartApi
