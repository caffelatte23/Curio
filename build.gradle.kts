plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}

val ktlint: Configuration by configurations.creating

dependencies {
    ktlint(libs.ktlint.cli) {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        }
    }
    ktlint(libs.compose.rules.ktlint)
}

val kotlinSources =
    fileTree(rootDir) {
        include("*.gradle.kts", "app/*.gradle.kts", "app/src/**/*.kt")
    }

val ktlintCheck by tasks.registering(JavaExec::class) {
    description = "Kotlinの書式とComposeの決まりを調べる"
    group = "verification"
    val report = layout.buildDirectory.file("reports/ktlint.txt")
    inputs.files(kotlinSources, ".editorconfig").withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.file(report)
    outputs.cacheIf { true }
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    args("--relative", "--reporter=plain", "--reporter=plain,output=${report.get().asFile}")
    args(kotlinSources.files.map { it.relativeTo(rootDir).path })
}

tasks.register<JavaExec>("ktlintFormat") {
    description = "Kotlinの書式を直す"
    group = "formatting"
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args("--format", "--relative")
    args(kotlinSources.files.map { it.relativeTo(rootDir).path })
}

tasks.register("ci") {
    description = "CIと同じ検査とビルドをまとめて行う"
    group = "verification"
    dependsOn(ktlintCheck, ":app:lintDebug", ":app:testDebugUnitTest", ":app:assembleDebug")
}
