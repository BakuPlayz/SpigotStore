package dev.bakuplayz.spigotstore.persistence.yaml.impl

import dev.bakuplayz.spigotstore.SpigotStore
import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.persistence.yaml.api.PersistentYaml
import dev.bakuplayz.spigotstore.persistence.yaml.api.PersistentYamlKey
import dev.bakuplayz.spigotstore.persistence.yaml.observers.PersistentYamlValueObserver
import org.bukkit.Location
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import org.jetbrains.annotations.NotNull
import java.io.*
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.util.*

/**
 * An implementation for handling YAML data fetching and data saving.
 *
 * @author BakuPlayz
 * @version 0.0.0.1-BETA
 * @since 0.0.0.1-BETA
 */
abstract class AbstractPersistentYaml(
    private var fileName: String
) : PersistentYaml {

    private lateinit var file: File

    private lateinit var configuration: FileConfiguration

    private val usingPlugin = SpigotStore.UsingPlugin.require()

    private val observers: HashMap<String, MutableList<PersistentYamlValueObserver>> = HashMap()

    init {
        create();
    }

    override fun reload() {
        file = getNewFileInstance()
        configuration = YamlConfiguration.loadConfiguration(file)
        Log.info("Reloading ${fileName}.")
    }

    override fun save() {
        try {
            configuration.save(file)
        } catch (exception: IOException) {
            Log.severe("Could not save ${fileName}.")
        }
    }

    override fun reset() {
        try {
            Files.deleteIfExists(file.toPath())
            usingPlugin.saveResource(fileName, false)

            this.file = getNewFileInstance()
            this.configuration = YamlConfiguration.loadConfiguration(file)
            Log.info("Loading ${fileName}.")
        } catch (exception: IOException) {
            Log.severe("Could not reset ${fileName}.")
        }
    }

    override fun getString(@NotNull key: PersistentYamlKey, vararg args: String): String? {
        return getStringOrDefault(key, key.getDefaultValue() as String?, *args)
    }

    override fun getStringOrDefault(@NotNull key: PersistentYamlKey, def: String?, vararg args: String): String? {
        return configuration.getString(key.getPath().format(*args), def)
    }

    override fun getObject(@NotNull key: PersistentYamlKey, vararg args: String): Any? {
        return getObjectOrDefault(key, key.getDefaultValue() as Any?, *args)
    }

    override fun getObjectOrDefault(@NotNull key: PersistentYamlKey, def: Any?, vararg args: String): Any? {
        return configuration[key.getPath().format(*args), def]
    }

    override fun getDouble(@NotNull key: PersistentYamlKey, vararg args: String): Double {
        return getDoubleOrDefault(key, key.getDefaultValue() as Double, *args)
    }

    override fun getDoubleOrDefault(@NotNull key: PersistentYamlKey, def: Double, vararg args: String): Double {
        return configuration.getDouble(key.getPath().format(*args), def)
    }

    override fun getFloat(@NotNull key: PersistentYamlKey, vararg args: String): Float {
        return getFloatOrDefault(key, key.getDefaultValue() as Float, *args)
    }

    override fun getFloatOrDefault(@NotNull key: PersistentYamlKey, def: Float, vararg args: String): Float {
        return getDoubleOrDefault(key, def.toDouble(), *args).toFloat()
    }

    override fun getLong(@NotNull key: PersistentYamlKey, vararg args: String): Long {
        return getLongOrDefault(key, key.getDefaultValue() as Long, *args)
    }

    override fun getLongOrDefault(@NotNull key: PersistentYamlKey, def: Long, vararg args: String): Long {
        return configuration.getLong(key.getPath().format(*args), def)
    }

    override fun getInt(@NotNull key: PersistentYamlKey, vararg args: String): Int {
        return getIntOrDefault(key, key.getDefaultValue() as Int, *args)
    }

    override fun getIntOrDefault(@NotNull key: PersistentYamlKey, def: Int, vararg args: String): Int {
        return configuration.getInt(key.getPath().format(*args), def)
    }

    override fun getBoolean(@NotNull key: PersistentYamlKey, vararg args: String): Boolean {
        return getBooleanOrDefault(key, key.getDefaultValue() as Boolean, *args)
    }

    override fun getBooleanOrDefault(@NotNull key: PersistentYamlKey, def: Boolean, vararg args: String): Boolean {
        return configuration.getBoolean(key.getPath().format(*args), def)
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> getList(@NotNull key: PersistentYamlKey, vararg args: String): List<T>? {
        return getListOrDefault(key, key.getDefaultValue() as List<T>, *args)
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T> getListOrDefault(@NotNull key: PersistentYamlKey, def: List<T>?, vararg args: String): List<T> {
        return configuration.getList(key.getPath().format(*args), def) as List<T>
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : Enum<T>> getEnum(
        @NotNull key: PersistentYamlKey,
        @NotNull enumClass: Class<T>,
        vararg args: String
    ): T {
        return getEnumOrDefault(key, enumClass, key.getDefaultValue() as T, *args)
    }

    override fun <T : Enum<T>> getEnumOrDefault(
        @NotNull key: PersistentYamlKey,
        @NotNull enumClass: Class<T>,
        def: T,
        vararg args: String
    ): T {
        val value = configuration.getString(key.getPath().format(*args));

        if (value != null) {
            try {
                return java.lang.Enum.valueOf(enumClass, value.uppercase(Locale.ROOT));
            } catch (ignored: IllegalArgumentException) {
                Log.severe("Invalid enum value, fallbacks to default.");
            }
        }

        return def;
    }

    override fun getLocation(@NotNull key: PersistentYamlKey, vararg args: String): Location? {
        return getLocationOrDefault(key, key.getDefaultValue() as Location, *args)
    }

    override fun getLocationOrDefault(@NotNull key: PersistentYamlKey, def: Location?, vararg args: String): Location? {
        return configuration[key.getPath().format(*args), def] as Location?
    }

    override fun isNull(@NotNull key: PersistentYamlKey, vararg args: String): Boolean {
        return configuration[key.getPath().format(*args)] == null
    }

    override fun getKeys(@NotNull key: PersistentYamlKey, vararg args: String): Set<String> {
        val section: ConfigurationSection? = configuration.getConfigurationSection(key.getPath().format(*args))
        return section?.getKeys(false) ?: emptySet()
    }

    override fun <T> set(@NotNull key: PersistentYamlKey, data: T?, vararg args: String) {
        if (data is Enum<*>) {
            setEnumWithoutSave(key, data, *args)
            return
        }

        setWithoutSave(key, data, *args)
        save()
    }

    override fun <T> setWithoutSave(@NotNull key: PersistentYamlKey, data: T?, vararg args: String) {
        if (data is Enum<*>) {
            setEnumWithoutSave(key, data, *args)
            return
        }

        val path = key.getPath().format(*args)
        configuration[path] = data

        for (observer in observers.getOrDefault(path, emptyList())) {
            observer.onValueChanged(key, data)
        }
    }

    private fun <T : Enum<T>> setEnumWithoutSave(@NotNull key: PersistentYamlKey, data: Enum<T>, vararg args: String) {
        val path = key.getPath().format(*args)
        configuration[path] = data.name

        for (observer in observers.getOrDefault(path, emptyList())) {
            observer.onValueChanged(key, data)
        }
    }

    override fun <T> setWithReload(@NotNull key: PersistentYamlKey, data: T?, vararg args: String) {
        set(key, data, *args)
        configuration = YamlConfiguration.loadConfiguration(file)
    }

    override fun registerObserver(
        @NotNull key: PersistentYamlKey,
        observer: PersistentYamlValueObserver,
        vararg args: String
    ) {
        observers.computeIfAbsent(
            key.getPath().format(*args)
        ) { ArrayList<PersistentYamlValueObserver>() }
            .add(observer)
    }

    override fun unregisterObserver(
        @NotNull key: PersistentYamlKey,
        observer: PersistentYamlValueObserver,
        vararg args: String
    ) {
        observers[key.getPath().format(*args)]?.remove(observer)
    }

    override fun countKeys(@NotNull key: PersistentYamlKey, vararg args: String): Int {
        return getKeys(key, *args).size
    }

    /**
     * Creates the configuration according to the implementing object.
     * Should initialize defaults or generate a new file if needed.
     */
    private fun create() {
        this.file = getNewFileInstance()

        if (!file.exists()) {
            usingPlugin.saveResource(fileName, false)
        }
        this.configuration = YamlConfiguration.loadConfiguration(file)

        loadDefaults()
        Log.info("Loading ${fileName}.")
    }

    private fun loadDefaults() {
        val inputStream = usingPlugin.getResource(fileName)
            ?: throw FileNotFoundException("Could not find $fileName in plugin jar.")

        val defaultsConfig = YamlConfiguration.loadConfiguration(
            InputStreamReader(inputStream, StandardCharsets.UTF_8)
        )

        configuration.setDefaults(defaultsConfig)
        configuration.options().copyDefaults(true)
        save()
    }

    /**
     * Builds a new file instance using the plugin data folder and file name.
     *
     * @return a new File pointing to the data save location.
     */
    private fun getNewFileInstance(): File {
        return File(usingPlugin.dataFolder, fileName)
    }

}