plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.parcelize) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.google.services) apply false
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.ksp) apply false
}

val installGitHooks = tasks.register<Copy>("installGitHooks") {
    group = "git hooks"
    description = "Install/upgrade the pre-commit hook into .git/hooks"

    val gitHooksDir = file("${rootProject.rootDir}/.git/hooks")

    onlyIf { gitHooksDir.exists() }

    from(file("${rootProject.rootDir}/scripts/pre-commit"))
    into(gitHooksDir)

    doLast {
        val hook = gitHooksDir.resolve("pre-commit")
        hook.setExecutable(true)
        println("Pre-commit hook installed/updated")
    }
}

/** Run installGitHooks before every build-related task */
gradle.projectsEvaluated {
    allprojects {
        tasks
            .matching {
                it.name == "build" || it.name.startsWith("assemble") || it.name == "preBuild"
            }
            .configureEach { dependsOn(installGitHooks) }
    }
}
