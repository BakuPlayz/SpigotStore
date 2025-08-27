package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.api.column.Column
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import org.jetbrains.annotations.NotNull
import java.sql.SQLException
import java.util.concurrent.CompletableFuture

/**
 * A query builder for performing COUNT queries on a SQL table.
 *
 * @param T the type of the result entity (unused here but maintained for consistency with BaseQuery)
 * @param table the name of the table to query
 * @param clazz the class of the entity type
 * @param context the query context providing scheduler and dialect info
 */
class CountQuery<T, TABLE : Table<T, TABLE>>(
    val table: TABLE,
    clazz: Class<T>,
    context: QueryContext
) : BaseQuery<T>(clazz, context) {

    /**
     * Counts all rows in the table.
     *
     * Example SQL: `SELECT COUNT(1) FROM table_name`
     */
    fun all(): CountQuery<T, TABLE> {
        query.append("SELECT COUNT(1) FROM ${table.getName()}")
        return this
    }

    /**
     * Counts all non-null values in the specified column.
     *
     * Example SQL: `SELECT COUNT(column_name) FROM table_name`
     *
     * @param column the column to count values for
     */
    fun column(@NotNull column: Column<*, TABLE>): CountQuery<T, TABLE> {
        query.append("SELECT COUNT(${column.name}) FROM ${table.getName()}")
        return this
    }

    /**
     * Counts the number of distinct values in the specified column.
     *
     * Example SQL: `SELECT COUNT(DISTINCT column_name) FROM table_name`
     *
     * @param column the column to count distinct values for
     */
    fun distinct(@NotNull column: Column<*, TABLE>): CountQuery<T, TABLE> {
        query.append("SELECT COUNT(DISTINCT ${column.name}) FROM ${table.getName()}")
        return this
    }

    /**
     * Appends a WHERE clause to the COUNT query.
     *
     * @param condition the condition to apply
     * @return the current CountQuery instance for chaining
     */
    override fun where(@NotNull condition: Condition): CountQuery<T, TABLE> {
        super.where(condition)
        return this
    }

    /**
     * Asynchronously executes the COUNT query using the query scheduler.
     *
     * @return a CompletableFuture containing the result count,
     *         or `null` if no result was returned,
     *         or `-1` if an exception occurred
     */
    fun queue(): CompletableFuture<Int?> {
        val completable = CompletableFuture<Int?>()

        context.queryScheduler.queue { connection ->
            try {
                val query = build()

                Log.debug("(${context.options.dialect.dialectName}) $query")

                connection.prepareStatement(query).use { statement ->
                    setParameters(parameters, statement)
                    statement.executeQuery().use { rs ->
                        val result = if (rs.next()) rs.getInt(1) else null
                        completable.complete(result)
                    }
                }
            } catch (e: SQLException) {
                Log.debug("Could not perform SQL count query, something went wrong.", e)
                completable.complete(-1)
            }
        }

        return completable
    }

}
