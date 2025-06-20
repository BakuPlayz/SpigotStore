package dev.bakuplayz.spigotstore.database


data class DatabaseOptions @JvmOverloads constructor(
    val port: Int,
    val host: String,
    val username: String,
    val password: String,
    val database: String,
    val dialect: DatabaseDialect,
    val maxRetries: Int = 3,
    val maxPoolSize: Int = 10,
    val connectionTimeoutMs: Long = 5000,
)