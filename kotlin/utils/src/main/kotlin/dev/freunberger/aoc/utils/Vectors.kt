package dev.freunberger.aoc.utils

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

fun toRadians(degrees: Double): Double = degrees * PI / 180.0

data class Vec2(
    val col: Int,
    val row: Int,
) {
    companion object {
        val ZERO = Vec2(0, 0)
        val LEFT = Vec2(-1, 0)
        val RIGHT = Vec2(1, 0)
        val UP = Vec2(0, -1)
        val DOWN = Vec2(0, 1)
        val UP_LEFT = Vec2(-1, -1)
        val UP_RIGHT = Vec2(1, -1)
        val DOWN_LEFT = Vec2(-1, 1)
        val DOWN_RIGHT = Vec2(1, 1)

        fun xy(
            x: Int,
            y: Int,
        ): Vec2 = Vec2(x, y)
    }

    val x = col
    val y = row

    operator fun plus(v: Vec2): Vec2 = Vec2(this.col + v.col, this.row + v.row)

    operator fun minus(v: Vec2): Vec2 = Vec2(this.col - v.col, this.row - v.row)

    operator fun times(scale: Int): Vec2 = Vec2(this.col * scale, this.row * scale)

    operator fun times(vec: Vec2): Vec2 = Vec2(this.col * vec.col, this.row * vec.row)

    fun rotate(degrees: Double): Vec2 {
        val radians = toRadians(degrees)
        return Vec2(
            row = (sin(radians) * col + cos(radians) * row).roundToInt(),
            col = (cos(radians) * col - sin(radians) * row).roundToInt(),
        )
    }

    fun turnRight(): Vec2 = this.rotate(90.0)

    fun turnLeft(): Vec2 = this.rotate(-90.0)

    fun turnAround(): Vec2 = this.rotate(180.0)

    fun manhattan(v: Vec2): Long {
        val d = this - v
        return abs(d.x) + abs(d.y).toLong()
    }
}

data class Vec3(
    val x: Long,
    val y: Long,
    val z: Long,
) {
    companion object {
        val ZERO = Vec3(0, 0, 0)
    }

    operator fun plus(v: Vec3): Vec3 = Vec3(this.x + v.x, this.y + v.y, this.z + v.z)

    operator fun minus(v: Vec3): Vec3 = Vec3(this.x - v.x, this.y - v.y, this.z - v.z)

    operator fun times(scale: Int): Vec3 = Vec3(this.x * scale, this.y * scale, this.z * scale)

    operator fun times(vec: Vec3): Vec3 = Vec3(this.x * vec.x, this.y * vec.y, this.z * vec.z)

    fun manhattan(v: Vec3): Long {
        val d = this - v
        return abs(d.x) + abs(d.y) + abs(d.z)
    }

    fun euclidean(v: Vec3): Double {
        val d = this - v
        return sqrt((d.x * d.x + d.y * d.y + d.z * d.z).toDouble())
    }
}

data class LVec2(
    val col: Long,
    val row: Long,
) {
    companion object {
        val LEFT = LVec2(-1, 0)
        val RIGHT = LVec2(1, 0)
        val UP = LVec2(0, -1)
        val DOWN = LVec2(0, 1)
        val UP_LEFT = LVec2(-1, -1)
        val UP_RIGHT = LVec2(1, -1)
        val DOWN_LEFT = LVec2(-1, 1)
        val DOWN_RIGHT = LVec2(1, 1)
    }

    val x = col
    val y = row

    operator fun plus(v: LVec2): LVec2 = LVec2(this.col + v.col, this.row + v.row)

    operator fun minus(v: LVec2): LVec2 = LVec2(this.col - v.col, this.row - v.row)

    operator fun times(scale: Long): LVec2 = LVec2(this.col * scale, this.row * scale)

    fun rotate(degrees: Double): LVec2 {
        val radians = toRadians(degrees)
        return LVec2(
            row = (sin(radians) * col + cos(radians) * row).roundToLong(),
            col = (cos(radians) * col - sin(radians) * row).roundToLong(),
        )
    }

    fun turnRight(): LVec2 = this.rotate(90.0)

    fun turnLeft(): LVec2 = this.rotate(-90.0)

    fun turnAround(): LVec2 = this.rotate(180.0)
}
