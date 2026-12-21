plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
fun quoted(value: String) = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n") + "\""
android {
    namespace = "at.cip.sevensegment"
    compileSdk = 35
    defaultConfig {
        applicationId = "at.cip.sevensegment"
        minSdk = 24
        targetSdk = 35
        versionCode = (System.getenv("APK_VERSION_CODE") ?: "1").toInt().also { require(it in 1..2100000000) }
        versionName = "0.1.0"
        buildConfigField("String", "SOURCE_REF", quoted(System.getenv("GITHUB_REF") ?: ""))
        buildConfigField("String", "SOURCE_SHA", quoted(System.getenv("GITHUB_SHA") ?: ""))
        buildConfigField("String", "CI_RUN", quoted(System.getenv("GITHUB_RUN_ID") ?: ""))
        buildConfigField("String", "CI_ATTEMPT", quoted(System.getenv("GITHUB_RUN_ATTEMPT") ?: ""))
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    testImplementation("junit:junit:4.13.2")
}
