package dev.bakuplayz.spigotstore.registries.json.api

import com.fasterxml.jackson.databind.JsonNode

fun interface JsonDeserializer<D> {

    fun fromJson(node: JsonNode): D

}