package dev.bakuplayz.spigotstore.persistence.sql.impl.queries.mysql

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.SelectQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.formatters.MySQLFormatter
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext

class MySQLSelectQuery<T>(
    table: String,
    clazz: Class<T>,
    context: QueryContext,
) : SelectQuery<T>(table, clazz, context) {

    override fun where(column: String, operator: String, value: Any): SelectQuery<T> {
        query.append(" WHERE ").append(column).append(" ").append(operator).append(" ")

        val formatter = context.formatter as MySQLFormatter

        query.append(formatter.formatPlaceholder(column, mapper.getColumnDefinitions()))
        if (formatter.isUuidValue(value)) {
            parameters.add(formatter.toUnhexParam(value))
        } else {
            parameters.add(value)
        }

        return this
    }

    override fun whereJSON(
        column: String,
        operator: String,
        vararg values: Any
    ): SelectQuery<T> {
        values(context.jsonRegistry, *values)

        query.append(" WHERE ")

        if (values.size == 1) {
            if (operator == "=") {
                query.append("JSON_CONTAINS(")
                    .append(column)
                    .append(", ?)")
            } else {
                query.append(column)
                    .append(" ")
                    .append(operator)
                    .append(" ?")
            }
        } else {
            when (operator) {
                "=" -> {
                    for (i in values.indices) {
                        if (i > 0) query.append(" OR ")
                        query.append("JSON_CONTAINS(")
                            .append(column)
                            .append(", ?)")
                    }
                }

                "!=" -> {
                    query.append(column)
                        .append(" NOT IN (")
                        .append(repeatPlaceholders(values.size))
                        .append(")")
                }

                else -> {
                    query.append(column)
                        .append(" IN (")
                        .append(repeatPlaceholders(values.size))
                        .append(")")
                }
            }
        }

        return this
    }

}