package dev.bakuplayz.spigotstore.persistence.sql.api.operations

/**
 * Enum representing logical operators used to combine SQL conditions.
 *
 * @property symbol The SQL keyword representing the logical operator.
 */
enum class LogicalOp(val symbol: String) {

    /** Logical AND operator, combines conditions that must all be true. */
    AND("AND"),

    /** Logical OR operator, combines conditions where at least one must be true. */
    OR("OR");
    
}
