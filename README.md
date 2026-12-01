# Advent of Code

| Language | Path | Years |
|---|---|---|
| Kotlin | [`kotlin/`](kotlin) | 2023, 2024, 2025, 2026 |
| Rust | [`rust/2015`](rust/2015) | 2015 |

## Kotlin

One Gradle build: `utils` holds the shared helpers (`getInput`, `runLevels`, `Vec2`, grids, …), and each year is its own module.

```sh
cd kotlin
./aoc 2025 1          # run day 1 of 2025 (downloads the input first if it's missing)
./aoc fetch 2026 3    # just download an input; `./aoc fetch 2026` gets every unlocked day
./aoc 2023 5 2        # 2023 uses level1/level2 files: day 5, level 2
./aoc new 2027        # scaffold a new year (12 day stubs + empty input files)
./gradlew build       # compile everything
```

The same thing in plain Gradle: `./gradlew :2025:run -Pday=1` (`-Ppart=2` for 2023, `-Pmain=day05.Level2_2Kt` for anything else).

Inputs go in `kotlin/<year>/inputFiles/dayNN/{input,sample}`, and known answers in `inputFiles/day00/solutions` (one `part1,part2` line per day, starting at line 1). These files are gitignored.

To download inputs, copy `.env.example` to `.env` in the repo root and set `AOC_SESSION` to the value of your adventofcode.com `session` cookie. `.env` is gitignored. 2023 reads inputs from `src/main/resources` instead.

## Rust (2015)

```sh
cd rust/2015
cargo solve 01
```
