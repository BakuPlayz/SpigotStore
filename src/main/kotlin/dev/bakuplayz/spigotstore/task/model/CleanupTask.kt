package dev.bakuplayz.spigotstore.task.model

interface CleanupTask : Task {

    override fun shouldRunOnCleanup() = true

}