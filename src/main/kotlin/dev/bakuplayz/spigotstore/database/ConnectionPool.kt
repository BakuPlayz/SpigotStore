package dev.bakuplayz.spigotstore.database

import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import java.util.concurrent.Semaphore
import java.util.*

/**
 * A thread-safe SQL connection pool implementation for managing and reusing
 * a fixed number of database connections.
 *
 * The pool supports acquiring and releasing connections through a semaphore-based
 * system, ensuring a maximum number of active concurrent connections. It blocks
 * on acquire if no connections are currently available and waits until one is
 * released. Connections are initialized on creation and can be fully closed or restarted.
 *
 * @property options the database configuration used to create and manage connections.
 */
class ConnectionPool(private var options: DatabaseOptions) {

    private var connections = initializePool()

    private var connectionsSema = Semaphore(options.maxPoolSize)


    /**
     * Acquires a new connection once it has become available,
     * will sleep the thread while waiting for one or just return
     * one immediately.
     *
     * @return the acquired connection, or null if non-available (which should not happen as it waits).
     *
     * @throws InterruptedException since there is a sema wait.
     */
    @Throws(InterruptedException::class)
    fun acquire(): Connection {
        connectionsSema.acquire()

        synchronized(connections) {
            return connections.poll()
        }
    }


    /**
     * Releases the provided connection back to the pool again.
     *
     * @param connection the connection that is to be released.
     */
    fun release(connection: Connection) {
        try {
            if (connection.isClosed) return
        } catch (e: SQLException) {
            // Log.debug("Could not release an established SQL connection, already closed.", e)
            return
        }

        synchronized(connections) {
            connections.add(connection)
        }

        connectionsSema.release()
    }


    /**
     * Closes all the connections within the pool, waits in all
     * the connections to be closed before closing and removing all
     * connections.
     *
     * @throws InterruptedException since there is a sema wait.
     */
    @Throws(InterruptedException::class)
    fun close() {
        connectionsSema.acquire(options.maxPoolSize)

        synchronized(connections) {
            connections.forEach {
                runCatching {
                    it.close()
                }.onFailure {
                    // Log.debug("Could not close an established SQL connection.", e)
                }
            }
            connections.clear()
        }
    }


    /**
     * Restarts the connection pool by waiting for all active connections
     * to be returned, then closing and discarding all existing connections,
     * and finally reinitializing the pool with fresh connections.
     *
     * This method will block until all permits are acquired, meaning no
     * connections are actively in use. It is thread-safe and intended
     * for full pool recycling (e.g., after a database outage or reset).
     *
     * @throws InterruptedException if the thread is interrupted while waiting
     *         for connections to return to the pool.
     */
    @Throws(InterruptedException::class)
    fun restart() {
        close();
        connections = initializePool()
        connectionsSema.release(options.maxPoolSize)
    }


    /**
     * Checks if there are any established connections.
     *
     * @return true iff any, false otherwise.
     */
    fun isEstablished(): Boolean {
        synchronized(connections) {
            return connections.any { conn ->
                try {
                    conn != null && !conn.isClosed
                } catch (e: SQLException) {
                    false
                }
            }
        }
    }


    /**
     * Initializes the connection pool by creating and storing a number
     * of fresh connections based on the configured maximum pool size.
     *
     * This method is typically called during initial startup or restart
     * of the pool. It uses the internal [connect] method to create each
     * individual connection.
     *
     * @return a new queue of initialized SQL connections.
     */
    private fun initializePool(): Queue<Connection> {
        val pool: Queue<Connection> = LinkedList()

        repeat(options.maxPoolSize) {
            pool.add(connect())
        }

        return pool
    }


    /**
     * Establishes a single SQL connection based on the current
     * configuration options. Handles both SQLite and standard
     * SQL dialects by constructing the correct JDBC connection URL.
     *
     * The connection is established using [tryConnect], with retries
     * handled internally. For SQLite, a simplified path-based URL is used.
     *
     * @return the established SQL connection, or null if connection fails
     *         after the maximum number of retries.
     */
    private fun connect(): Connection? {
        if (options.dialect === DatabaseDialect.SQLITE) {
            return tryConnect("jdbc:sqlite:${options.database}", 3)
        }

        return tryConnect(
            "jdbc:${options.dialect.dialectName}://${options.host}:${options.port}/${options.database}",
            options.username,
            options.password,
            3
        )
    }


    /**
     * Attempts to establish a SQL connection with the given JDBC path and
     * credentials. If the connection fails, the method will retry recursively
     * up to the specified number of attempts.
     *
     * @param path the JDBC connection string.
     * @param username the database username.
     * @param password the database password.
     * @param tries the number of remaining connection attempts.
     * @return the established SQL connection, or null if all attempts fail.
     */
    private fun tryConnect(path: String, username: String, password: String, tries: Int): Connection? {
        if (tries <= 0) {
            return null
        }

        return try {
            DriverManager.getConnection(path, username, password)
        } catch (e: SQLException) {
            /* Log.debug(
                    "Could not establish SQL connection successfully, retrying ({0}/{1}).",
                    options.maxRetries - tries + 1,
                    options.maxRetries
                )*/
            tryConnect(path, username, password, tries - 1)
        }
    }


    /**
     * Attempts to establish a SQL connection using the provided JDBC path
     * (no authentication). Used primarily for SQLite or unauthenticated databases.
     * Will retry recursively up to the specified number of attempts if connection fails.
     *
     * @param path the JDBC connection string.
     * @param tries the number of remaining connection attempts.
     * @return the established SQL connection, or null if all attempts fail.
     */
    private fun tryConnect(path: String, tries: Int): Connection? {
        if (tries <= 0) {
            return null
        }

        return try {
            DriverManager.getConnection(path)
        } catch (e: SQLException) {
            /* Log.debug(
                    "Could not establish SQL connection successfully, retrying ({0}/{1}).",
                     options.maxRetries - tries + 1,
                     options.maxRetries
                )*/
            tryConnect(path, tries - 1)
        }
    }

}