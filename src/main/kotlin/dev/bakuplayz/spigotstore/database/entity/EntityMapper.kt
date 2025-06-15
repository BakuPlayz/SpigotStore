package dev.bakuplayz.spigotstore.database.entity

import java.io.IOException
import java.sql.ResultSet
import java.sql.SQLException

interface EntityMapper<T> {

    @Throws(SQLException::class, IOException::class)
    fun toEntity(rs: ResultSet): T


    fun getColumnDefinitions(): Map<String, String>


    fun getValues(entity: T): List<Any>


    fun getColumns(): List<String> {
        return getColumnDefinitions().values.toList()
    }

}