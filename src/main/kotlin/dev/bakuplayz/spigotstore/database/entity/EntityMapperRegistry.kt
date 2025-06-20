package dev.bakuplayz.spigotstore.database.entity

import java.util.HashMap

class EntityMapperRegistry {

    companion object {

        private val registry: MutableMap<Class<*>, EntityMapper<*>> = HashMap()

        @JvmStatic
        fun <T> register(clazz: Class<T>, mapper: EntityMapper<T>) {
            registry[clazz] = mapper
        }

        /**
         * Retrieves the mapper for the given class, throwing if none was registered.
         *
         * @throws NoSuchElementException if no mapper was registered for [clazz].
         */
        @JvmStatic
        @Suppress("UNCHECKED_CAST")
        fun <T> get(clazz: Class<T>): EntityMapper<T> {
            return (registry[clazz]
                ?: throw NoSuchElementException("No EntityMapper registered for ${clazz.name}")) as EntityMapper<T>
        }

    }

}