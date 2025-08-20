package dev.bakuplayz.spigotstore.task.api

fun interface Task {

    fun shouldRunOnCleanup() = false

    fun run()

}