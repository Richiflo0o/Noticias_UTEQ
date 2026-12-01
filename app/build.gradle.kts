import java.util.Base64
import java.util.Properties
import groovy.json.JsonOutput

plugins {
    alias(libs.plugins.android.application)
}

val local = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
fun setting(name: String) = local.getProperty(name, "").trim().trim('"', '\'')
val projectUrl = setting("SUPABASE_URL").trimEnd('/').removeSuffix("/rest/v1")
val publicKey = setting("SUPABASE_KEY").takeIf { key ->
    key.startsWith("sb_publishable_") || runCatching {
        val payload = String(Base64.getUrlDecoder().decode(key.split('.')[1]), Charsets.UTF_8)
        Regex("\"role\"\\s*:\\s*\"anon\"").containsMatchIn(payload)
    }.getOrDefault(false)
}.orEmpty()

android {
    namespace = "com.example.noticiasuteq"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        buildConfigField("String", "SUPABASE_URL", JsonOutput.toJson(projectUrl))
        buildConfigField("String", "SUPABASE_KEY", JsonOutput.toJson(publicKey))
        applicationId = "com.example.noticiasuteq"
        minSdk = 27
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { buildConfig = true }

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
}

dependencies {
    implementation("io.github.jan-tennert.supabase:postgrest-kt:3.6.0")
    implementation("io.ktor:ktor-client-android:3.5.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
