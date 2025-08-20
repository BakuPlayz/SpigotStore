package dev.bakuplayz.spigotstore.persistence.json.api

/**
 * An interface for handling JSON data fetching and data saving.
 *
 * @author BakuPlayz
 * @version 0.0.0.1-BETA
 * @since 0.0.0.1-BETA
 */
interface PersistentJson<D> {

    /**
     * Reloads the JSON from persistent storage.
     */
    fun reload()

    /**
     * Resets the JSON to its default state, in memory and on disk.
     */
    fun reset();

    /**
     * Adds an entity to the JSON structure under the specified key.
     * Overwrites any existing value with the same key.
     *
     * @param key The unique string key to associate with the entity.
     * @param entity The entity to store.
     */
    fun addOne(key: String, entity: D)

    /**
     * Adds an entity if the specified key does not already exist.
     *
     * @param key The unique string key to associate with the entity.
     * @param entity The entity to store.
     * @return `true` if the entity was added, `false` if the key already existed.
     */
    fun addOneIfAbsent(key: String, entity: D): Boolean

    /**
     * Removes the entity associated with the specified key.
     *
     * @param key The key whose mapping should be removed.
     * @return `true` if the entity was removed, `false` if no entity existed for the key.
     */
    fun removeOne(key: String): Boolean

    /**
     * Retrieves the entity associated with the specified key.
     *
     * @param key The key whose associated entity is to be returned.
     * @return The entity if present, or `null` if no entity exists for the key.
     */
    fun getOne(key: String): D?

    /**
     * Retrieves all stored entities.
     *
     * @return A collection of all entities currently persisted.
     */
    fun getMany(): Collection<D>

    /**
     * Counts all the stored entities.
     *
     * @return the amount of entities persisted.
     */
    fun countAll(): Int

}