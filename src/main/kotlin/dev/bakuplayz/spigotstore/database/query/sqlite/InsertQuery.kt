package dev.bakuplayz.spigotstore.database.query.sqlite

import dev.bakuplayz.spigotstore.database.query.InsertQuery

class InsertQuery<T>(table: String, clazz: Class<T>, ifNotExist: Boolean) : InsertQuery<T>(clazz) {

    init {
        query.append("INSERT").append(if (ifNotExist) " OR IGNORE " else " ").append("INTO ").append(table)
    }

}