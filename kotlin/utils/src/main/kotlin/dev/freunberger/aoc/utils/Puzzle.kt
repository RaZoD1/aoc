package dev.freunberger.aoc.utils

/**
 * One day's solution. Declare it as a top-level `val puzzle` in `dev.freunberger.aoc<year>.dayNN`
 * (file `DayNN.kt`) so the runner can find it:
 *
 * ```
 * val puzzle = puzzle(2026, 4, name = "Optional Title") {
 *     part1(answer = 1234) { solveLevel1(it.lines) }
 *     part2 { TODO() }
 *     sample(part1 = 18, part2 = 9)         // inputFiles/day04/sample
 *     sample("sample2", part2 = 42)
 * }
 *
 * fun main(args: Array<String>) = puzzle.main(args)
 * ```
 */
class Puzzle(
    val year: Int,
    val day: Int,
    val name: String?,
    val parts: List<Part>,
    val samples: List<Sample>,
) {
    val label: String get() = "$year Day %02d".format(day) + (name?.let { " · $it" } ?: "")

    fun part(number: Int): Part? = parts.firstOrNull { it.number == number }

    /** Entry point for running a single day from the IDE: `[run|test|bench] [options]`, default `run`. */
    fun main(args: Array<String>) = Cli.runForPuzzle(this, args.toList())
}

class Part(
    val number: Int,
    /** The accepted answer for the real input, or null while unknown. Compared via toString(). */
    val answer: Any?,
    val solve: (Input) -> Any?,
)

class Sample(
    /** File name inside `inputFiles/dayNN/`. */
    val file: String,
    /** Expected result per part number; parts without an expectation aren't checked on this sample. */
    val expected: Map<Int, Any>,
)

class PuzzleBuilder internal constructor() {
    private val parts = sortedMapOf<Int, Part>()
    private val samples = mutableListOf<Sample>()

    fun part1(
        answer: Any? = null,
        solve: (Input) -> Any?,
    ) = part(1, answer, solve)

    fun part2(
        answer: Any? = null,
        solve: (Input) -> Any?,
    ) = part(2, answer, solve)

    private fun part(
        number: Int,
        answer: Any?,
        solve: (Input) -> Any?,
    ) {
        require(number !in parts) { "part$number declared twice" }
        parts[number] = Part(number, answer, solve)
    }

    fun sample(
        file: String = "sample",
        part1: Any? = null,
        part2: Any? = null,
    ) {
        val expected = buildMap<Int, Any> {
            part1?.let { put(1, it) }
            part2?.let { put(2, it) }
        }
        samples += Sample(file, expected)
    }

    internal fun build(
        year: Int,
        day: Int,
        name: String?,
    ) = Puzzle(year, day, name, parts.values.toList(), samples.toList())
}

fun puzzle(
    year: Int,
    day: Int,
    name: String? = null,
    block: PuzzleBuilder.() -> Unit,
): Puzzle = PuzzleBuilder().apply(block).build(year, day, name)

/** What a single invocation of a part produced. */
sealed interface Outcome {
    data class Value(
        val value: Any?,
    ) : Outcome {
        val text: String get() = value.toString()
    }

    data object NotImplemented : Outcome

    /** The part exhausted the heap; its memory was released again (see [execute]). */
    data object OutOfMemory : Outcome

    data class TimedOut(
        val afterNanos: Long,
    ) : Outcome

    data class Failed(
        val error: Throwable,
    ) : Outcome
}

class Timed(
    val outcome: Outcome,
    val nanos: Long,
)

/** Set once a part ran out of memory: the GC churn around it can skew timings measured right after. */
@Volatile
var memoryExhausted = false
    private set

/**
 * Runs [part] once on a fresh [Input]; exceptions, errors and `TODO()` become outcomes, so one part can't
 * end the run. After an [OutOfMemoryError] the part's data is unreachable (its frames are gone), so a GC
 * gets the heap back and later parts run normally.
 */
fun execute(
    part: Part,
    text: String,
    isSample: Boolean,
    name: String,
): Timed {
    val input = Input(text, isSample, name)
    Debug.enter(if (isSample) "p${part.number} $name" else "p${part.number}", isSample)
    val start = System.nanoTime()
    val outcome =
        try {
            Outcome.Value(part.solve(input))
        } catch (e: NotImplementedError) {
            Outcome.NotImplemented
        } catch (_: OutOfMemoryError) {
            Outcome.OutOfMemory
        } catch (e: Throwable) {
            // also Errors: StackOverflowError, AssertionError, ExceptionInInitializerError, ...
            Outcome.Failed(e)
        }
    val nanos = System.nanoTime() - start
    Debug.exit()
    if (outcome == Outcome.OutOfMemory) {
        memoryExhausted = true
        System.gc()
    }
    return Timed(outcome, nanos)
}

/** Set once a part timed out: its thread can't be stopped and keeps using a core until the process exits. */
@Volatile
var abandonedPartRunning = false
    private set

/**
 * [execute] on its own thread, giving up after [timeoutNanos] (0 = no limit). The JVM can't kill a thread,
 * so a timed-out part is interrupted and left running as a daemon; the process exit ends it.
 */
fun executeWithTimeout(
    part: Part,
    text: String,
    isSample: Boolean,
    name: String,
    timeoutNanos: Long,
): Timed {
    if (timeoutNanos <= 0) return execute(part, text, isSample, name)
    var result: Timed? = null
    val worker =
        Thread({ result = execute(part, text, isSample, name) }, "part${part.number}").apply {
            isDaemon = true
            start()
        }
    worker.join(timeoutNanos / 1_000_000, (timeoutNanos % 1_000_000).toInt())
    if (worker.isAlive) {
        worker.interrupt()
        Debug.abandon(worker)
        abandonedPartRunning = true
        return Timed(Outcome.TimedOut(timeoutNanos), timeoutNanos)
    }
    // join() happens-before: the worker's write to result is visible here. Null only if the worker died
    // outside execute(), e.g. an OutOfMemoryError while storing the result.
    return result ?: Timed(Outcome.Failed(IllegalStateException("part thread died without a result")), 0)
}

/** Loads `dev.freunberger.aoc<year>.dayNN.DayNNKt.puzzle`, or null if that day has no puzzle. */
fun loadPuzzle(
    year: Int,
    day: Int,
): Puzzle? {
    val dd = "%02d".format(day)
    val cls =
        try {
            Class.forName("dev.freunberger.aoc$year.day$dd.Day${dd}Kt")
        } catch (_: ClassNotFoundException) {
            return null
        }
    val getter = cls.methods.firstOrNull { it.name == "getPuzzle" && it.parameterCount == 0 } ?: return null
    val puzzle = getter.invoke(null) as? Puzzle ?: return null
    check(puzzle.year == year && puzzle.day == day) {
        "${cls.name} declares puzzle(${puzzle.year}, ${puzzle.day}), expected ($year, $day)"
    }
    return puzzle
}

fun loadYear(year: Int): List<Puzzle> = (1..25).mapNotNull { loadPuzzle(year, it) }
