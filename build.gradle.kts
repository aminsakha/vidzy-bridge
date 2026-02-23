buildscript { apply(from = "versions.gradle") }

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.kapt) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.spotless.plugin) apply false
    id("ir.kidzyland.gradle.spotless")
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
