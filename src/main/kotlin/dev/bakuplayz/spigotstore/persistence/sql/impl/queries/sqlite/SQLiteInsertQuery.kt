package dev.bakuplayz.spigotstore.persistence.sql.impl.queries.sqlite

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.InsertQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext

class SQLiteInsertQuery<T>(
    table: String,
    clazz: Class<T>,
    ifNotExist: Boolean,
    context: QueryContext,
) : InsertQuery<T>(clazz, context) {

    init {
        query.append("INSERT").append(if (ifNotExist) " OR IGNORE " else " ").append("INTO ").append(table)
    }

}