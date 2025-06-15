package dev.bakuplayz.spigotstore.database.query.providers

import dev.bakuplayz.spigotstore.database.query.*

interface QueryProvider {

    fun <T> create(table: String, clazz: Class<T>, ifNotExist: Boolean): CreateQuery<T>


    fun <T> insert(table: String, clazz: Class<T>, ifNotExist: Boolean): InsertQuery<T>


    fun <T> update(table: String, clazz: Class<T>): UpdateQuery<T>


    fun count(table: String): CountQuery


    fun delete(table: String): DeleteQuery


    fun <T> select(table: String, clazz: Class<T>): SelectQuery<T>

}