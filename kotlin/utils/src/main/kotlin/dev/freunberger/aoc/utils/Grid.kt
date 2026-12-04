package dev.freunberger.aoc.utils

typealias Grid = List<List<Char>>
typealias MutableGrid = MutableList<MutableList<Char>>

fun parseGrid(text: String): Grid = text.split("\n").filter { it.isNotEmpty() }.map { it.toList() }

fun findCharInGrid(
    grid: List<List<Char>>,
    char: Char,
): Vec2 {
    for ((rowIdx, row) in grid.withIndex()) {
        for ((colIdx, c) in row.withIndex()) {
            if (c == char) return Vec2(colIdx, rowIdx)
        }
    }
    error("Couldn't find char '$char' in grid")
}

fun Grid.toMutableGrid(): MutableGrid = this.map { it.toMutableList() }.toMutableList()

fun Grid.inGrid(pos: Vec2): Boolean {
    if (pos.row in this.indices) {
        if (pos.col in this[pos.row].indices) {
            return true
        }
    }
    return false
}

fun Grid.at(pos: Vec2): Char {
    if (!this.inGrid(pos)) error("pos $pos outside of grid")

    return this[pos.row][pos.col]
}

fun Grid.forEach(action: (Vec2, Char) -> Unit) {
    for ((rowIdx, row) in this.withIndex()) {
        for ((colIdx, c) in row.withIndex()) {
            action(Vec2(colIdx, rowIdx), c)
        }
    }
}

fun <R> Grid.map(action: (Vec2, Char) -> R): List<List<R>> {
    val newGrid = mutableListOf<List<R>>()
    for ((rowIdx, row) in this.withIndex()) {
        val newRow = mutableListOf<R>()
        for ((colIdx, c) in row.withIndex()) {
            newRow += action(Vec2(colIdx, rowIdx), c)
        }
        newGrid += newRow.toList()
    }
    return newGrid.toList()
}

fun plotVec2s(positions: Iterable<Vec2>) {
    val cols = positions.maxOf { it.col } + 1
    val rows = positions.maxOf { it.row } + 1
    val grid = List(rows) { MutableList(cols) { '.' } }
    for (position in positions) {
        grid[position.row][position.col] = 'X'
    }
    println(grid.joinToString("\n") { it.joinToString("") })
}

fun <T> transposeMatrix(matrix: List<List<T>>): List<List<T>> {
    if (matrix.isEmpty() || matrix[0].isEmpty()) {
        return emptyList()
    }

    val numRows = matrix.size
    val numCols = matrix[0].size

    return (0 until numCols).map { colIndex ->
        (0 until numRows).map { rowIndex ->
            matrix[rowIndex][colIndex]
        }
    }
}
