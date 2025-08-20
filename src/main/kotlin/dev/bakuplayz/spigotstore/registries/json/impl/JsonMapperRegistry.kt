package dev.bakuplayz.spigotstore.registries.json.impl

import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.*
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.module.SimpleModule
import dev.bakuplayz.spigotstore.persistence.common.QueryDescriptor
import dev.bakuplayz.spigotstore.persistence.common.QueryDescriptorDeserializer
import dev.bakuplayz.spigotstore.persistence.common.QueryDescriptorSerializer
import dev.bakuplayz.spigotstore.registries.json.api.JsonDeserializer
import dev.bakuplayz.spigotstore.registries.json.api.JsonSerializer

class JsonMapperRegistry {

    @get:JvmSynthetic
    internal var mapper: ObjectMapper = ObjectMapper()
        private set

    init {
        register(QueryDescriptor::class.java, QueryDescriptorSerializer(), QueryDescriptorDeserializer())
    }

    fun <D> register(clazz: Class<D>, serializer: JsonSerializer<D>, deserializer: JsonDeserializer<D>) {
        val module = SimpleModule()

        module.addSerializer(clazz, object : com.fasterxml.jackson.databind.JsonSerializer<D>() {
            override fun serialize(
                entity: D,
                generator: JsonGenerator,
                provider: SerializerProvider
            ) = serializer.toJson(entity, generator)
        })

        module.addDeserializer(clazz, object : com.fasterxml.jackson.databind.JsonDeserializer<D>() {
            override fun deserialize(
                parser: JsonParser,
                ctx: DeserializationContext
            ): D {
                val node = parser.codec.readTree<JsonNode>(parser)
                return deserializer.fromJson(node)
            }
        })

        mapper.registerModule(module)
    }

    fun <T> fromJson(json: String, clazz: Class<T>): T {
        return mapper.readValue(json, clazz)
    }

    fun <T> fromJson(json: String, reference: TypeReference<T>): T {
        return mapper.readValue(json, reference)
    }

    fun <T> toJsonString(element: T): String {
        return mapper.writeValueAsString(element)
    }

}