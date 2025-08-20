package dev.bakuplayz.spigotstore.persistence.sql.api.condition

/**
 * Represents a SQL condition used in WHERE clauses or other conditional expressions.
 *
 * Implementations of this interface should be able to append their SQL representation
 * to a query builder and provide the associated parameters for prepared statements.
 */
interface Condition {

    /**
     * Appends the SQL fragment representing this condition to the provided [query] StringBuilder.
     * Any parameters needed for the condition should be added to the [parameters] list
     * in the correct order for use in a prepared statement.
     *
     * @param query The StringBuilder to which the SQL snippet should be appended.
     * @param parameters The list of parameters corresponding to placeholders in the SQL query.
     */
    fun appendTo(query: StringBuilder, parameters: MutableList<Any?>)
    
}
