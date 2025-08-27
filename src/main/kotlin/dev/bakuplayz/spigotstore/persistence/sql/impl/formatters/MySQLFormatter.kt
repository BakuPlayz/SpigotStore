package dev.bakuplayz.spigotstore.persistence.sql.impl.formatters

import dev.bakuplayz.spigotstore.persistence.sql.api.SQLFormatter
import java.util.*

// TODO: Make to general formatter and use everywhere as strategy
class MySQLFormatter : SQLFormatter {

    override fun formatValue(value: Any?) = when (value) {
        is UUID -> "UNHEX('${toUnhexParam(value)}')"
        is String -> {
            if (isUuidString(value)) {
                "UNHEX('${toUnhexParam(value)}')"
            } else {
                "'${value.replace("'", "''")}'"
            }
        }

        else -> value
    }

    override fun formatPlaceholder(column: String, columnDefs: Map<String, String>): String {
        return ""
    }

    fun toUnhexParam(value: Any): String =
        when (value) {
            is UUID -> value.toString().replace("-", "")
            is String -> value.replace("-", "")
            else -> throw IllegalArgumentException("Cannot convert non-UUID value to UNHEX")
        }

}