package dev.bakuplayz.spigotstore.database.query.postgres

import com.fasterxml.jackson.databind.ObjectMapper
import dev.bakuplayz.spigotstore.database.query.SelectQuery

class SelectQuery<T>(private var jsonMapper: ObjectMapper, table: String, clazz: Class<T>) :
    SelectQuery<T>(table, clazz) {

    override fun whereJSON(
        column: String,
        operator: String,
        vararg values: Any
    ): SelectQuery<T> {
        values(jsonMapper, values)

        query.append(" WHERE ")

        if (values.size == 1) {
            query.append("(data->'").append(column).append("')::text ")
                .append(operator).append(" ?")
        } else {
            query.append("(data->'").append(column).append("')::text ")
            when (operator) {
                "=" -> {
                    query.append("IN (")
                        .append(repeatPlaceholders(values.size)).append(")")
                }

                "!=" -> {
                    query.append("NOT IN (")
                        .append(repeatPlaceholders(values.size)).append(")")
                }

                else -> {
                    throw UnsupportedOperationException("Operator not supported for multiple values in Postgres: $operator")
                }
            }
        }

        return this
    }

}