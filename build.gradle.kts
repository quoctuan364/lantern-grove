plugins { id("com.android.application") version "9.1.0" }

// Keep the small demo readable at repository root. Stage only named sources.
val mainSrc = tasks.register<Sync>("stageGame") {
    from(projectDir) { include("MainActivity.kt","Garden.kt","Round.kt") }
    into(layout.buildDirectory.dir("sources/game"))
}
val testSrc = tasks.register<Sync>("stageTests") {
    from(projectDir) { include("RoundTest.kt") }
    into(layout.buildDirectory.dir("sources/tests"))
}
android {
    namespace = "dev.lanterngrove.play"
    compileSdk { version = release(36) { minorApiLevel = 1 } }
    defaultConfig {
        applicationId = "dev.lanterngrove.play"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        ndk { abiFilters += "arm64-v8a" }
    }
    sourceSets["main"].manifest.srcFile("AndroidManifest.xml")
    sourceSets["main"].kotlin.srcDir("build/sources/game")
    sourceSets["test"].kotlin.srcDir("build/sources/tests")
}
tasks.named("preBuild") { dependsOn(mainSrc, testSrc) }
dependencies {
    implementation("androidx.activity:activity-ktx:1.12.4")
    implementation("androidx.core:core-ktx:1.18.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-livedata:2.10.0")
    implementation("androidx.camera:camera-view:1.6.0")
    implementation("com.presagetech:smartspectra:3.5.0")
    testImplementation("junit:junit:4.13.2")
}

