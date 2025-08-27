package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import dev.bakuplayz.spigotstore.persistence.common.QueryType
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL update query, where the type
 * T is the type to update.
 *
 * @param <T> the type to update according to.
 */
open class UpdateQuery<T>(
    table: String,
    clazz: Class<T>,
    context: QueryContext
) : BaseQuery<T>(clazz, context) {

    init {
        query.append("UPDATE ").append(table).append(" SET ")
    }


    /**
     * Queues the query into the execution queue, and will be executed
     * once a database worker is available.
     *
     * @return the future response, true iff successful otherwise false.
     */
    fun queue(): CompletableFuture<Boolean> {
        return super.baseQueue(QueryType.UPDATE)
    }


    /**
     * {@inheritDoc}
     */
    override fun where(condition: Condition): UpdateQuery<T> {
        super.where(condition)
        return this
    }


    /**
     * Sets the provided column to the provided value. Observe that calling
     * this multiple times causes unexpected behaviour, as only one set can
     * be in a query at once.
     *
     *
     * Equivalent to doing the following query:
     * "UPDATE (table) SET (column) = (value)".
     *
     * @param column the column to update the value at.
     * @param value  the value to change to.
     *
     * @return the current query instance (this).
     */
    fun set(column: String, value: Any): UpdateQuery<T> {
        query.append(column).append(" = ").append(
            context.formatter.formatPlaceholder(column, mapper.getColumnDefinitions())
        )
        parameters.add(value)
        return this
    }


    /**
     * Sets all columns to the values from the provided instance,
     * i.e. resetting all the values to the provided instance values.
     *
     *
     * Equivalent to doing the following query:
     * "UPDATE (table) SET (column) = (value), (column2) = (value2), ..."
     *
     * @param instance the instance whose filed values will be used for the update.
     *
     * @return the current query instance (this).
     */
    open fun setAll(instance: T): UpdateQuery<T> {
        val entries = StringJoiner(", ")
        val columns = mapper.getColumns()
        val values = context.formatter.formatValues(mapper.getValues(instance))

        for (i in columns.indices) {
            val placeholder = context.formatter.formatPlaceholder(columns[i], mapper.getColumnDefinitions())
            entries.add("${columns[i]} = $placeholder")
            parameters.add(values[i])
        }

        query.append(entries)
        return this
    }

}