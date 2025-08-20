package dev.bakuplayz.spigotstore.task.api

fun interface CleanupTask : Task {

    override fun shouldRunOnCleanup() = true

}