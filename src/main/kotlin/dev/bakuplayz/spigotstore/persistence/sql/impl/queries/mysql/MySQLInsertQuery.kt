package dev.bakuplayz.spigotstore.persistence.sql.impl.queries.mysql

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.InsertQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext

class MySQLInsertQuery<T>(
    table: String,
    clazz: Class<T>,
    ifNotExist: Boolean,
    context: QueryContext,
) : InsertQuery<T>(clazz, context) {

    init {
        query.append("INSERT").append(if (ifNotExist) " IGNORE " else " ").append("INTO ").append(table)
    }

}