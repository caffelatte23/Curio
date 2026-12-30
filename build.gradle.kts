buildscript {
    // ビルドの道具が引く古い版に既知の脆弱性があるので、直った版にそろえる。上流が上げたら消す。アプリには入らない
    val patchedTools by extra(
        listOf(
            "ch.qos.logback:logback-classic:1.5.34",
            "ch.qos.logback:logback-core:1.5.34",
            "com.google.guava:guava:33.7.2-jre",
            "org.apache.commons:commons-lang3:3.18.0",
            "org.apache.httpcomponents:httpclient:4.5.14",
            "org.bitbucket.b_c:jose4j:0.9.6",
            "org.bouncycastle:bcpkix-jdk18on:1.85",
            "org.bouncycastle:bcprov-jdk18on:1.85",
            "org.bouncycastle:bcutil-jdk18on:1.85",
            "org.jdom:jdom2:2.0.6.1",
        ),
    )
    configurations.classpath { resolutionStrategy.force(patchedTools) }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room) apply false
}

val patchedTools: List<String> by extra
allprojects {
    configurations.configureEach { resolutionStrategy.force(patchedTools) }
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
