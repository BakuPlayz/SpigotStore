package dev.bakuplayz.spigotstore.database.query.postgres

import dev.bakuplayz.spigotstore.database.query.InsertQuery

class InsertQuery<T>(table: String, clazz: Class<T>, private var ifNotExist: Boolean) : InsertQuery<T>(clazz) {

    init {
        query.append("INSERT INTO ").append(table)
    }

    override fun values(instance: T): InsertQuery<T> {
        super.values(instance)
        query.append(if (ifNotExist) " ON CONFLICT (id) DO NOTHING" else "")
        return this
    }

}