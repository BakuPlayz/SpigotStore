package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import com.fasterxml.jackson.core.JsonProcessingException
import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry
import java.io.IOException
import java.sql.SQLException
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL select query, where the type
 * T is the type of the result of performing the query.
 *
 * @param <T> the resulting type, after querying.
 */
abstract class SelectQuery<T>(
    table: String,
    clazz: Class<T>,
    context: QueryContext
) : BaseQuery<T>(clazz, context) {

    init {
        query.append("SELECT * FROM ").append(table)
    }

    protected fun values(jsonRegistry: JsonMapperRegistry, vararg values: Any) {
        require(values.isNotEmpty()) { "At least one value must be provided for whereJSON." }

        val jsonStrings = values.map { value ->
            try {
                jsonRegistry.toJsonString(value)
            } catch (e: JsonProcessingException) {
                Log.debug("Failed to convert object instance to JSON.", e)
                throw IllegalArgumentException("Failed to serialize JSON parameter.", e)
            }
        }

        parameters.addAll(jsonStrings)
    }

    // TODO: Fix
    protected open fun repeatPlaceholders(count: Int): String {
        val joiner = StringJoiner(", ")
        for (i in 0 until count) {
            joiner.add("?")
        }
        return joiner.toString()
    }


    /**
     * Adds a WHERE clause that compares one or more values against a field within a JSON column,
     * adapting the query syntax depending on the underlying database protocol.
     *
     * @param column   the JSON key to extract from the data column.
     * @param operator the comparison operator, e.g. "=" or "!=".
     * @param values   the JSON-formatted value(s) to compare against.
     *
     * @return the query instance.
     */
    abstract fun whereJSON(column: String, operator: String, vararg values: Any): SelectQuery<T>?


    /**
     * {@inheritDoc}
     */
    override fun where(condition: Condition): SelectQuery<T> {
        super.where(condition)
        return this
    }


    open fun limit(count: Int): SelectQuery<T> {
        query.append(" LIMIT ?")
        parameters.add(count)
        return this
    }


    open fun limit(start: Int, count: Int): SelectQuery<T> {
        query.append(" LIMIT ?, ?")
        parameters.add(start)
        parameters.add(start + count)
        return this
    }


    fun fetchOne(): CompletableFuture<T?> {
        val completable = CompletableFuture<T?>()

        context.queryScheduler.queue { connection ->
            try {
                val query = build()

                Log.debug("(${context.options.dialect.dialectName}) $query")

                connection.prepareStatement(query).use { statement ->
                    setParameters(parameters, statement)
                    statement.executeQuery().use { rs ->
                        val entity = if (rs.next()) mapper.toEntity(rs) else null
                        completable.complete(entity)
                    }
                }
            } catch (e: SQLException) {
                Log.debug("Could not perform SQL fetchOne query, something went wrong.", e)
                completable.completeExceptionally(e)
            } catch (e: IOException) {
                Log.debug("Could not perform SQL fetchOne query, failed to convert entity.", e)
                completable.completeExceptionally(e)
            } catch (e: Exception) {
                Log.debug("Unexpected error in fetchOne.", e)
                completable.completeExceptionally(e)
            }
        }

        return completable
    }


    fun fetchAll(): CompletableFuture<List<T>> {
        val completable = CompletableFuture<List<T>>()

        context.queryScheduler.queue(({ connection ->
            try {
                val query = build()

                Log.debug("(${context.options.dialect.dialectName}) $query")

                connection.prepareStatement(query).use { statement ->
                    setParameters(parameters, statement)
                    try {
                        statement.executeQuery().use { rs ->
                            val results: MutableList<T> = ArrayList()
                            while (rs.next()) {
                                results.add(mapper.toEntity(rs))
                            }
                            completable.complete(results)
                        }
                    } catch (e: IOException) {
                        Log.debug("Could not perform SQL fetchAll query, failed to convert entity.", e)
                    }
                }
            } catch (e: SQLException) {
                Log.debug("Could not perform SQL fetchAll query, something went wrong.", e)
            }
        }))

        return completable
    }

}