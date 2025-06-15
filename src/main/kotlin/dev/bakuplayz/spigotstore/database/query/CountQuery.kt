package dev.bakuplayz.spigotstore.database.query

import dev.bakuplayz.spigotstore.database.QueryScheduler
import java.sql.SQLException
import java.util.concurrent.CompletableFuture

class CountQuery(table: String) : BaseQuery() {

    init {
        query.append("SELECT COUNT(*) FROM ").append(table)
    }

    fun queue(scheduler: QueryScheduler): CompletableFuture<Int?> {
        val completable = CompletableFuture<Int?>()

        scheduler.queue { connection ->
            // Note: Ignoring the following security error due to it already using (?) whenever
            // permuting the query. So there is no injectable queries being created.
            try {
                connection.prepareStatement(build()).use { statement ->
                    for (i in 0 until parameters.size) {
                        statement.setObject(i + 1, parameters[i])
                    }
                    statement.executeQuery().use { rs ->
                        completable.complete(if (rs.next()) rs.getInt(1) else null)
                    }
                }
            } catch (e: SQLException) {
                // Log.debug("Could not perform SQL update query, something went wrong.", e)
                completable.complete(-1)
            }
        }

        return completable
    }

}