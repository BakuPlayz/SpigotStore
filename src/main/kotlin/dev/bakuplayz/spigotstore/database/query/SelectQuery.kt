package dev.bakuplayz.spigotstore.database.query

import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import dev.bakuplayz.spigotstore.database.QueryScheduler
import dev.bakuplayz.spigotstore.database.entity.EntityMapperRegistry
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
abstract class SelectQuery<T>(table: String, private var clazz: Class<T>) : BaseQuery() {

    init {
        query.append("SELECT * FROM ").append(table)
    }

    protected fun values(jsonMapper: ObjectMapper, vararg values: Any): SelectQuery<T> {
        require(values.isNotEmpty()) { "At least one value must be provided for whereJSON." }

        val strValues: MutableList<String> = ArrayList()

        for (value in values) {
            try {
                strValues.add(jsonMapper.writeValueAsString(value))
            } catch (e: JsonProcessingException) {
                //   Log.debug("Failed to convert object instance to string, reverting query forward.", e)
                return this
            }
        }

        parameters.addAll(strValues)

        return this
    }


    protected fun repeatPlaceholders(count: Int): String {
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
    public override fun where(column: String, operator: String, value: Any): SelectQuery<T> {
        super.where(column, operator, value)
        return this
    }


    fun limit(count: Int): SelectQuery<T> {
        query.append(" LIMIT ?")
        parameters.add(count)
        return this
    }


    fun limit(start: Int, count: Int): SelectQuery<T> {
        query.append(" LIMIT ?, ?")
        parameters.add(start)
        parameters.add(start + count)
        return this
    }


    fun fetchOne(scheduler: QueryScheduler): CompletableFuture<T?> {
        val mapper = EntityMapperRegistry.get(clazz)
        val completable = CompletableFuture<T?>()

        scheduler.queue { connection ->
            try {
                connection.prepareStatement(build()).use { statement ->
                    for (i in 0 until parameters.size) {
                        statement.setObject(i + 1, parameters[i])
                    }
                    try {
                        statement.executeQuery().use { rs ->
                            completable.complete(if (rs.next()) mapper.toEntity(rs) else null)
                        }
                    } catch (e: IOException) {
                        //     Log.debug("Could not perform SQL fetchOne query, failed to convert entity.", e)
                    }
                }
            } catch (e: SQLException) {
                //    Log.debug("Could not perform SQL fetchOne query, something went wrong.", e)
            }
        }

        return completable
    }


    fun fetchAll(scheduler: QueryScheduler): CompletableFuture<List<T>> {
        val completable = CompletableFuture<List<T>>()
        val mapper = EntityMapperRegistry.get(clazz)

        scheduler.queue(({ connection ->
            try {
                connection.prepareStatement(build()).use { statement ->
                    for (i in 0 until parameters.size) {
                        statement.setObject(i + 1, parameters[i])
                    }
                    try {
                        statement.executeQuery().use { rs ->
                            val results: MutableList<T> = ArrayList()
                            while (rs.next()) {
                                results.add(mapper.toEntity(rs))
                            }
                            completable.complete(results)
                        }
                    } catch (e: IOException) {
                        //            Log.debug("Could not perform SQL fetchAll query, failed to convert entity.", e)
                    }
                }
            } catch (e: SQLException) {
                //    Log.debug("Could not perform SQL fetchAll query, something went wrong.", e)
            }
        }))

        return completable
    }

}