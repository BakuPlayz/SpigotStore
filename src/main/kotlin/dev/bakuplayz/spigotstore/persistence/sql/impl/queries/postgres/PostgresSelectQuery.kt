package dev.bakuplayz.spigotstore.persistence.sql.impl.queries.postgres

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.SelectQuery
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import java.util.*

open class PostgresSelectQuery<T>(
    table: String,
    clazz: Class<T>,
    context: QueryContext
) : SelectQuery<T>(table, clazz, context) {

    override fun limit(count: Int): SelectQuery<T> {
        query.append(" LIMIT ?")
        parameters.add(count)
        return this
    }


    override fun limit(start: Int, count: Int): SelectQuery<T> {
        query.append(" OFFSET ? LIMIT ?")
        parameters.add(start)
        parameters.add(start + count)
        return this
    }

    override fun whereJSON(
        column: String,
        operator: String,
        vararg values: Any
    ): PostgresSelectQuery<T> {
        values(context.jsonRegistry, *values)

        query.append(" WHERE ")

        if (values.size == 1) {
            query.append(column).append(" = ?::jsonb")
        } else {
            query.append(column)
            when (operator) {
                "=" -> {
                    query.append("IN (")
                        .append(repeatPlaceholders(values.size))
                        .append(")")
                }

                "!=" -> {
                    query.append("NOT IN (")
                        .append(repeatPlaceholders(values.size))
                        .append(")")
                }

                else -> {
                    throw UnsupportedOperationException("Operator not supported for multiple values in Postgres: $operator")
                }
            }
        }

        return this
    }

    override fun repeatPlaceholders(count: Int): String {
        val joiner = StringJoiner(", ")
        for (i in 0 until count) {
            joiner.add("?::jsonb")
        }
        return joiner.toString()
    }

}