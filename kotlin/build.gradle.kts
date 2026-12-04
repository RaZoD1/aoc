plugins {
    kotlin("jvm") version "2.4.21" apply false
}

val yearProjects = subprojects.filter { it.name.matches(Regex("\\d{4}")) }

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")

    extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
        jvmToolchain(24)
    }

    if (name == "utils") return@subprojects

    dependencies { "implementation"(project(":utils")) }
}

// The CLI behind ./aoc: one JVM with every year on the classpath, so `test all` / `bench all` work.
project(":runner") {
    apply(plugin = "application")

    dependencies {
        yearProjects.forEach { "implementation"(it) }
    }

    extensions.configure<JavaApplication> {
        mainClass.set("dev.freunberger.aoc.MainKt")
    }

    tasks.named<JavaExec>("run") {
        workingDir = rootDir
        standardInput = System.`in`
    }
}
