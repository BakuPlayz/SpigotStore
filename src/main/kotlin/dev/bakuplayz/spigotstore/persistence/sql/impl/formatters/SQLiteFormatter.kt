package dev.bakuplayz.spigotstore.persistence.sql.impl.formatters

import dev.bakuplayz.spigotstore.persistence.sql.api.SQLFormatter

class SQLiteFormatter : SQLFormatter {

    override fun formatValue(value: Any?): Any? {
        TODO("Not yet implemented")
    }

    override fun formatPlaceholder(column: String, columnDefs: Map<String, String>): String? {
        TODO("Not yet implemented")
    }

}