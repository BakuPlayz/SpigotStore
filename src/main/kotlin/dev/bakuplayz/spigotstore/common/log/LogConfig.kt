package dev.bakuplayz.spigotstore.common.log

open class LogConfig private constructor(
    val isDebug: Boolean,
    val shouldLog: Boolean,
    val filePath: String?
) {

    class Builder {

        private var isDebug: Boolean = false
        private var shouldLog: Boolean = true
        private var filePath: String? = null

        fun isDebug(isDebug: Boolean) = apply { this.isDebug = isDebug }

        fun shouldLog(shouldLog: Boolean) = apply { this.shouldLog = shouldLog }

        fun filePath(filePath: String?) = apply { this.filePath = filePath }

        fun build(): LogConfig = LogConfig(isDebug, shouldLog, filePath)
    }

    companion object {

        @JvmStatic
        fun builder(): Builder = Builder()

    }

}