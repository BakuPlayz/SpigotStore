package dev.bakuplayz.spigotstore.database.query.mysql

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
            if (operator == "=") {
                query.append("JSON_CONTAINS(JSON_EXTRACT(data, '$.").append(column).append("'), ?)")
            } else {
                query.append("JSON_UNQUOTE(JSON_EXTRACT(data, '$.").append(column).append("')) ")
                    .append(operator).append(" ?")
            }
        } else {
            when (operator) {
                "=" -> {
                    for (i in values.indices) {
                        if (i > 0) query.append(" OR ")
                        query.append("JSON_CONTAINS(JSON_EXTRACT(data, '$.")
                            .append(column).append("'), ?)")
                    }
                }

                "!=" -> {
                    query.append("JSON_UNQUOTE(JSON_EXTRACT(data, '$.")
                        .append(column).append("')) NOT IN (")
                        .append(repeatPlaceholders(values.size)).append(")")
                }

                else -> {
                    query.append("JSON_UNQUOTE(JSON_EXTRACT(data, '$.")
                        .append(column).append("')) IN (")
                        .append(repeatPlaceholders(values.size)).append(")")
                }
            }
        }

        return this
    }

}