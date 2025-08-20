package dev.bakuplayz.spigotstore.persistence.sql.core

import dev.bakuplayz.spigotstore.common.DatabaseConfig
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry
import dev.bakuplayz.spigotstore.persistence.sql.impl.providers.MySQLProvider
import dev.bakuplayz.spigotstore.persistence.sql.impl.providers.PostgresProvider
import dev.bakuplayz.spigotstore.persistence.sql.api.QueryProvider
import dev.bakuplayz.spigotstore.persistence.sql.impl.providers.SQLiteProvider
import dev.bakuplayz.spigotstore.registries.entity.impl.EntityMapperRegistry
import dev.bakuplayz.spigotstore.task.impl.TaskScheduler

class ProviderSelector(
    private val databaseConfig: DatabaseConfig,
    private val connectionManager: ConnectionManager,
    private val jsonRegistry: JsonMapperRegistry,
    private val entityRegistry: EntityMapperRegistry,
    private val taskScheduler: TaskScheduler
) {

    /**
     * Creates a QueryProvider using the provided options.
     *
     * @param options configuration options
     *
     * @return the appropriate QueryProvider
     */
    fun select(options: DatabaseOptions): QueryProvider {
        if (options.dialect !in databaseConfig.allowedDialects) {
            throw IllegalArgumentException("Dialect ${options.dialect} is disabled by configuration.")
        }

        return when (options.dialect) {
            DatabaseDialect.MARIADB, DatabaseDialect.MYSQL ->
                MySQLProvider(taskScheduler, connectionManager, jsonRegistry, entityRegistry, options)

            DatabaseDialect.POSTGRESQL ->
                PostgresProvider(taskScheduler, connectionManager, jsonRegistry, entityRegistry, options)

            DatabaseDialect.SQLITE ->
                SQLiteProvider(taskScheduler, connectionManager, jsonRegistry, entityRegistry, options)
        }
    }

}