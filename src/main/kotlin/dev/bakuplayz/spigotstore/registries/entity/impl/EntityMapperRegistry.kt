package dev.bakuplayz.spigotstore.registries.entity.impl

import dev.bakuplayz.spigotstore.persistence.sql.core.DatabaseDialect
import dev.bakuplayz.spigotstore.registries.entity.api.EntityMapper
import java.util.HashMap

class EntityMapperRegistry {


    private val mapper: MutableMap<Pair<DatabaseDialect, Class<*>>, EntityMapper<*>> = HashMap()

    fun <T> register(dialect: DatabaseDialect, clazz: Class<T>, mapper: EntityMapper<T>) {
        this.mapper[dialect to clazz] = mapper
    }

    /**
     * Retrieves the mapper for the given class, throwing if none was registered.
     *
     * @throws NoSuchElementException if no mapper was registered for [clazz].
     */
    @Suppress("UNCHECKED_CAST")
    fun <T> get(dialect: DatabaseDialect, clazz: Class<T>): EntityMapper<T> {
        return (mapper[dialect to clazz]
            ?: throw NoSuchElementException("No EntityMapper registered for ${clazz.name}")) as EntityMapper<T>
    }


}