plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.room)
}

android {
    namespace = "io.github.caffelatte23.curio"
    compileSdk { version = release(37) { minorApiLevel = 2 } }

    defaultConfig {
        applicationId = "io.github.caffelatte23.curio"
        minSdk = 31
        targetSdk = 37
        versionCode = 2
        versionName = "0.2.0"
    }

    signingConfigs {
        // 同じ鍵で署名したAPKだけが、データを残したまま上書きで入る。鍵は公開しないので、なければ各環境の既定の鍵を使う
        val sharedKey = file("debug.keystore")
        if (sharedKey.exists()) {
            getByName("debug") { storeFile = sharedKey }
        }
    }

    buildTypes {
        release {
            // 端末に入れるのはこれ。デバッグ版より小さく、動きも軽い
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    lint {
        warningsAsErrors = true
        // 新しい版が出ただけでCIが落ちないようにする
        disable += setOf("AndroidGradlePluginVersion", "GradleDependency", "NewerVersionAvailable", "OldTargetApi")
    }
}

kotlin {
    compilerOptions {
        allWarningsAsErrors = true
    }
}

composeCompiler {
    // 変わらない型だと伝え、同じ中身の案を描き直さないようにする
    stabilityConfigurationFiles.add(layout.projectDirectory.file("compose-stability.conf"))
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.activity.compose)
    implementation(libs.compose.material3)
    implementation(libs.core.ktx)
    implementation(libs.datastore.preferences)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.navigation3.runtime)
    implementation(libs.navigation3.ui)
    implementation(libs.room.runtime)
    implementation(libs.serialization.json)
    implementation(libs.work.runtime)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.sqlite.bundled.jvm)
}

// テストが設計の図と表を読むので、文書が変わったらテストし直す
tasks.withType<Test>().configureEach {
    inputs.files(
        rootProject.files("docs/design.md", "docs/spec.md", "docs/screens/ThemeTokens.dc.html"),
    ).withPathSensitivity(PathSensitivity.RELATIVE)
}
