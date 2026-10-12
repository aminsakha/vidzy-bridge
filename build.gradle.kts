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
    alias(libs.plugins.firebase.crashlytics) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.compose.compiler) apply false
}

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

// Paste into the ROOT build.gradle.kts of an Android project that has run setup-ai-core.sh.
// Pulls the latest ai-core commit into the .ai/core git submodule and relinks Skills into
// every agent's discovery path (.claude/skills, .agents/skills, .agent/skills,
// .opencode/skills). Safe to re-run any time — does not touch CLAUDE.md, AGENTS.md, or
// .ai/project/ (see sync/update-core.sh for what it does and doesn't touch). Commit the
// updated .ai/core submodule pointer afterwards.
//
// Usage: ./gradlew updateAiCore
// To point at a non-default remote: git submodule set-url .ai/core <url>

tasks.register<Exec>("updateAiCore") {
    group = "ai-core"
    description = "Pull the latest ai-core submodule commit and relink Skills for every agent"
    workingDir = rootDir

    val updateScript = file(".ai/core/sync/update-core.sh")
    if (!updateScript.exists()) {
        throw GradleException(
            "$updateScript not found. Run setup-ai-core.sh once to bootstrap .ai/core/ first."
        )
    }
    commandLine("bash", updateScript.absolutePath)

}
