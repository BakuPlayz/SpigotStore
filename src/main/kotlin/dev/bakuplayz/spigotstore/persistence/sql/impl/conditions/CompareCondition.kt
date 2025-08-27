package dev.bakuplayz.spigotstore.persistence.sql.impl.conditions

import dev.bakuplayz.spigotstore.persistence.sql.api.column.Column
import dev.bakuplayz.spigotstore.persistence.sql.api.operations.CompareOp
import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition


class CompareCondition(
    private val column: Column<*, *>,
    private val operator: CompareOp,
    private val value: Any?
) : Condition {

    override fun appendTo(query: StringBuilder, parameters: MutableList<Any?>) {
        query.append(column)
            .append(" ")
            .append(operator.symbol)
            .append(" ?")
        parameters.add(value)
    }

}