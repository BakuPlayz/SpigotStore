package dev.bakuplayz.spigotstore.task.model

fun interface Task {

    fun shouldRunOnCleanup() = false

    fun run()

}