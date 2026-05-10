import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.spotless.plugin) apply false
    id("ir.vidzy.gradle.spotless")
}

extra["build_versions"] = mapOf("min_sdk" to 21, "compile_sdk" to 36, "target_sdk" to 36)

fun RepositoryHandler.addRepos() {
    maven { url = uri("https://maven.myket.ir") }
    google()
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

allprojects { repositories { addRepos() } }

subprojects {
    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions { jvmTarget.set(JvmTarget.JVM_17) }
    }
}

val installGitHooks = tasks.register<Copy>("installGitHooks") {
    group = "git hooks"
    description = "Install/upgrade the pre-commit hook into .git/hooks"

    val gitHooksDir = file("${rootProject.rootDir}/.git/hooks")

    // Skip safely if .git does not exist (CI, zip source, etc.)
    onlyIf { gitHooksDir.exists() }

    from(file("${rootProject.rootDir}/scripts/pre-commit"))
    into(gitHooksDir)
    fileMode = 0b111101101 // 755

    doLast {
        println("Pre-commit hook installed/updated")
    }
}

/**
 * Run installGitHooks before every build-related task
 */
gradle.projectsEvaluated {
    allprojects {
        tasks.matching {
            it.name == "build" ||
                    it.name.startsWith("assemble") ||
                    it.name == "preBuild"
        }.configureEach {
            dependsOn(installGitHooks)
        }
    }
}
