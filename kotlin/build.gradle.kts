plugins {
    kotlin("jvm") version "2.2.21" apply false
}

// 2023 predates the shared utils and keeps its own Utils.kt (same root package, so it can't depend on :utils).
val standaloneYears = setOf("2023")

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
        jvmToolchain(24)
    }

    if (name == "utils") return@subprojects

    apply(plugin = "application")

    if (name !in standaloneYears) {
        dependencies.add("implementation", project(":utils"))
    }

    // Pick the main class from -Pday=<n> (and -Ppart=<n> for 2023's level1/level2 files),
    // or pass -Pmain=<fully.qualified.MainKt> to run anything else.
    val day = (findProperty("day") as String?)?.toInt()?.let { "%02d".format(it) }
    val part = (findProperty("part") as String?) ?: "1"
    val explicitMain = findProperty("main") as String?

    extensions.configure<JavaApplication> {
        mainClass.set(
            explicitMain
                ?: when {
                    day == null -> "unset.UseDashPday"
                    name in standaloneYears -> "day$day.Level${part}Kt"
                    else -> "day$day.Day${day}Kt"
                },
        )
    }

    tasks.named<JavaExec>("run") {
        // getInput() reads ./inputFiles/dayNN/..., relative to the year directory.
        workingDir = projectDir
        standardInput = System.`in`
        doFirst {
            require(explicitMain != null || day != null) {
                "Pass -Pday=<n> (e.g. ./gradlew :${project.name}:run -Pday=1) or use ./aoc ${project.name} <day>"
            }
        }
    }
}
