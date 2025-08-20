package dev.bakuplayz.spigotstore.common

import dev.bakuplayz.spigotstore.common.log.LogConfig
import dev.bakuplayz.spigotstore.persistence.sql.core.DatabaseDialect

open class DatabaseConfig private constructor(
    val allowedDialects: List<DatabaseDialect>
) {

    class Builder {

        private var allowedDialects: List<DatabaseDialect> = DatabaseDialect.entries.toList()

        fun allowedDialects(vararg dialects: DatabaseDialect) = apply {
            allowedDialects = dialects.toList()
        }

        fun disallowedDialects(vararg disallowed: DatabaseDialect) = apply {
            allowedDialects = DatabaseDialect.entries.filterNot { it in disallowed }
        }

        fun build(): DatabaseConfig {
            return DatabaseConfig(allowedDialects)
        }

    }

    companion object {

        @JvmStatic
        fun builder(): Builder = Builder()

    }


}
