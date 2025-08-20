package dev.bakuplayz.spigotstore.persistence.sql.impl.queries

import dev.bakuplayz.spigotstore.persistence.common.BackupQueryStore
import dev.bakuplayz.spigotstore.persistence.sql.api.SQLFormatter
import dev.bakuplayz.spigotstore.persistence.sql.core.DatabaseOptions
import dev.bakuplayz.spigotstore.persistence.sql.core.QueryScheduler
import dev.bakuplayz.spigotstore.registries.entity.impl.EntityMapperRegistry
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry

data class QueryContext(
    val backupStore: BackupQueryStore,
    val queryScheduler: QueryScheduler,
    val jsonRegistry: JsonMapperRegistry,
    val entityRegistry: EntityMapperRegistry,
    val formatter: SQLFormatter,
    val options: DatabaseOptions,
)
