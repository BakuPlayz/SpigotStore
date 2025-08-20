package dev.bakuplayz.spigotstore.persistence.sql.impl.formatters

import dev.bakuplayz.spigotstore.persistence.sql.api.SQLFormatter
import java.util.*

class PostgresFormatter : SQLFormatter {

    override fun formatValue(value: Any?) = when (value) {
        is UUID -> "$value::uuid"
        is String -> {
            if (isUuidString(value)) {
                "$value::uuid"
            } else {
                "'${value.replace("'", "''")}'"
            }
        }

        else -> value
    }

    override fun formatPlaceholder(column: String, columnDefs: Map<String, String>): String {
        // Get first word of definition as raw type (e.g., "UUID", "JSONB", etc.)
        val rawType = columnDefs[column]?.split(" ")?.firstOrNull()?.uppercase()

        val castTypes = setOf("UUID", "JSON", "JSONB", "BOOLEAN")
        val typeCast = if (rawType in castTypes) "::${rawType!!.lowercase()}" else ""

        return "?$typeCast"
    }

}