package dev.bakuplayz.spigotstore.persistence.sql.impl.conditions

import dev.bakuplayz.spigotstore.persistence.sql.api.condition.Condition

class ConstantCondition(val sql: String) : Condition {

    override fun appendTo(query: StringBuilder, parameters: MutableList<Any?>) {
        query.append(sql)
    }

}