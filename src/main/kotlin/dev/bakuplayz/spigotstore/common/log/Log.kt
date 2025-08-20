package dev.bakuplayz.spigotstore.common.log

import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Paths
import java.util.logging.FileHandler
import java.util.logging.Level
import java.util.logging.Logger

object Log {

    private lateinit var logger: Logger
    private lateinit var options: LogConfig

    fun init(options: LogConfig) {
        this.logger = Logger.getLogger("SpigotStore")
        this.options = options

        initFileHandler()
    }

    private fun initFileHandler() {
        val file = File(options.filePath ?: return)
        try {
            Files.createDirectories(Paths.get(file.parentFile.path));
            logger.addHandler(FileHandler(file.absolutePath, true));
        } catch (e: IOException) {
            severe("(Setup): Failed to setup logger handler.");
        }
    }

    /**
     * Logs a debug message and throwable, if debug mode is enabled.
     *
     * @param message   The message to log
     * @param throwable The throwable to log
     */
    fun debug(message: String, throwable: Throwable) {
        if (options.isDebug && options.shouldLog) info(message, throwable)
    }


    /**
     * Logs a formatted debug message with parameters, if debug mode is enabled.
     *
     * @param message The message to log
     * @param params  Parameters to insert into the message
     */
    fun debug(message: String, vararg params: Any) {
        if (options.isDebug && options.shouldLog) info(message, *params)
    }


    fun debug(message: String, tag: Tag, vararg params: Any) {
        if (options.isDebug && options.shouldLog) info(message, tag, *params)
    }


    /**
     * Logs a severe level message with parameters.
     *
     * @param message The message to log
     * @param params  Parameters to insert into the message
     */
    fun severe(message: String, vararg params: Any) {
        if (options.shouldLog) logger.log(Level.SEVERE, "[CropClick] $message", params)
    }


    /**
     * Logs a severe level message with a throwable.
     *
     * @param message   The message to log
     * @param throwable The throwable to log
     */
    fun severe(message: String, throwable: Throwable) {
        if (options.shouldLog) logger.log(Level.SEVERE, "[CropClick] $message", throwable)
    }


    /**
     * Logs an info level message with a throwable.
     *
     * @param message   The message to log
     * @param throwable The throwable to log
     */
    fun info(message: String, throwable: Throwable) {
        if (options.shouldLog) logger.log(Level.INFO, "[CropClick] $message", throwable)
    }


    /**
     * Logs an info level message with parameters.
     *
     * @param message The message to log
     * @param params  Parameters to insert into the message
     */
    fun info(message: String, vararg params: Any) {
        if (options.shouldLog) logger.log(Level.INFO, "[CropClick] $message", params)
    }


    fun info(message: String, tag: Tag, vararg params: Any) {
        if (options.shouldLog) logger.log(Level.INFO, "[CropClick] (${tag.getName()}) $message", params)
    }


    interface Tag {

        fun getName(): String

    }

}