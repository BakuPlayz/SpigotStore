package dev.bakuplayz.spigotstore.database.query.sqlite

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
                    throw RuntimeException(String.format("Could not handle the operator '%s'.", operator))
                }
            }
        }

        return this
    }

}