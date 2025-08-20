package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.persistence.common.QueryDescriptor
import dev.bakuplayz.spigotstore.persistence.common.QueryStatus
import dev.bakuplayz.spigotstore.persistence.common.QueryType
import dev.bakuplayz.spigotstore.persistence.sql.api.operations.CompareOp
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.core.DatabaseDialect
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import dev.bakuplayz.spigotstore.registries.entity.api.EntityMapper
import java.nio.ByteBuffer
import java.sql.PreparedStatement
import java.sql.SQLException
import java.time.Instant
import java.util.*
import java.util.concurrent.CompletableFuture
import kotlin.collections.ArrayList

/**
 * A class representing the base for a typed SQL query.
 */
abstract class BaseQuery<T>(
    protected val clazz: Class<T>,
    protected val context: QueryContext
) {

    protected val query: StringBuilder = StringBuilder()

    protected val parameters: MutableList<Any?> = ArrayList()

    protected val mapper: EntityMapper<T> = context.entityRegistry.get(context.options.dialect, clazz)

    protected fun setParameters(params: List<Any?>, statement: PreparedStatement) {
        params.forEachIndexed { i, param ->
            Log.info("Parameter ${i + 1}: (${param?.javaClass?.name}) $param")
            when (param) {
                null -> statement.setNull(i + 1, java.sql.Types.VARCHAR)
                is String -> statement.setString(i + 1, param)
                is Boolean -> statement.setBoolean(i + 1, param)
                is Int -> statement.setInt(i + 1, param)
                is Long -> statement.setLong(i + 1, param)
                is Double -> statement.setDouble(i + 1, param)
                is Float -> statement.setFloat(i + 1, param)
                is java.sql.Timestamp -> statement.setTimestamp(i + 1, param)
                is Instant -> statement.setTimestamp(i + 1, java.sql.Timestamp.from(param))
                is Enum<*> -> statement.setString(i + 1, param.name)
                is UUID -> {
                    if (context.options.dialect == DatabaseDialect.POSTGRESQL) {
                        statement.setObject(i + 1, param, java.sql.Types.OTHER)
                        return@forEachIndexed
                    }

                    val uuidBytes = ByteBuffer.allocate(16)
                        .putLong(param.mostSignificantBits)
                        .putLong(param.leastSignificantBits)
                        .array()
                    statement.setBytes(i + 1, uuidBytes)
                }

                else -> statement.setString(i + 1, param.toString())
            }
        }
    }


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
     * @return the future response, true iff successful otherwise false.
     */
    protected fun baseQueue(type: QueryType): CompletableFuture<Boolean> {
        val descriptor = QueryDescriptor(build(), type, parameters)
        val future = CompletableFuture<Boolean>()

        val id = UUID.randomUUID().toString()
        context.backupStore.addOne(id, descriptor)
        Log.debug("(${context.options.dialect.dialectName}) $descriptor.sql")

        context.queryScheduler.queue { connection ->
            try {
                connection.prepareStatement(descriptor.sql).use { statement ->
                    setParameters(descriptor.params, statement)
                    statement.executeUpdate()
                }

                /*
                 * Remove our job from the container, so we don't
                 * accidentally run it again.
                 */
                context.backupStore.removeOne(id)
                future.complete(true)
            } catch (e: SQLException) {
                Log.debug("Could not perform SQL update query, something went wrong.", e)

                /*
                * Make sure our descriptor know the job failed,
                * and when it did so.
                */
                descriptor.status = QueryStatus.FAILURE
                descriptor.timestamp = System.nanoTime()

                future.complete(false)
            }
        }

        return future
    }

    open fun where(condition: Condition): BaseQuery<T> {
        query.append(" WHERE ")
        condition.appendTo(query, parameters)
        return this
    }

}