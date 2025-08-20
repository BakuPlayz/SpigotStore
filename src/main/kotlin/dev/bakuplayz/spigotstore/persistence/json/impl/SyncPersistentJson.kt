package dev.bakuplayz.spigotstore.persistence.json.impl

import com.fasterxml.jackson.core.type.TypeReference
import dev.bakuplayz.spigotstore.SpigotStore
import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.persistence.json.api.PersistentJson
import dev.bakuplayz.spigotstore.persistence.json.api.PersistentJsonOptions
import dev.bakuplayz.spigotstore.task.api.TaskContext
import dev.bakuplayz.spigotstore.task.api.CleanupTask
import org.bukkit.plugin.Plugin
import java.io.File
import java.io.IOException
import java.nio.file.*
import java.util.*

/**
 * An implementation for handling JSON data fetching and data saving,
 * synchronous.
 *
 * @author BakuPlayz
 * @version 0.0.0.1-BETA
 * @since 0.0.0.1-BETA
 */
open class SyncPersistentJson<D>(
    private var fileName: String,
    private var reference: TypeReference<Map<String, D>>,
    private var options: PersistentJsonOptions
) : PersistentJson<D> {

    private val store: SpigotStore = SpigotStore.Instance.require()

    private val usingPlugin: Plugin = SpigotStore.UsingPlugin.require()

    private var file: File = getNewFileInstance()

    protected var data: MutableMap<String, D> = HashMap<String, D>()

    init {
        createIfAbsent()
        setupSave()
        load()
    }

    override fun reload() {
        load()
        Log.info("Reloading ${fileName}.")
    }

    override fun reset() {
        try {
            Files.delete(Paths.get(file.absolutePath))
            createIfAbsent()
        } catch (e: NoSuchFileException) {
            // Nothing to delete
        } catch (e: Exception) {
            Log.severe("Could not remove file ${fileName}, due to unknown reasons.")
        }
    }

    override fun addOne(key: String, entity: D) {
        data[key] = entity
    }

    override fun addOneIfAbsent(key: String, entity: D): Boolean {
        return data.putIfAbsent(key, entity) == null
    }

    override fun removeOne(key: String): Boolean {
        return data.remove(key) != null
    }

    override fun getOne(key: String): D? {
        return data[key]
    }

    override fun getMany(): Collection<D> {
        return data.values
    }

    override fun countAll(): Int {
        return data.values.size
    }

    /**
     * Creates the JSON (backing) file if it doesn't already exist.
     */
    private fun createIfAbsent() {
        try {
            Files.createDirectories(Paths.get(file.parentFile.path))
            Files.createFile(Paths.get(file.absolutePath))
            store.jsonRegistry.mapper.writeValue(file, data)
        } catch (ignored: FileAlreadyExistsException) {
            // Nothing to create
        } catch (e: Exception) {
            Log.severe("Could not create file ${fileName}, due to unknown reasons.")
        }
    }


    private fun load() {
        try {
            data = store.jsonRegistry.mapper.readValue(file, reference).toMutableMap()
        } catch (e: IOException) {
            Log.severe("Could not load file ${fileName}, due to unknown reasons.", e)
        }
    }


    /**
     * Initializes a repeating asynchronous save task that runs at a fixed interval.
     */
    private fun setupSave() {
        CleanupTask {
            if (!trySave(3)) {
                Log.severe("Could not save ${fileName}, due to unknown reasons.")
                return@CleanupTask
            }
            Log.info("Successfully saved ${fileName}.")
        }.let {
            store.taskScheduler.scheduleRepeatingTask(
                it,
                TaskContext.BUKKIT,
                options.saveInterval,
                options.saveInterval
            )
        }
    }


    /**
     * Attempts to save the data to the file, retrying if it fails,
     * till out of retries.
     *
     * @param tries The number of retry attempts remaining.
     *
     * @return true if the save was successful, false otherwise.
     */
    private fun trySave(tries: Int): Boolean {
        if (tries <= 0) {
            return false
        }

        return try {
            val temp = Files.createTempFile(UUID.randomUUID().toString(), ".tmp")

            try {
                store.jsonRegistry.mapper.writeValue(temp.toFile(), data)
                Files.copy(temp, file.toPath(), StandardCopyOption.REPLACE_EXISTING)
                true
            } catch (e: IOException) {
                trySave(tries - 1)
            } finally {
                Files.delete(temp)
            }
        } catch (e: IOException) {
            trySave(tries - 1)
        }
    }


    /**
     * Builds a new file instance using the plugin data folder and file name.
     *
     * @return a new File pointing to the data save location.
     */
    private fun getNewFileInstance(): File {
        return File("${usingPlugin.dataFolder.absolutePath}${options.parentFolder}", fileName)
    }

}