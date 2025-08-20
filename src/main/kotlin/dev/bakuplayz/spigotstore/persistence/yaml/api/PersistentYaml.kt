package dev.bakuplayz.spigotstore.persistence.yaml.api

import dev.bakuplayz.spigotstore.persistence.yaml.observers.PersistentYamlValueObserver
import org.bukkit.Location

/**
 * An interface for handling YAML data fetching and data saving.
 *
 * @author BakuPlayz
 * @version 0.0.0.1-BETA
 * @since 0.0.0.1-BETA
 */
interface PersistentYaml {

    /**
     * Reloads the configuration from persistent storage, discarding any unsaved changes.
     */
    fun reload()

    /**
     * Saves the current in-memory configuration state to persistent storage.
     */
    fun save()

    /**
     * Resets the configuration to its default state, in memory and on disk.
     */
    fun reset()

    /**
     * Retrieves a string value.
     *
     * @param key The configuration key.
     * @param args Optional path segments under the key.
     * @return The string value, or `null` if missing.
     */
    fun getString(key: PersistentYamlKey, vararg args: String): String?

    /**
     * Retrieves a string value, or a default if missing.
     *
     * @param key The configuration key.
     * @param def The default value to return if the key is missing.
     * @param args Optional path segments.
     * @return The string value, or [def] if missing.
     */
    fun getStringOrDefault(key: PersistentYamlKey, def: String?, vararg args: String): String?

    /**
     * Retrieves a generic object.
     *
     * @param key The configuration key.
     * @param args Optional path segments.
     * @return The object, or `null` if missing.
     */
    fun getObject(key: PersistentYamlKey, vararg args: String): Any?

    /**
     * Retrieves a generic object, or a default if missing.
     *
     * @param key The configuration key.
     * @param def The default object to return.
     * @param args Optional path segments.
     * @return The object, or [def] if missing.
     */
    fun getObjectOrDefault(key: PersistentYamlKey, def: Any?, vararg args: String): Any?

    /**
     * Retrieves a double value.
     */
    fun getDouble(key: PersistentYamlKey, vararg args: String): Double

    /**
     * Retrieves a double value, or a default if missing.
     */
    fun getDoubleOrDefault(key: PersistentYamlKey, def: Double, vararg args: String): Double

    /**
     * Retrieves a float value.
     */
    fun getFloat(key: PersistentYamlKey, vararg args: String): Float

    /**
     * Retrieves a float value, or a default if missing.
     */
    fun getFloatOrDefault(key: PersistentYamlKey, def: Float, vararg args: String): Float

    /**
     * Retrieves a long value.
     */
    fun getLong(key: PersistentYamlKey, vararg args: String): Long

    /**
     * Retrieves a long value, or a default if missing.
     */
    fun getLongOrDefault(key: PersistentYamlKey, def: Long, vararg args: String): Long

    /**
     * Retrieves an int value.
     */
    fun getInt(key: PersistentYamlKey, vararg args: String): Int

    /**
     * Retrieves an int value, or a default if missing.
     */
    fun getIntOrDefault(key: PersistentYamlKey, def: Int, vararg args: String): Int

    /**
     * Retrieves a boolean value.
     */
    fun getBoolean(key: PersistentYamlKey, vararg args: String): Boolean

    /**
     * Retrieves a boolean value, or a default if missing.
     */
    fun getBooleanOrDefault(key: PersistentYamlKey, def: Boolean, vararg args: String): Boolean

    /**
     * Retrieves a list of values.
     *
     * @return The list, or `null` if missing.
     */
    fun <T> getList(key: PersistentYamlKey, vararg args: String): List<T>?

    /**
     * Retrieves a list of values, or a default if missing.
     */
    fun <T> getListOrDefault(key: PersistentYamlKey, def: List<T>?, vararg args: String): List<T>

    /**
     * Retrieves an enum constant.
     *
     * @param enumClass The enum class.
     * @return The enum constant.
     */
    fun <T : Enum<T>> getEnum(key: PersistentYamlKey, enumClass: Class<T>, vararg args: String): T

    /**
     * Retrieves an enum constant, or a default if missing.
     *
     * @param enumClass The enum class.
     * @param def The default enum constant.
     * @return The enum constant, or [def] if missing.
     */
    fun <T : Enum<T>> getEnumOrDefault(key: PersistentYamlKey, enumClass: Class<T>, def: T, vararg args: String): T

    /**
     * Retrieves a location object.
     *
     * @return The location, or `null` if missing.
     */
    fun getLocation(key: PersistentYamlKey, vararg args: String): Location?

    /**
     * Retrieves a location object, or a default if missing.
     */
    fun getLocationOrDefault(key: PersistentYamlKey, def: Location?, vararg args: String): Location?

    /**
     * Checks whether the specified key is explicitly null.
     *
     * @return `true` if the node is null, `false` otherwise.
     */
    fun isNull(key: PersistentYamlKey, vararg args: String): Boolean

    /**
     * Retrieves the set of child keys under the given node.
     *
     * @return A set of child keys.
     */
    fun getKeys(key: PersistentYamlKey, vararg args: String): Set<String?>

    /**
     * Sets a value and immediately saves it.
     *
     * @param data The value to set.
     */
    fun <T> set(key: PersistentYamlKey, data: T?, vararg args: String)

    /**
     * Sets a value without saving.
     */
    fun <T> setWithoutSave(key: PersistentYamlKey, data: T?, vararg args: String)

    /**
     * Sets a value and then reloads the configuration.
     */
    fun <T> setWithReload(key: PersistentYamlKey, data: T?, vararg args: String)

    /**
     * Registers an observer to be notified when the specified key's value changes.
     */
    fun registerObserver(key: PersistentYamlKey, observer: PersistentYamlValueObserver, vararg args: String)

    /**
     * Unregisters a previously registered observer.
     */
    fun unregisterObserver(key: PersistentYamlKey, observer: PersistentYamlValueObserver, vararg args: String)

    /**
     * Returns the number of child keys under the given node.
     */
    fun countKeys(key: PersistentYamlKey, vararg args: String): Int

}