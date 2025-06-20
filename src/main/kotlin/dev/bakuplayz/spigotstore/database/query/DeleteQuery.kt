package dev.bakuplayz.spigotstore.database.query

import dev.bakuplayz.spigotstore.database.QueryScheduler
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL delete query.
 */
class DeleteQuery(table: String) : BaseQuery() {

    init {
        query.append("DELETE FROM ").append(table)
    }


    /**
     * Adds a WHERE clause with a default condition `1=1`, which matches all records.
     *
     * @return the query instance.
     */
    fun matchAll(): DeleteQuery {
        return where("1", "=", "1")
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
    public override fun where(column: String, operator: String, value: Any): DeleteQuery {
        super.where(column, operator, column)
        return this
    }

}