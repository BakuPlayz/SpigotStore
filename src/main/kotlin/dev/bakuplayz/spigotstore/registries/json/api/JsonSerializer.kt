package dev.bakuplayz.spigotstore.registries.json.api

import com.fasterxml.jackson.core.JsonGenerator
import java.io.IOException

fun interface JsonSerializer<D> {

    @Throws(IOException::class)
    fun toJson(entity: D, generator: JsonGenerator)

}