package dev.bakuplayz.spigotstore.persistence.sql.api

import java.util.*

interface SQLFormatter {

    fun formatValue(value: Any?): Any?

    fun formatValues(values: List<Any?>): List<Any?> = values.map { formatValue(it) }


    /**
     * Returns the SQL placeholder for a given column name, or null if it should be embedded.
     * Typically, returns `"?"`, or a dialect-specific variant.
     */
    fun formatPlaceholder(column: String, columnDefs: Map<String, String>): String?

    private val uuidRegex: Regex
        get() = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

    fun isUuidString(value: String): Boolean = uuidRegex.matches(value)

    fun isUuidValue(value: Any?): Boolean =
        value is UUID || (value is String && isUuidString(value))

}