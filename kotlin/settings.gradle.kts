rootProject.name = "aoc-kotlin"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

include(":utils")
include(":runner")

// Every 4-digit directory (2023, 2024, ...) is a year module. `./aoc new <year>` creates one.
rootDir
    .listFiles { f -> f.isDirectory && f.name.matches(Regex("\\d{4}")) }
    .orEmpty()
    .sortedBy { it.name }
    .forEach { include(":${it.name}") }
