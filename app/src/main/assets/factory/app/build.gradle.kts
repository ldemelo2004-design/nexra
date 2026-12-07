import java.security.MessageDigest
import groovy.json.JsonSlurper
plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val factorySpec = JsonSlurper().parse(file("src/main/assets/spec.json")) as Map<*, *>
val suffix = MessageDigest.getInstance("SHA-256").digest(file("src/main/assets/spec.json").readBytes()).take(8).joinToString("") { "%02x".format(it.toInt() and 255) }
android {
    namespace = "ai.nexra.generated"
    compileSdk = 35
    defaultConfig { applicationId = "ai.nexra.generated.p" + suffix; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0"; manifestPlaceholders["appLabel"] = factorySpec["title"].toString() }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
