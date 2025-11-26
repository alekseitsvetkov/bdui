plugins {
    kotlin("jvm") version "2.0.21"
    kotlin("plugin.serialization") version "2.0.21"
}

repositories {
    mavenCentral()
    google()
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    // Добавь сюда зависимости на Compose UI / Material в своём проекте.
    // Например, для Android:
    // implementation("androidx.compose.ui:ui:1.7.0")
    // implementation("androidx.compose.material3:material3:1.3.0")
}
