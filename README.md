# Advent of Code

| Language | Path | Years |
|---|---|---|
| Kotlin | [`kotlin/`](kotlin) | 2023, 2024, 2025, 2026 |
| Rust | [`rust/2015`](rust/2015) | 2015 |

## Kotlin

```sh
cd kotlin
./aoc run 2025 8              # solve once (fetches the input if missing)
./aoc run 2025 8 --sample     # on inputFiles/day08/sample
./aoc test 2025               # samples + known answers, exit 1 on a wrong one
./aoc bench 2025 8            # cold run, then warm median/min/mean
./aoc bench all --md          # table per year + all years
./aoc bench all --json b.json # raw numbers + machine/commit info
./aoc profile 2026 5 --part 2  # which lines take the time and allocate (JFR, warm)
./aoc fetch 2026 [day]
./aoc sample 2026 5 [name]    # clipboard/stdin -> inputFiles/day05/<name>
./aoc new 2027
./aoc completion install      # Tab completion (bash-completion, per user)
```

A day is `kotlin/<year>/src/main/kotlin/dev/freunberger/aoc<year>/dayNN/DayNN.kt`:

```kotlin
val puzzle =
    puzzle(2026, 4, name = "optional") {
        part1(answer = 7920) { solveLevel1(it.lines) }
        part2 { solveLevel2(it.lines) }
        sample(part1 = 18, part2 = 9)
    }
```

Each part parses its own `Input` and the timing includes that parsing; reading the file is not timed. Inputs and samples live in the gitignored `<year>/inputFiles/dayNN/`. For `fetch`, put `AOC_SESSION=<session cookie>` in `.env` in the repo root.

For debug output use `debug { "…" }` (or `debugSample { … }` for samples only) instead of `println`: it prints in `run`, in `test` only with `--debug`, never in `bench`, and costs nothing when off.

## Rust (2015)

```sh
cd rust/2015
cargo solve 01
```

## AI

The solutions are written by hand. The Kotlin run/test/bench tooling (`./aoc`, the `runner` module, `Puzzle.kt`, `Cli.kt`, `Input.kt`, `Debug.kt` and `Profiler.kt` in `utils`) and the migration of old days to it were done with AI assistance.
