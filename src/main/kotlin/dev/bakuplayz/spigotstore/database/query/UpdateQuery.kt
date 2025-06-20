package dev.bakuplayz.spigotstore.database.query

import dev.bakuplayz.spigotstore.database.QueryScheduler
import dev.bakuplayz.spigotstore.database.entity.EntityMapperRegistry
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL update query, where the type
 * T is the type to update.
 *
 * @param <T> the type to update according to.
 */
class UpdateQuery<T>(table: String, private var clazz: Class<T>) : BaseQuery() {

    init {
        query.append("UPDATE ").append(table).append(" SET ")

    }


    /**
     * Queues the query into the execution queue, and will be executed
     * once a database worker is available.
     *
     * @param scheduler the scheduler to handle the scheduling of this task.
     *
     * @return the future response, true iff successful otherwise false.
     */
    fun queue(scheduler: QueryScheduler): CompletableFuture<Boolean> {
        return super.baseQueue(scheduler)
    }


    /**
     * {@inheritDoc}
     */
    public override fun where(column: String, operator: String, value: Any): UpdateQuery<T> {
        super.where(column, operator, value)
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
        query.append(column).append(" = ").append(value)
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
    fun setAll(instance: T): UpdateQuery<T> {
        val entries = StringJoiner(", ")

        val mapper = EntityMapperRegistry.get(clazz)
        val values = mapper.getValues(instance)
        val columns = mapper.getColumns()

        for (i in columns.indices) {
            entries.add(columns[i] + " = " + values[i])
        }

        query.append(entries)
        return this
    }

}