package dev.bakuplayz.spigotstore.persistence.sql.impl.conditions

import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition
import dev.bakuplayz.spigotstore.persistence.sql.api.operations.LogicalOp

class LogicalCondition(
    private val operator: LogicalOp,
    private val conditions: List<Condition>
) : Condition {

    override fun appendTo(query: StringBuilder, parameters: MutableList<Any?>) {
        query.append("(")
        for (i in conditions.indices) {
            if (i > 0) query.append(" ").append(operator.symbol).append(" ")
            conditions[i].appendTo(query, parameters)
        }
        query.append(")")
    }

}