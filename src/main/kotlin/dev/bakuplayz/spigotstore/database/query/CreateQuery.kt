package dev.bakuplayz.spigotstore.database.query

import dev.bakuplayz.spigotstore.database.QueryScheduler
import dev.bakuplayz.spigotstore.database.entity.EntityMapper
import dev.bakuplayz.spigotstore.database.entity.EntityMapperRegistry
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL create query,
 * where the type T is the type to create.
 *
 * @param <T> the type to create according to.
 */
class CreateQuery<T>(table: String, clazz: Class<T>, ifNotExist: Boolean) : BaseQuery() {

    init {
        query.append("CREATE TABLE").append(if (ifNotExist) " IF NOT EXISTS " else " ").append(table)
        insertColumns(clazz)
    }


    /**
     * Inserts the columns and their types provided the clazz type.
     *
     * @param clazz the clazz to find the column-type mappings from.
     */
    private fun insertColumns(clazz: Class<T>) {
        val columnDefs = StringJoiner(", ")
        val mapper = EntityMapperRegistry.get(clazz)

        for ((key, value) in mapper.getColumnDefinitions().entries) {
            columnDefs.add("$key $value")
        }

        query.append(" (").append(columnDefs).append(")")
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

}