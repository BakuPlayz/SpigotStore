package dev.bakuplayz.spigotstore.persistence.sql.impl.providers

import dev.bakuplayz.spigotstore.persistence.common.BackupQueryStore
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry
import dev.bakuplayz.spigotstore.persistence.sql.core.DatabaseOptions
import dev.bakuplayz.spigotstore.persistence.sql.api.*
import dev.bakuplayz.spigotstore.persistence.sql.api.queries.CountQuery
import dev.bakuplayz.spigotstore.persistence.sql.api.queries.CreateQuery
import dev.bakuplayz.spigotstore.persistence.sql.api.queries.DeleteQuery
import dev.bakuplayz.spigotstore.persistence.sql.api.queries.UpdateQuery
import dev.bakuplayz.spigotstore.persistence.sql.core.ConnectionManager
import dev.bakuplayz.spigotstore.persistence.sql.core.QueryScheduler
import dev.bakuplayz.spigotstore.persistence.sql.impl.formatters.MySQLFormatter
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import dev.bakuplayz.spigotstore.registries.entity.impl.EntityMapperRegistry
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.mysql.MySQLInsertQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.mysql.MySQLSelectQuery
import dev.bakuplayz.spigotstore.task.impl.TaskScheduler

class MySQLProvider(
    taskScheduler: TaskScheduler,
    connectionManager: ConnectionManager,
    jsonRegistry: JsonMapperRegistry,
    entityRegistry: EntityMapperRegistry,
    options: DatabaseOptions
) : QueryProvider {

    private var queryScheduler = QueryScheduler(connectionManager.createPool(options), taskScheduler)

    private var context = QueryContext(
        BackupQueryStore(options.computeInstanceId()),
        queryScheduler,
        jsonRegistry,
        entityRegistry,
        MySQLFormatter(),
        options
    )

    override fun <T, TABLE : Table<T, TABLE>> create(
        table: TABLE,
        clazz: Class<T>,
        ifNotExist: Boolean
    ): CreateQuery<T, TABLE> {
        return CreateQuery(table, clazz, ifNotExist, context)
    }

    override fun <T> insert(table: String, clazz: Class<T>, ifNotExist: Boolean): MySQLInsertQuery<T> {
        return MySQLInsertQuery(table, clazz, ifNotExist, context)
    }

    override fun <T> update(table: String, clazz: Class<T>): UpdateQuery<T> {
        return UpdateQuery(table, clazz, context)
    }

    override fun <T, TABLE : Table<T, TABLE>> count(table: TABLE, clazz: Class<T>): CountQuery<T, TABLE> {
        return CountQuery(table, clazz, context)
    }

    override fun <T, TABLE : Table<T, TABLE>> delete(table: TABLE, clazz: Class<T>): DeleteQuery<T, TABLE> {
        return DeleteQuery(table, clazz, context)
    }

    override fun <T> select(table: String, clazz: Class<T>): MySQLSelectQuery<T> {
        return MySQLSelectQuery(table, clazz, context)
    }

    override fun isConnected(): Boolean {
        return queryScheduler.canQuery();
    }

}