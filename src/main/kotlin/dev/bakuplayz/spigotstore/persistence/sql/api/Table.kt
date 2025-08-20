package dev.bakuplayz.spigotstore.persistence.sql.api

import dev.bakuplayz.spigotstore.persistence.sql.api.column.Column
import dev.bakuplayz.spigotstore.persistence.sql.api.column.ColumnBuilder
import dev.bakuplayz.spigotstore.persistence.sql.api.keys.PrimaryKey
import java.sql.ResultSet
import kotlin.reflect.full.primaryConstructor
import java.lang.reflect.Method

abstract class Table<T, SELF : Table<T, SELF>>(
    private val clazz: Class<T>
) {

    protected inline fun <reified V> column(name: String): ColumnBuilder<V, SELF> {
        return ColumnBuilder(name, V::class.java)
    }

    abstract fun getName(): String

    abstract fun getColumns(): List<Column<*, SELF>>

    fun getPrimaryKey(): PrimaryKey {
        val pkColumns = getColumns().filter { it.primaryKey == true }

        return when (pkColumns.size) {
            0 -> throw IllegalStateException("No primary key defined")
            1 -> PrimaryKey.Single(pkColumns.first())
            else -> PrimaryKey.Composite(pkColumns)
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun toEntity(rs: ResultSet): T? {
        val columns = getColumns()

        val constructor = Class.forName(clazz.name).kotlin.primaryConstructor
        if (constructor != null) {
            val args = constructor.parameters.associateWith { param ->
                val column = columns.find { it.name == param.name }
                    ?: throw IllegalArgumentException("No column info for constructor param '${param.name}'.")
                rs.getValue(column.name, column.type)
            }
            return constructor.callBy(args) as T?
        }

        val instance = clazz.getDeclaredConstructor().newInstance()

        columns.forEach { column ->
            val value = rs.getValue(column.name, column.type)

            val setterName = "set" + column.name.replaceFirstChar { it.uppercaseChar() }
            val setter: Method? = try {
                clazz.getMethod(setterName, column.type)
            } catch (e: NoSuchMethodException) {
                null
            }

            if (setter != null) {
                setter.invoke(instance, value)
            } else {
                val field = clazz.getDeclaredField(column.name)
                field.isAccessible = true
                field.set(instance, value)
            }
        }

        return instance
    }

    // TODO: Move this to formatters, that are dialect runtime aware.
    @Suppress("UNCHECKED_CAST")
    fun <T> ResultSet.getValue(columnName: String, clazz: Class<T>): T? {
        return when (clazz) {
            String::class.java -> getString(columnName) as T?
            Int::class.java, java.lang.Integer::class.java -> {
                val intVal = getInt(columnName)
                if (wasNull()) null else intVal as T
            }

            Long::class.java, java.lang.Long::class.java -> {
                val longVal = getLong(columnName)
                if (wasNull()) null else longVal as T
            }

            Double::class.java, java.lang.Double::class.java -> {
                val doubleVal = getDouble(columnName)
                if (wasNull()) null else doubleVal as T
            }

            Boolean::class.java, java.lang.Boolean::class.java -> {
                val boolVal = getBoolean(columnName)
                if (wasNull()) null else boolVal as T
            }

            else -> getObject(columnName) as T?
        }
    }


}