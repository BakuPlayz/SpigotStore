package dev.bakuplayz.spigotstore.persistence.common

import com.fasterxml.jackson.core.type.TypeReference
import dev.bakuplayz.spigotstore.persistence.json.api.PersistentJsonOptions
import dev.bakuplayz.spigotstore.persistence.json.impl.AsyncPersistentJson
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry
import dev.bakuplayz.spigotstore.task.impl.TaskScheduler
import java.time.Instant

class BackupQueryStore(
    instanceId: String
) : AsyncPersistentJson<QueryDescriptor>(
    "$instanceId.json",
    object : TypeReference<Map<String, QueryDescriptor>>() {},
    PersistentJsonOptions(parentFolder = "/data/backups")
)

data class QueryDescriptor(
    var sql: String,
    var type: QueryType,
    var params: List<Any?>,
    var status: QueryStatus = QueryStatus.PENDING,
    var timestamp: Long = System.nanoTime(),
)

enum class QueryType {
    INSERT,
    UPDATE,
    DELETE,
    CREATE;
}

enum class QueryStatus {

    PENDING,

    FAILURE

}