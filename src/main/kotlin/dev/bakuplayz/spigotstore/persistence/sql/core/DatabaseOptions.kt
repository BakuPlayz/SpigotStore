package dev.bakuplayz.spigotstore.persistence.sql.core

import java.security.MessageDigest


open class DatabaseOptions @JvmOverloads constructor(
    val port: Int,
    val host: String,
    val username: String,
    val password: String,
    val database: String,
    val dialect: DatabaseDialect,
    val maxPoolSize: Int = 10,
    val maxRetries: Int = 3
) {

    fun computeInstanceId(): String {
        val canonical = "${dialect.name}|$host|$port|$database|$username"
        val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

}
