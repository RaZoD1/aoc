package dev.freunberger.aoc.utils

fun calculateLCM(
    a: Long,
    b: Long,
): Long {
    if (a == 0L || b == 0L) {
        throw IllegalArgumentException("LCM is not defined for zero.")
    }

    return (a / gcd(a, b)) * b
}

// Helper function to calculate GCD using the Euclidean algorithm
fun gcd(
    a: Long,
    b: Long,
): Long {
    var x = a
    var y = b

    while (y != 0L) {
        val temp = y
        y = x % y
        x = temp
    }

    return x
}
