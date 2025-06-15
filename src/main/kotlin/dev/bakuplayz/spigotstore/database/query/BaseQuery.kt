package dev.bakuplayz.spigotstore.database.query

import dev.bakuplayz.spigotstore.database.QueryScheduler
import java.sql.SQLException
import java.util.concurrent.CompletableFuture

/**
 * A class representing the base for a typed SQL query.
 */
abstract class BaseQuery {

    protected val query: StringBuilder = StringBuilder()

    protected val parameters: MutableList<Any> = ArrayList()


    /**
     * Builds the query.
     *
     * @return the resulting query.
     */
    protected fun build(): String {
        return query.append(";").toString()
    }


    /**
     * Queues the query into the execution queue, and will be executed
     * once a database worker is available.
     *
     * @param scheduler the scheduler to handle the scheduling of this task.
     *
     * @return the future response, true iff successful otherwise false.
     */
    protected fun baseQueue(scheduler: QueryScheduler): CompletableFuture<Boolean> {
        val future = CompletableFuture<Boolean>()

        scheduler.queue { connection ->
            // Note: Ignoring the following security error due to it already using (?) whenever
            // permuting the query. So there is no injectable queries being created.
            // noinspection SqlSourceToSinkFlow
            try {
                connection.prepareStatement(build()).use { statement ->
                    for (i in parameters.indices) {
                        statement.setObject(i + 1, parameters[i])
                    }
                    statement.executeUpdate()
                    future.complete(true)
                }
            } catch (e: SQLException) {
                //Log.debug("Could not perform SQL update query, something went wrong.", e)
                future.complete(false)
            }
        }

        return future
    }


    /**
     * Adds a where clause into the query, just a wrapper for "WHERE" to keep the
     * type safety when performing SQL queries.
     *
     * @param column   the column to look at when comparing with the value.
     * @param operator the operator that is used, e.g. "=".
     * @param value    the value to compare and look for.
     *
     * @return the query instance.
     */
    protected open fun where(column: String, operator: String, value: Any): BaseQuery {
        query.append(" WHERE ").append(column).append(" ").append(operator).append(" ?")
        parameters.add(value)
        return this
    }

}