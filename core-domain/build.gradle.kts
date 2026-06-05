// core-domain: pure Kotlin module — NO android, NO firebase, NO androidx dependencies.
// Only kotlinx.coroutines.core (for Flow/StateFlow) and kotlinx-datetime are allowed.
plugins {
    alias(libs.plugins.kotlin.jvm)
    `java-test-fixtures`
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    // Coroutines — only core (Flow/StateFlow/coroutineScope). NO coroutines-android.
    implementation(libs.kotlinx.coroutines.core)

    // kotlinx-datetime for LocalDate, Instant, etc.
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

    // Test fixtures — Arb generators for Kotest property tests
    testFixturesImplementation(libs.kotest.property)
    testFixturesImplementation(libs.kotlinx.coroutines.core)
    testFixturesImplementation(libs.kotlinx.datetime)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
