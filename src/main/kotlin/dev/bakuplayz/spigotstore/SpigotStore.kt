package dev.bakuplayz.spigotstore

import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.persistence.sql.core.ConnectionManager
import dev.bakuplayz.spigotstore.persistence.sql.core.ProviderSelector
import dev.bakuplayz.spigotstore.registries.entity.impl.EntityMapperRegistry
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry
import dev.bakuplayz.spigotstore.task.impl.TaskScheduler
import org.bukkit.plugin.Plugin

class SpigotStore(plugin: Plugin, config: SpigotStoreConfig) {

    var jsonRegistry: JsonMapperRegistry
        private set

    var entityRegistry: EntityMapperRegistry
        private set

    var taskScheduler: TaskScheduler
        private set

    var providerSelector: ProviderSelector
        private set

    private var connectionManager: ConnectionManager

    init {
        Instance.attach(this)
        UsingPlugin.attach(plugin)
        Log.init(config.logConfig)

        this.taskScheduler = TaskScheduler()
        this.jsonRegistry = JsonMapperRegistry()
        this.entityRegistry = EntityMapperRegistry()
        this.connectionManager = ConnectionManager()
        this.providerSelector = ProviderSelector(
            config.databaseConfig,
            connectionManager,
            jsonRegistry,
            entityRegistry,
            taskScheduler
        )
    }

    fun shutdown() {
        taskScheduler.shutdown()
        connectionManager.shutdown()

        UsingPlugin.detach()
        Instance.detach()
    }

    internal object Instance {

        private var instance: SpigotStore? = null

        @JvmSynthetic
        fun attach(store: SpigotStore) {
            check(instance == null) { "SpigotStore instance already attached!" }
            instance = store
        }

        @JvmSynthetic
        fun detach() {
            instance = null
        }

        @JvmSynthetic
        fun require(): SpigotStore =
            instance ?: error("SpigotStore instance is not attached.")

    }

    internal object UsingPlugin {

        private var plugin: Plugin? = null

        @JvmSynthetic
        fun attach(plugin: Plugin) {
            check(this.plugin == null) { "Plugin already attached to UsingPlugin!" }
            this.plugin = plugin
        }

        @JvmSynthetic
        fun detach() {
            this.plugin = null
        }

        @JvmSynthetic
        fun require(): Plugin =
            plugin ?: error("UsingPlugin has not been attached. Call attach(plugin) first.")
    }

}