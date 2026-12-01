import kotlin.io.path.Path
import kotlin.io.path.readText

fun getInput(
    day: Int,
    sample: Boolean = false,
    alternateFileName: String? = null,
): String {
    val dayString = if (day < 10) "0$day" else "$day"
    val filename = if (sample) "sample" else alternateFileName ?: "input"

    return Path("./inputFiles/day$dayString/$filename").readText().replace("\r", "")
}

/** Known answers for [day] from inputFiles/day00/solutions (line N = "part1,part2" for day N). */
fun getSolution(day: Int): Pair<Long?, Long?> {
    val line = getInput(0, alternateFileName = "solutions").split("\n").getOrElse(day) { "" }
    val answers = line.split(",").map { it.toLongOrNull() }
    return Pair(answers.getOrNull(0), answers.getOrNull(1))
}
