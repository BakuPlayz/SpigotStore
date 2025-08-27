package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import dev.bakuplayz.spigotstore.persistence.common.QueryType
import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.ConditionBuilder
import dev.bakuplayz.spigotstore.persistence.sql.api.operations.CompareOp
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL delete query.
 */
open class DeleteQuery<T, TABLE : Table<T, TABLE>>(
    table: TABLE,
    clazz: Class<T>,
    context: QueryContext,
) : BaseQuery<T>(clazz, context) {

    init {
        query.append("DELETE FROM ${table.getName()}")
    }


    /**
     * Adds a WHERE clause with a default condition `1=1`, which matches all records.
     *
     * @return the query instance.
     */
    open fun matchAll(): DeleteQuery<T, TABLE> {
        return where(ConditionBuilder().alwaysTrue())
    }


    /**
     * Queues the query into the execution queue, and will be executed
     * once a database worker is available.
     *
     * @return the future response, true iff successful otherwise false.
     */
    fun queue(): CompletableFuture<Boolean> {
        return super.baseQueue(QueryType.DELETE)
    }


    override fun where(condition: Condition): DeleteQuery<T, TABLE> {
        super.where(condition)
        return this
    }

}