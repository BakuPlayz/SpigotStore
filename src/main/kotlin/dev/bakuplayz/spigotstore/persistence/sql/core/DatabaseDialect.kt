package dev.bakuplayz.spigotstore.persistence.sql.core

enum class DatabaseDialect(private val mappings: Map<LogicalType, String>) {

    MYSQL(
        mapOf(
            LogicalType.STRING to "VARCHAR(255)",
            LogicalType.TEXT to "TEXT",
            LogicalType.INT to "INT",
            LogicalType.FLOAT to "FLOAT",
            LogicalType.BOOLEAN to "BOOLEAN",
            LogicalType.UUID to "BINARY(16)",
            LogicalType.JSON to "JSON",
            LogicalType.TIMESTAMP to "DATETIME",
            LogicalType.DATE to "DATE",
            LogicalType.BINARY to "BLOB"
        )
    ),

    MARIADB(
        mapOf(
            LogicalType.STRING to "VARCHAR(255)",
            LogicalType.TEXT to "TEXT",
            LogicalType.INT to "INT",
            LogicalType.FLOAT to "FLOAT",
            LogicalType.BOOLEAN to "BOOLEAN",
            LogicalType.UUID to "BINARY(16)",
            LogicalType.JSON to "JSON",
            LogicalType.TIMESTAMP to "DATETIME",
            LogicalType.DATE to "DATE",
            LogicalType.BINARY to "BLOB"
        )
    ),

    POSTGRESQL(
        mapOf(
            LogicalType.STRING to "VARCHAR",
            LogicalType.TEXT to "VARCHAR",
            LogicalType.INT to "INTEGER",
            LogicalType.FLOAT to "REAL",
            LogicalType.BOOLEAN to "BOOLEAN",
            LogicalType.UUID to "UUID",
            LogicalType.JSON to "JSONB",
            LogicalType.TIMESTAMP to "TIMESTAMP WITH TIME ZONE",
            LogicalType.DATE to "DATE",
            LogicalType.BINARY to "BYTEA"
        )
    ),

    SQLITE(
        mapOf(
            LogicalType.STRING to "TEXT",
            LogicalType.TEXT to "TEXT",
            LogicalType.INT to "INTEGER",
            LogicalType.FLOAT to "REAL",
            LogicalType.BOOLEAN to "INTEGER",
            LogicalType.UUID to "BLOB",
            LogicalType.JSON to "TEXT",
            LogicalType.TIMESTAMP to "TEXT",
            LogicalType.DATE to "TEXT",
            LogicalType.BINARY to "BLOB"
        )
    );

    val dialectName get() = name.lowercase()

    fun resolve(type: LogicalType, isPrimaryKey: Boolean): String {
        return mappings.getOrDefault(type, type.name.lowercase()) + (if (isPrimaryKey) " PRIMARY KEY" else "")
    }

    fun resolve(type: LogicalType) = resolve(type, false)

    fun resolveNotNull(type: LogicalType) = resolveNotNull(type, false)

    fun resolveNotNull(type: LogicalType, isPrimaryKey: Boolean) = resolve(type, isPrimaryKey) + " NOT NULL"

}