// core-data: Android library module — DTOs, mappers, repository implementations.
// Depends on :core-domain for interfaces and domain models.
plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.sistemkp.data"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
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

    // Mirror the same flavor dimension as :app so Gradle can resolve
    // variant-aware dependencies correctly (Task 21.1).
    flavorDimensions += "backend"
    productFlavors {
        create("fake") {
            dimension = "backend"
        }
        create("firestore") {
            dimension = "backend"
        }
    }

    sourceSets {
        // fake flavor: include FakeRepositoryModule DI file
        getByName("fake") {
            kotlin.srcDirs("src/fake/kotlin")
        }
        // firestore flavor: include FirebaseRepositoryModule DI file
        getByName("firestore") {
            kotlin.srcDirs("src/firestore/kotlin")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Domain layer — interfaces and models
    api(project(":core-domain"))

    // Core desugaring
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")

    // AndroidX Core
    implementation(libs.androidx.core.ktx)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // Firebase BOM — used by firebase/ sub-package (Phase 7)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth.ktx)
    implementation(libs.firebase.firestore.ktx)
    implementation(libs.firebase.storage.ktx)
    implementation(libs.firebase.messaging.ktx)

    // kotlinx-datetime
    implementation(libs.kotlinx.datetime)

    // Unit Tests
    testImplementation(libs.junit5.api)
    testImplementation(libs.junit5.params)
    testRuntimeOnly(libs.junit5.engine)
    testImplementation(libs.kotest.runner.junit5)
    testImplementation(libs.kotest.assertions.core)
    testImplementation(libs.kotest.property)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)

    // Android Instrumented Tests
    androidTestImplementation(libs.junit.android)
    androidTestImplementation(libs.espresso.core)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
