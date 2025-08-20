package dev.bakuplayz.spigotstore.persistence.sql.api.operations

/**
 * Enum representing SQL comparison operators used in WHERE clauses and conditions.
 *
 * @property symbol The SQL string symbol for the comparison operator.
 */
enum class CompareOp(val symbol: String) {

    /** Equals comparison operator (`=`). */
    EQUALS("="),

    /** Not equals comparison operator (`!=`). */
    NOT_EQUALS("!="),

    /** Greater than comparison operator (`>`). */
    GREATER_THAN(">"),

    /** Greater than or equal to comparison operator (`>=`). */
    GREATER_OR_EQUAL(">="),

    /** Less than comparison operator (`<`). */
    LESS_THAN("<"),

    /** Less than or equal to comparison operator (`<=`). */
    LESS_OR_EQUAL("<="),

    /** LIKE operator for pattern matching. */
    LIKE("LIKE"),

    /** NOT LIKE operator for negated pattern matching. */
    NOT_LIKE("NOT LIKE"),

    /** IN operator to check inclusion in a list or subquery. */
    IN("IN"),

    /** NOT IN operator to check exclusion from a list or subquery. */
    NOT_IN("NOT IN"),

    /** IS NULL operator to check if a value is null. */
    IS_NULL("IS NULL"),

    /** IS NOT NULL operator to check if a value is not null. */
    IS_NOT_NULL("IS NOT NULL"),

    /** BETWEEN operator to check if a value is within a range. */
    BETWEEN("BETWEEN"),

    /** NOT BETWEEN operator to check if a value is outside a range. */
    NOT_BETWEEN("NOT BETWEEN");

}
