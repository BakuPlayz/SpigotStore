package dev.bakuplayz.spigotstore.persistence.sql.impl.queries.sqlite

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.SelectQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext

class SQLiteSelectQuery<T>(
    table: String,
    clazz: Class<T>,
    context: QueryContext,
) : SelectQuery<T>(table, clazz, context) {

    override fun whereJSON(
        column: String,
        operator: String,
        vararg values: Any
    ): SQLiteSelectQuery<T> {
        values(context.jsonRegistry, *values)

        query.append(" WHERE ")

        val jsonExpression = "json_extract(data, '$.$column')"

        if (values.size == 1) {
            query.append(jsonExpression).append(" ").append(operator).append(" ?")
        } else {
            when (operator) {
                "=" -> {
                    query.append(jsonExpression).append(" IN (")
                        .append(repeatPlaceholders(values.size)).append(")")
                }

                "!=" -> {
                    query.append(jsonExpression).append(" NOT IN (")
                        .append(repeatPlaceholders(values.size)).append(")")
                }

                else -> {
                    throw RuntimeException("Could not handle the operator '$operator'.")
                }
            }
        }

        return this
    }

}