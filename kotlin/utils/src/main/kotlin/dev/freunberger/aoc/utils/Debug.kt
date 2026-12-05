package dev.freunberger.aoc.utils

import java.util.concurrent.ConcurrentHashMap

/**
 * Debug output for solutions, free when it's off:
 *
 * ```
 * debug { "visiting $pos, queue=${queue.size}" }
 * debugSample { grid.render() }   // only while running on a sample file
 * ```
 *
 * On in `run` (`--no-debug` turns it off), off in `test` (`--debug` turns it on), always off in `bench`.
 * Goes to stderr, dimmed and tagged with the part. Unlike `println`, a call costs nothing when off: the
 * lambda is inlined and only runs behind [Debug.enabled], a `static final` the JIT folds to a constant,
 * so after warmup the whole call site, string building included, is gone from the compiled code.
 */
object Debug {
    internal const val PROPERTY = "aoc.debug"

    /**
     * Read once when this class initialises, which is the first `debug {}` that runs. The CLI sets the
     * property before any part runs (see [configureDebug]), so it never changes afterwards.
     */
    @JvmField
    val enabled: Boolean = System.getProperty(PROPERTY) == "true"

    private class Context(
        val tag: String,
        val isSample: Boolean,
    )

    private val context = ThreadLocal<Context?>()

    /** Threads of parts that timed out: they keep running, but their debug output must not leak into later output. */
    private val abandoned: MutableSet<Thread> = ConcurrentHashMap.newKeySet()

    @PublishedApi
    internal fun onSample(): Boolean = context.get()?.isSample == true

    @PublishedApi
    internal fun print(message: Any?) {
        if (Thread.currentThread() in abandoned) return
        val tag = context.get()?.tag?.let { "[$it] " } ?: ""
        System.err.println(dim("$tag$message"))
    }

    /** Called around a part, outside its timing; a no-op when debug output is off. */
    internal fun enter(
        tag: String,
        isSample: Boolean,
    ) {
        if (enabled) context.set(Context(tag, isSample))
    }

    internal fun exit() {
        if (enabled) context.remove()
    }

    internal fun abandon(thread: Thread) {
        abandoned += thread
    }
}

/** Prints [message] (stderr, dimmed) when debug output is on; see [Debug]. */
inline fun debug(message: () -> Any?) {
    if (Debug.enabled) Debug.print(message())
}

/** Like [debug], but only while the part runs on a sample file: real inputs are usually far too big to dump. */
inline fun debugSample(message: () -> Any?) {
    if (Debug.enabled && Debug.onSample()) Debug.print(message())
}

/**
 * Sets whether [debug] prints, for the rest of this JVM. Must run before any part does: it lives outside
 * [Debug] on purpose, since touching [Debug] would initialise it and fix [Debug.enabled] too early.
 */
internal fun configureDebug(on: Boolean) {
    System.setProperty(Debug.PROPERTY, on.toString())
    if (Debug.enabled != on) {
        System.err.println("Note: debug output was already fixed to ${Debug.enabled} in this JVM; ignoring the new setting.")
    }
}
