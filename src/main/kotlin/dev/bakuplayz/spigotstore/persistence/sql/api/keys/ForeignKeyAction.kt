package dev.bakuplayz.spigotstore.persistence.sql.api.keys

/**
 * Enum representing the possible actions a SQL database can take
 * when a referenced row in a foreign key relationship is updated or deleted.
 *
 * These actions correspond to standard SQL foreign key behaviors.
 *
 * @property symbol The SQL keyword representing the foreign key action.
 */
enum class ForeignKeyAction(val symbol: String) {

    /**
     * Propagates the update or delete to the referencing rows.
     * For example, if a referenced row is deleted, all rows that reference it will also be deleted.
     */
    CASCADE("CASCADE"),

    /**
     * Sets the foreign key column to NULL when the referenced row is deleted or updated.
     * This requires the foreign key column to be nullable.
     */
    SET_NULL("SET NULL"),

    /**
     * Sets the foreign key column to its default value when the referenced row is deleted or updated.
     */
    SET_DEFAULT("SET DEFAULT"),

    /**
     * Prevents the update or delete if there are any referencing rows.
     * This action checks immediately and raises an error.
     */
    RESTRICT("RESTRICT"),

    /**
     * Prevents the update or delete if there are referencing rows, but the check is deferred
     * (depends on the database engine's support).
     * Often behaves similarly to [RESTRICT].
     */
    NO_ACTION("NO ACTION");
    
}
