package dev.bakuplayz.spigotstore.persistence.sql.api.column

import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.api.keys.ForeignKey

/**
 * Represents a SQL table column definition, including metadata such as type, constraints,
 * default values, and relationships.
 *
 * @param V The Java/Kotlin type of the column's value.
 *
 * @property name The name of the column in the database table.
 * @property type The Java/Kotlin class representing the column's data type.
 * @property size Optional size of the column, typically used for string or binary types (e.g., VARCHAR(255)).
 * @property precision Optional precision for numeric types — total number of digits.
 * @property scale Optional scale for numeric types — number of digits to the right of the decimal point.
 * @property default Optional default value assigned to the column if not specified during insert.
 * @property notNull If true, the column is marked as NOT NULL (cannot store NULL values).
 * @property unique If true, the column has a UNIQUE constraint.
 * @property primaryKey If true, the column is part of the primary key.
 * @property autoIncrement If true, the column value auto-increments (used for primary keys).
 * @property comment Optional comment/description for the column.
 * @property constraint Optional raw SQL fragment defining additional constraints.
 * @property generated Optional metadata indicating this is a generated column (e.g., computed).
 * @property foreignKey Optional foreign key constraint referencing another table/column.
 */
data class Column<V, TABLE : Table<*, TABLE>>(
    val name: String,
    val type: Class<V>,
    val size: Int?,
    val precision: Int?,
    val scale: Int?,
    val default: V?,
    val notNull: Boolean?,
    val unique: Boolean?,
    val primaryKey: Boolean?,
    val autoIncrement: Boolean?,
    val comment: String?,
    val constraint: String?,
    val generated: GeneratedColumn?,
    val foreignKey: ForeignKey?
)
