package dev.bakuplayz.spigotstore.persistence.json.api

import dev.bakuplayz.spigotstore.task.impl.TaskScheduler

data class PersistentJsonOptions @JvmOverloads constructor(
    var parentFolder: String = "",
    var saveInterval: Long = 30 * 1000 * 20L,
)
