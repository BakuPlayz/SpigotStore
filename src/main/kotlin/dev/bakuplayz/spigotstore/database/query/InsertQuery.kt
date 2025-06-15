package dev.bakuplayz.spigotstore.database.query

import dev.bakuplayz.spigotstore.database.QueryScheduler
import dev.bakuplayz.spigotstore.database.entity.EntityMapperRegistry
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL insert query, where the type
 * T is the type to insert.
 *
 * @param <T> the type to update according to.
 */
abstract class InsertQuery<T>(private var clazz: Class<T>) : BaseQuery() {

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
    override fun where(column: String, operator: String, value: Any): InsertQuery<T> {
        super.where(column, operator, value)
        return this
    }


    open fun values(instance: T): InsertQuery<T> {
        val columnNames = StringJoiner(", ")
        val placeholders = StringJoiner(", ")

        val mapper = EntityMapperRegistry.get(clazz)
        val values = mapper.getValues(instance)
        val columns = mapper.getColumns()

        for (i in columns.indices) {
            columnNames.add(columns[i])
            parameters.add(values[i])
            placeholders.add("?")
        }

        query.append("(").append(columnNames).append(") VALUES (").append(placeholders).append(")")
        return this
    }

}