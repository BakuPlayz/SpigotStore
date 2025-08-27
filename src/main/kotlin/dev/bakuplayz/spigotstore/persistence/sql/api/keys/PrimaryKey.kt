package dev.bakuplayz.spigotstore.persistence.sql.api.keys

import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.api.column.Column

/**
 * Represents a primary key constraint in a SQL table.
 * A primary key can be either a single column or a composite key involving multiple columns.
 */
sealed class PrimaryKey {

    /**
     * The list of columns that make up the primary key.
     */
    abstract val columns: List<Column<*, *>>

    /**
     * Returns the SQL representation of the key, such as "(id)" or "(id, tenant_id)".
     *
     * @return SQL-formatted string of the primary key columns.
     */
    fun toSql(): String = columns.joinToString(prefix = "(", postfix = ")", separator = ", ") { it.name }

    /**
     * Represents a primary key consisting of a single column.
     *
     * @property column The column that acts as the primary key.
     */
    data class Single(val column: Column<*, *>) : PrimaryKey() {

        /** The list containing the single primary key column. */
        override val columns: List<Column<*, *>> get() = listOf(column)
    }

    /**
     * Represents a composite primary key made up of multiple columns.
     *
     * @property columns The list of columns that form the composite key.
     * @throws IllegalArgumentException If fewer than two columns are provided.
     */
    data class Composite(override val columns: List<Column<*, *>>) : PrimaryKey() {

        init {
            require(columns.size > 1) { "Composite primary key must have more than one column." }
        }

    }

}
