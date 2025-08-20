package dev.bakuplayz.spigotstore.persistence.sql.core

class ConnectionManager internal constructor() {

    private var pools: MutableList<ConnectionPool> = ArrayList()

    fun createPool(options: DatabaseOptions): ConnectionPool {
        val pool = ConnectionPool(options)
        pools.add(pool)
        return pool
    }

    fun shutdown() {
        pools.forEach { it.close() }
    }

}