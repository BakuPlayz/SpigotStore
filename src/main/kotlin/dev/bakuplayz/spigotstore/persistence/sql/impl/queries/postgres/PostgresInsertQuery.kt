package dev.bakuplayz.spigotstore.persistence.sql.impl.queries.postgres

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.InsertQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext

class PostgresInsertQuery<T>(
    table: String,
    private val clazz: Class<T>,
    private val ifNotExist: Boolean,
    context: QueryContext,
) : InsertQuery<T>(clazz, context) {

    init {
        query.append("INSERT INTO ").append(table)
    }

    override fun values(instance: T): PostgresInsertQuery<T> {
        super.values(instance)

        if (ifNotExist) {
            val primaryKey = context.entityRegistry.get(context.options.dialect, clazz).getPrimaryKey()
            query.append(" ON CONFLICT (${primaryKey}) DO NOTHING")
        }

        return this
    }

}