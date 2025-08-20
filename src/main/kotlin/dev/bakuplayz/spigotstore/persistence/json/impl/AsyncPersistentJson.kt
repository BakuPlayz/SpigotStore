package dev.bakuplayz.spigotstore.persistence.json.impl

import com.fasterxml.jackson.core.type.TypeReference
import dev.bakuplayz.spigotstore.persistence.json.api.PersistentJsonOptions
import dev.bakuplayz.spigotstore.registries.json.impl.JsonMapperRegistry

/**
 * An implementation for handling JSON data fetching and data saving,
 * asynchronous.
 *
 * @author BakuPlayz
 * @version 0.0.0.1-BETA
 * @since 0.0.0.1-BETA
 */
open class AsyncPersistentJson<D>(
    fileName: String,
    reference: TypeReference<Map<String, D>>,
    options: PersistentJsonOptions
) : SyncPersistentJson<D>(fileName, reference, options) {

    private val lock = Any()

    override fun addOne(key: String, entity: D) = synchronized(lock) {
        data[key] = entity
    }

    override fun addOneIfAbsent(key: String, entity: D): Boolean = synchronized(lock) {
        data.putIfAbsent(key, entity) == null
    }

    override fun removeOne(key: String): Boolean = synchronized(lock) {
        data.remove(key) != null
    }

    override fun getOne(key: String): D? = synchronized(lock) {
        data[key]
    }

    override fun getMany(): Collection<D> = synchronized(lock) {
        data.values.toList()
    }

    override fun countAll(): Int = synchronized(lock) {
        data.size
    }

}