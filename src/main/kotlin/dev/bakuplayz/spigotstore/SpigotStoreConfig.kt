package dev.bakuplayz.spigotstore

import dev.bakuplayz.spigotstore.common.DatabaseConfig
import dev.bakuplayz.spigotstore.common.log.LogConfig

open class SpigotStoreConfig private constructor(
    val logConfig: LogConfig,
    val databaseConfig: DatabaseConfig
) {

    companion object {

        @JvmStatic
        fun of(
            logConfig: LogConfig,
            databaseConfig: DatabaseConfig
        ): SpigotStoreConfig {
            return SpigotStoreConfig(logConfig, databaseConfig)
        }

    }

}
