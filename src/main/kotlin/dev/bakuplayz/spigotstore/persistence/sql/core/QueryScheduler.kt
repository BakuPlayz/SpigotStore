package dev.bakuplayz.spigotstore.persistence.sql.core

import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.task.api.TaskContext
import dev.bakuplayz.spigotstore.task.impl.TaskScheduler
import java.sql.Connection
import java.util.concurrent.BlockingQueue
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.atomic.AtomicInteger

class QueryScheduler internal constructor(
    private var connectionPool: ConnectionPool,
    private var taskScheduler: TaskScheduler
) {

    companion object {

        private const val RESTART_WORKERS_INTERVAL = (1000 * 60 * 60).toLong()

        private const val NUM_WORKERS = 2

    }

    private var workers = AtomicInteger();

    private var queuedJobs: BlockingQueue<DatabaseJob> = LinkedBlockingQueue()

    init {
        start()
    }


    /**
     * Checks whether a connection is available for executing queries.
     *
     * @return true if available, false otherwise.
     */
    fun canQuery(): Boolean {
        return connectionPool.isEstablished()
    }


    /**
     * Queues the database job to be executed asynchronously later,
     * inside a worker thread.
     *
     * @param job the job to queue.
     */
    fun queue(job: DatabaseJob) {
        queuedJobs.add(job)
    }


    /**
     * Starts the database worker system. This schedules a repeating task that monitors
     * the current number of workers and restarts them if all have stopped.
     */
    private fun start() {
        taskScheduler.scheduleRepeatingTask({
            if (workers.get() == 0) {
                workers.set(NUM_WORKERS)
                for (i in 0 until NUM_WORKERS) {
                    taskScheduler.runTask({ this.startWorker() }, TaskContext.BACKGROUND)
                }
            }
        }, TaskContext.BUKKIT, 0, RESTART_WORKERS_INTERVAL)
    }


    /**
     * A long-running worker method that continuously takes database jobs
     * from the queue and processes them. If interrupted (typically on shutdown),
     * it stops and updates the active worker count, to make the other restart task
     * aware of having to restart once it reaches zero.
     */
    private fun startWorker() {
        while (true) {
            var connection: Connection? = null
            try {
                val job = queuedJobs.take()
                connection = connectionPool.acquire()
                if (connection != null) job.execute(connection)
            } catch (e: InterruptedException) {
                Log.debug("Database worker is interrupted, stopping.", e)
                Thread.currentThread().interrupt()
                break
            } finally {
                if (connection != null) {
                    connectionPool.release(connection)
                }
            }
        }

        // Make sure we decrement our workers if they crash
        // so that we can handle creation of new workers if
        // all crashed.
        workers.decrementAndGet()
    }


    fun interface DatabaseJob {

        fun execute(connection: Connection)

    }

}