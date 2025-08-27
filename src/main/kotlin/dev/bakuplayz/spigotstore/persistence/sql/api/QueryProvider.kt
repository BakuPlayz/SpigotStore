package dev.bakuplayz.spigotstore.persistence.sql.api

import dev.bakuplayz.spigotstore.persistence.sql.api.queries.*

/**
 * Interface for providing various types of SQL query builders for a given table and entity class.
 *
 * Implementations of this interface should return query objects capable of constructing
 * and executing SQL statements corresponding to the operation.
 */
interface QueryProvider {

    /**
     * Creates a builder for a CREATE TABLE query.
     *
     * @param T The type of the entity class.
     * @param table The class of the SQL table.
     * @param clazz The class representing the entity type.
     * @param ifNotExist Whether to include `IF NOT EXISTS` clause.
     * @return A [CreateQuery] builder for the table.
     */
    fun <T, TABLE : Table<T, TABLE>> create(table: TABLE, clazz: Class<T>, ifNotExist: Boolean): CreateQuery<T, TABLE>

    /**
     * Creates a builder for an INSERT query.
     *
     * @param T The type of the entity class.
     * @param table The name of the SQL table.
     * @param clazz The class representing the entity type.
     * @param ifNotExist Whether to include logic to avoid inserting duplicates (e.g., `INSERT IGNORE`).
     * @return An [InsertQuery] builder for the table.
     */
    fun <T> insert(table: String, clazz: Class<T>, ifNotExist: Boolean): InsertQuery<T>

    /**
     * Creates a builder for an UPDATE query.
     *
     * @param T The type of the entity class.
     * @param table The name of the SQL table.
     * @param clazz The class representing the entity type.
     * @return An [UpdateQuery] builder for the table.
     */
    fun <T> update(table: String, clazz: Class<T>): UpdateQuery<T>

    /**
     * Creates a builder for a COUNT query.
     *
     * @param T The type of the entity class.
     * @param table The class of the SQL table.
     * @param clazz The class representing the entity type.
     * @return A [CountQuery] builder for the table.
     */
    fun <T, TABLE : Table<T, TABLE>> count(table: TABLE, clazz: Class<T>): CountQuery<T, TABLE>

    /**
     * Creates a builder for a DELETE query.
     *
     * @param T The type of the entity class.
     * @param table The class of the SQL table.
     * @param clazz The class representing the entity type.
     * @return A [DeleteQuery] builder for the table.
     */
    fun <T, TABLE : Table<T, TABLE>> delete(table: TABLE, clazz: Class<T>): DeleteQuery<T, TABLE>

    /**
     * Creates a builder for a SELECT query.
     *
     * @param T The type of the entity class.
     * @param table The name of the SQL table.
     * @param clazz The class representing the entity type.
     * @return A [SelectQuery] builder for the table.
     */
    fun <T> select(table: String, clazz: Class<T>): SelectQuery<T>

    /**
     * Checks whether the provider is currently connected and capable of executing queries.
     *
     * @return true if the provider is connected; false otherwise.
     */
    fun isConnected(): Boolean

}
