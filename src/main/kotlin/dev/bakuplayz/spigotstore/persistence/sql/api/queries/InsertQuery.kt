package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import dev.bakuplayz.spigotstore.persistence.common.QueryType
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL insert query, where the type
 * T is the type to insert.
 *
 * @param <T> the type to update according to.
 */
abstract class InsertQuery<T>(
    clazz: Class<T>,
    context: QueryContext
) : BaseQuery<T>(clazz, context) {

    /**
     * Queues the query into the execution queue, and will be executed
     * once a database worker is available.
     *
     * @return the future response, true iff successful otherwise false.
     */
    fun queue(): CompletableFuture<Boolean> {
        return super.baseQueue(QueryType.INSERT)
    }


    override fun where(condition: Condition): InsertQuery<T> {
        super.where(condition)
        return this
    }


    open fun values(instance: T): InsertQuery<T> {
        val columnNames = StringJoiner(", ")
        val placeholders = StringJoiner(", ")

        val columnDefs = mapper.getColumnDefinitions()
        val values = mapper.getValues(instance)
        val columns = mapper.getColumns()

        for (i in columns.indices) {
            val value = values[i]
            val column = columns[i]
            columnNames.add(column)
            parameters.add(value)
            placeholders.add(context.formatter.formatPlaceholder(column, columnDefs))
        }

        query.append("(").append(columnNames).append(") VALUES (").append(placeholders).append(")")
        return this
    }

}