package dev.bakuplayz.spigotstore.persistence.sql.api.condition

import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.api.operations.CompareOp
import dev.bakuplayz.spigotstore.persistence.sql.api.operations.LogicalOp
import dev.bakuplayz.spigotstore.persistence.sql.api.column.Column
import dev.bakuplayz.spigotstore.persistence.sql.impl.conditions.CompareCondition
import dev.bakuplayz.spigotstore.persistence.sql.impl.conditions.ConstantCondition
import dev.bakuplayz.spigotstore.persistence.sql.impl.conditions.LogicalCondition

/**
 * A builder class for constructing SQL [Condition]s in a fluent and type-safe way.
 *
 * Supports comparison conditions and logical operations like AND/OR.
 */
class ConditionBuilder<T : Table<*, T>> {

    /**
     * Creates a comparison condition for the given column, operator, and value.
     *
     * Example: `column = value`, `column IS NULL`, etc.
     *
     * @param V the type of the column value
     * @param T the entity type of the table
     * @param TABLE the table type the column belongs to
     * @param column the column to compare
     * @param op the comparison operator (e.g., [CompareOp.EQUALS], [CompareOp.LESS_THAN])
     * @param value the value to compare the column against; may be null for `IS NULL`/`IS NOT NULL`
     * @return a [Condition] representing the comparison
     */
    fun <V> compare(column: Column<V, T>, op: CompareOp, value: V?): Condition {
        return CompareCondition(column, op, value)
    }

    /**
     * Combines multiple conditions using logical AND.
     *
     * Example: `(cond1 AND cond2 AND ...)`
     *
     * @param conditions one or more conditions to combine
     * @return a [Condition] representing the logical AND of all inputs
     */
    fun and(vararg conditions: Condition): Condition {
        return LogicalCondition(LogicalOp.AND, listOf(*conditions))
    }

    /**
     * Combines multiple conditions using logical OR.
     *
     * Example: `(cond1 OR cond2 OR ...)`
     *
     * @param conditions one or more conditions to combine
     * @return a [Condition] representing the logical OR of all inputs
     */
    fun or(vararg conditions: Condition): Condition {
        return LogicalCondition(LogicalOp.OR, listOf(*conditions))
    }

    /**
     * Creates a raw condition using a literal SQL expression.
     *
     * Warning: Use cautiously, as this may introduce SQL injection risk if not sanitized.
     *
     * @param sql the raw SQL string
     * @return a [Condition] wrapping the raw SQL
     */
    fun raw(sql: String): Condition {
        return ConstantCondition(sql)
    }

    /**
     * Creates a condition that is always true.
     *
     * Example SQL: `1 = 1`
     *
     * @return a [Condition] that always evaluates to true
     */
    fun alwaysTrue(): Condition = ConstantCondition("1 = 1")

    /**
     * Creates a condition that is always false.
     *
     * Example SQL: `1 = 0`
     *
     * @return a [Condition] that always evaluates to false
     */
    fun alwaysFalse(): Condition = ConstantCondition("1 = 0")

}
