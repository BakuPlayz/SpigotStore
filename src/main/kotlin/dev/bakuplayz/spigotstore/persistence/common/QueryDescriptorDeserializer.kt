package dev.bakuplayz.spigotstore.persistence.common

import com.fasterxml.jackson.databind.JsonNode
import dev.bakuplayz.spigotstore.registries.json.api.JsonDeserializer

class QueryDescriptorDeserializer : JsonDeserializer<QueryDescriptor> {

    override fun fromJson(node: JsonNode): QueryDescriptor {
        val sql = node.get("sql").asText()

        val type = QueryType.valueOf(node.get("type").asText())

        val params = node.get("params")?.map {
            when {
                it.isInt -> it.asInt()
                it.isLong -> it.asLong()
                it.isBoolean -> it.asBoolean()
                it.isDouble -> it.asDouble()
                else -> it.asText()
            }
        } ?: emptyList()

        val status = node.get("status")?.asText()
            ?.let { QueryStatus.valueOf(it) }
            ?: QueryStatus.PENDING

        val timestamp = node.get("timestamp")?.asLong()
            ?: System.nanoTime()

        return QueryDescriptor(
            sql = sql,
            type = type,
            params = params,
            status = status,
            timestamp = timestamp
        )
    }

}