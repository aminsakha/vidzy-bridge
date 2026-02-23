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

// Task to install pre-commit hook
tasks.register<Copy>("installGitHooks") {
    group = "git hooks"
    description = "Install pre-commit hook to format staged files"

    from(file("${rootProject.rootDir}/scripts/pre-commit"))
    into(file("${rootProject.rootDir}/.git/hooks"))
    fileMode = 0b111101101 // 755 in octal = rwxr-xr-x

    doLast {
        println("✓ Pre-commit hook installed successfully at .git/hooks/pre-commit")
        println("  The hook will automatically format staged files before each commit.")
        println("  Run './gradlew installGitHooks' again to reinstall if needed.")
    }
}

// Run installGitHooks automatically on all assemble tasks
gradle.projectsEvaluated {
    subprojects {
        tasks
            .matching { it.name.startsWith("assemble") }
            .configureEach { dependsOn(rootProject.tasks.named("installGitHooks")) }
    }
}
