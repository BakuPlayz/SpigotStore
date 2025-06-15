package dev.bakuplayz.spigotstore.database.query.providers

import com.fasterxml.jackson.databind.ObjectMapper
import dev.bakuplayz.spigotstore.database.query.*
import dev.bakuplayz.spigotstore.database.query.sqlite.InsertQuery
import dev.bakuplayz.spigotstore.database.query.sqlite.SelectQuery

class SQLiteProvider(private var jsonMapper: ObjectMapper) : QueryProvider {

    override fun <T> create(table: String, clazz: Class<T>, ifNotExist: Boolean): CreateQuery<T> {
        return CreateQuery(table, clazz, ifNotExist)
    }

    override fun <T> update(table: String, clazz: Class<T>): UpdateQuery<T> {
        return UpdateQuery(table, clazz)
    }

    override fun count(table: String): CountQuery {
        return CountQuery(table)
    }

    override fun delete(table: String): DeleteQuery {
        return DeleteQuery(table)
    }

    override fun <T> select(table: String, clazz: Class<T>): SelectQuery<T> {
        return SelectQuery(jsonMapper, table, clazz)
    }

    override fun <T> insert(table: String, clazz: Class<T>, ifNotExist: Boolean): InsertQuery<T> {
        return InsertQuery(table, clazz, ifNotExist)
    }

}