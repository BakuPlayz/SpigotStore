package dev.bakuplayz.spigotstore.registries.entity.api

import dev.bakuplayz.spigotstore.persistence.sql.core.DatabaseDialect
import org.jetbrains.annotations.NotNull
import java.io.IOException
import java.nio.ByteBuffer
import java.sql.PreparedStatement
import java.sql.ResultSet
import java.sql.SQLException
import java.util.*

interface EntityMapper<T> {

    @Throws(SQLException::class, IOException::class)
    fun toEntity(rs: ResultSet): T

    fun getColumnDefinitions(): Map<String, String>

    fun getValues(entity: T): List<Any>

    fun getColumns(): List<String> {
        return getColumnDefinitions().keys.toList()
    }

    fun getPrimaryKey(): String {
        getColumnDefinitions().forEach { (column, definition) ->
            if (definition.uppercase().contains("PRIMARY KEY")) {
                return column
            }
        }
        throw IllegalStateException("No primary key column found for entity: $this")
    }

    fun readUUID(rs: ResultSet, columnIndex: Int, dialect: DatabaseDialect): UUID? {
        return when (dialect) {
            DatabaseDialect.POSTGRESQL -> {
                rs.getObject(columnIndex, UUID::class.java)
            }

            else -> {
                val bytes = rs.getBytes(columnIndex) ?: return null
                if (bytes.size != 16) return null
                val bb = ByteBuffer.wrap(bytes)
                val high = bb.long
                val low = bb.long
                UUID(high, low)
            }
        }
    }


}