package dev.bakuplayz.spigotstore.persistence.common

import com.fasterxml.jackson.core.JsonGenerator
import dev.bakuplayz.spigotstore.registries.json.api.JsonSerializer

class QueryDescriptorSerializer : JsonSerializer<QueryDescriptor> {

    override fun toJson(entity: QueryDescriptor, generator: JsonGenerator) {
        generator.writeStartObject()

        generator.writeStringField("sql", entity.sql)
        generator.writeStringField("type", entity.type.name)
        generator.writeStringField("status", entity.status.name)
        generator.writeNumberField("timestamp", entity.timestamp)

        generator.writeFieldName("params")
        generator.writeStartArray()
        for (param in entity.params) {
            when (param) {
                is Int -> generator.writeNumber(param)
                is Long -> generator.writeNumber(param)
                is Double -> generator.writeNumber(param)
                is Boolean -> generator.writeBoolean(param)
                else -> generator.writeString(param.toString())
            }
        }
        generator.writeEndArray()

        generator.writeEndObject()
    }

}