package day03

import Grid
import Vec2
import forEach
import getInput
import parseGrid
import runLevels

const val TREE = '#'
const val GROUND = '.'

fun Grid.findAll(search: Char): Set<Vec2> {
    val found = mutableSetOf<Vec2>()
    this.forEach { vec2, ch -> if (ch == search) found.add(vec2) }
    return found
}

fun Grid.dim(): Vec2 = Vec2(row = this.size, col = this.first().size)

fun countSquares(trees: Set<Vec2>): Int {
    val treeX = trees.groupBy { it.x }.mapValues { list -> list.value.map { it.y }.toSet() }
    val treeY = trees.groupBy { it.y }.mapValues { list -> list.value.map { it.x }.toSet() }

    var squareCount = 0

    for (treeTopLeft in trees) {
        val treesInRow = treeY[treeTopLeft.y]?.filter { it > treeTopLeft.x } ?: continue
        val treesInCol = treeX[treeTopLeft.x]?.filter { it > treeTopLeft.y } ?: continue

        for (treeTopRight in treesInRow) {
            val squareSize = treeTopRight - treeTopLeft.x
            val bottomTrees =
                listOf(
                    Vec2.xy(
                        treeTopLeft.x,
                        treeTopLeft.y + squareSize,
                    ),
                    Vec2.xy(
                        treeTopLeft.x + squareSize,
                        treeTopLeft.y + squareSize,
                    ),
                )
            if (bottomTrees.all { trees.contains(it) }) {
                squareCount++
                // println("Found square: $treeTopLeft x $treeTopRight")
            }
        }
    }
    return squareCount
}

fun countSquaresWithRotation(trees: Set<Vec2>): Int {
    val treeY = trees.groupBy { it.y }.mapValues { list -> list.value.toSet() }

    var squareCount = countSquares(trees)

    for (topTree in trees) {
        // the top tree of a rotated square is guaranteed to have a tree in the 4th quadrant/bottom-right
        val q4Trees =
            treeY
                .filter { it.key > topTree.y }
                .values
                .flatten()
                .filter { it.x > topTree.x }

        for (nextTree in q4Trees) {
            val delta = nextTree - topTree
            val restOfTrees =
                listOf(topTree + delta.turnRight(), nextTree + delta.turnRight())
            if (restOfTrees.all { trees.contains(it) }) {
                squareCount++
                // println("Found square: $topTree x $nextTree x $restOfTrees")
            }
        }
    }
    return squareCount
}

fun solveLevel1(grid: Grid): Long {
    val (cols, rows) = grid.dim()
    val allTrees = grid.findAll(TREE)

    return countSquares(allTrees).toLong()
}

fun solveLevel2(grid: Grid): Long {
    val allTrees = grid.findAll(TREE)

    return countSquaresWithRotation(allTrees).toLong()
}

const val DAY = 3
const val USE_SAMPLE = false

fun main() {
    val text = getInput(DAY, USE_SAMPLE)
    val lines = text.lines().filter { it.isNotBlank() }.joinToString("\n")

    val grid = parseGrid(lines)

    runLevels(DAY, { solveLevel1(grid) }, { solveLevel2(grid) })
}
