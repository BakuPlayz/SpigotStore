package dev.bakuplayz.spigotstore.persistence.sql.api.column

import dev.bakuplayz.spigotstore.persistence.sql.api.Table
import dev.bakuplayz.spigotstore.persistence.sql.api.keys.ForeignKey
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties

/**
 * Builder class for constructing instances of [Column]. Provides a fluent API
 * for setting column metadata such as type, constraints, defaults, and relationships.
 *
 * @param V The Kotlin/Java type of the column.
 * @property name The name of the column.
 * @property type The Java class representing the SQL type.
 */
class ColumnBuilder<V, TABLE : Table<*, TABLE>>(
    private val name: String,
    private val type: Class<V>,
) {
    private var mSize: Int? = null
    private var mPrecision: Int? = null
    private var mScale: Int? = null
    private var mDefaultValue: V? = null
    private var mNotNull: Boolean? = null
    private var mUnique: Boolean? = null
    private var mPrimaryKey: Boolean? = null
    private var mAutoIncrement: Boolean? = null
    private var mComment: String? = null
    private var mConstraint: String? = null
    private var mGenerated: GeneratedColumn? = null
    private var mForeignKey: ForeignKey? = null
    private var mExtractor: ((Any) -> V)? = null


    /**
     * Sets the column's size (e.g., for VARCHAR).
     * @param size The maximum size of the column.
     * @return This builder for chaining.
     */
    fun size(size: Int): ColumnBuilder<V, TABLE> {
        this.mSize = size
        return this
    }

    /**
     * Sets the column's precision (total number of digits for numeric types).
     * @param precision The precision value.
     * @return This builder for chaining.
     */
    fun precision(precision: Int): ColumnBuilder<V, TABLE> {
        this.mPrecision = precision
        return this
    }

    /**
     * Sets the column's scale (number of digits to the right of the decimal point).
     * @param scale The scale value.
     * @return This builder for chaining.
     */
    fun scale(scale: Int): ColumnBuilder<V, TABLE> {
        this.mScale = scale
        return this
    }

    /**
     * Sets the default value for the column.
     * @param defaultValue The default value.
     * @return This builder for chaining.
     */
    fun defaultValue(defaultValue: V?): ColumnBuilder<V, TABLE> {
        this.mDefaultValue = defaultValue
        return this
    }

    /**
     * Marks the column as NOT NULL.
     * @param notNull True if the column must not be null.
     * @return This builder for chaining.
     */
    fun notNull(notNull: Boolean): ColumnBuilder<V, TABLE> {
        this.mNotNull = notNull
        return this
    }

    /**
     * Adds a UNIQUE constraint to the column.
     * @param unique True if the column must be unique.
     * @return This builder for chaining.
     */
    fun unique(unique: Boolean): ColumnBuilder<V, TABLE> {
        this.mUnique = unique
        return this
    }

    /**
     * Marks the column as a primary key.
     * @param isPrimary True if this column is a primary key.
     * @return This builder for chaining.
     */
    fun primaryKey(isPrimary: Boolean): ColumnBuilder<V, TABLE> {
        this.mPrimaryKey = isPrimary
        return this
    }

    /**
     * Marks the column as auto-incrementing.
     * @param autoIncrement True if the column auto-increments.
     * @return This builder for chaining.
     */
    fun autoIncrement(autoIncrement: Boolean): ColumnBuilder<V, TABLE> {
        this.mAutoIncrement = autoIncrement
        return this
    }

    /**
     * Sets an optional comment for the column.
     * @param comment A human-readable comment.
     * @return This builder for chaining.
     */
    fun comment(comment: String): ColumnBuilder<V, TABLE> {
        this.mComment = comment
        return this
    }

    /**
     * Adds a raw SQL constraint string.
     * @param constraint The raw constraint.
     * @return This builder for chaining.
     */
    fun constraint(constraint: String): ColumnBuilder<V, TABLE> {
        this.mConstraint = constraint
        return this
    }

    /**
     * Marks the column as generated (computed).
     * @param generated A [GeneratedColumn] describing the generation logic.
     * @return This builder for chaining.
     */
    fun generated(generated: GeneratedColumn): ColumnBuilder<V, TABLE> {
        this.mGenerated = generated
        return this
    }

    /**
     * Sets a foreign key reference for the column.
     * @param foreignKey The foreign key constraint metadata.
     * @return This builder for chaining.
     */
    fun foreignKey(foreignKey: ForeignKey): ColumnBuilder<V, TABLE> {
        this.mForeignKey = foreignKey
        return this
    }

    /**
     * Binds the column to a property reference for value extraction from entities.
     *
     * @param E The entity type containing the property.
     * @param prop The property reference.
     * @return This builder for chaining.
     */
    @Suppress("UNCHECKED_CAST")
    fun <E> from(prop: KProperty1<E, V>): ColumnBuilder<V, TABLE> {
        this.mExtractor = { entity -> prop.get(entity as E) }
        return this
    }

    /**
     * Builds and returns the [Column] instance with the configured properties.
     * Automatically infers an extractor if none was provided.
     *
     * @return A fully constructed [Column] instance.
     * @throws IllegalStateException If no extractor is found and the property is missing on the entity.
     */
    @Suppress("UNCHECKED_CAST")
    fun build(): Column<V, TABLE> {
        if (mExtractor == null) {
            mExtractor = { entity ->
                val kClass = entity::class
                val prop = kClass.memberProperties.find { it.name == name }
                    ?: throw IllegalStateException("Property '$name' not found on ${kClass.simpleName}.")
                prop.getter.call(entity) as V
            }
        }

        return Column(
            name,
            type,
            size = mSize ?: -1,
            precision = mPrecision ?: -1,
            scale = mScale ?: -1,
            default = mDefaultValue,
            notNull = mNotNull ?: false,
            unique = mUnique ?: false,
            primaryKey = mPrimaryKey ?: false,
            autoIncrement = mAutoIncrement ?: false,
            comment = mComment,
            constraint = mConstraint,
            generated = mGenerated,
            foreignKey = mForeignKey
        )
    }
}