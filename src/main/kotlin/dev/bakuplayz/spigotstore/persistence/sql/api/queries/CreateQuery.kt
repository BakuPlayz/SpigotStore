package dev.bakuplayz.spigotstore.persistence.sql.api.queries

import dev.bakuplayz.spigotstore.persistence.common.QueryType
import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.impl.queries.QueryContext
import java.util.*
import java.util.concurrent.CompletableFuture

/**
 * A class representing a typed SQL create query,
 * where the type T is the type to create.
 *
 * @param <T> the type to create according to.
 */
class CreateQuery<T, TABLE : Table<T, TABLE>>(
    table: TABLE,
    clazz: Class<T>,
    ifNotExist: Boolean,
    context: QueryContext,
) : BaseQuery<T>(clazz, context) {

    init {
        query.append("CREATE TABLE").append(if (ifNotExist) " IF NOT EXISTS " else " ").append(table.getName())
        insertColumns()
    }


    // TODO: Fix...
    /**
     * Inserts the columns and their types provided the clazz type.
     *
     * @param clazz the clazz to find the column-type mappings from.
     */
    private fun insertColumns() {
        val columnDefs = StringJoiner(", ")

        for ((key, value) in mapper.getColumnDefinitions().entries) {
            columnDefs.add("$key $value")
        }

        query.append(" (").append(columnDefs).append(")")
    }


    /**
     * Queues the query into the execution queue, and will be executed
     * once a database worker is available.
     *
     * @return the future response, true iff successful otherwise false.
     */
    fun queue(): CompletableFuture<Boolean> {
        return super.baseQueue(QueryType.CREATE)
    }

}