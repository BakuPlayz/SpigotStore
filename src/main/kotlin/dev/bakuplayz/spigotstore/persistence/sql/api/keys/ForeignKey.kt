package dev.bakuplayz.spigotstore.persistence.sql.api.keys

/**
 * Represents a foreign key constraint in a SQL schema.
 * This defines a relationship between a column in one table and a referenced column in another table,
 * along with actions to perform on update and delete.
 *
 * @property table The name of the referenced table.
 * @property column The name of the referenced column in the target table.
 * @property onUpdate The action to take when the referenced row is updated. Defaults to [ForeignKeyAction.NO_ACTION].
 * @property onDelete The action to take when the referenced row is deleted. Defaults to [ForeignKeyAction.NO_ACTION].
 */
data class ForeignKey(
    val table: String,
    val column: String,
    val onUpdate: ForeignKeyAction = ForeignKeyAction.NO_ACTION,
    val onDelete: ForeignKeyAction = ForeignKeyAction.NO_ACTION
)
