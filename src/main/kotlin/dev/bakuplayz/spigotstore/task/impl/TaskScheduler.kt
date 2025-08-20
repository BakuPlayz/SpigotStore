package dev.bakuplayz.spigotstore.task.impl

import dev.bakuplayz.spigotstore.SpigotStore
import dev.bakuplayz.spigotstore.common.log.Log
import dev.bakuplayz.spigotstore.task.api.TaskContext
import dev.bakuplayz.spigotstore.task.api.Task
import org.bukkit.Bukkit
import org.bukkit.plugin.Plugin
import org.bukkit.scheduler.BukkitRunnable
import java.util.*
import java.util.concurrent.*

class TaskScheduler internal constructor(
    private val plugin: Plugin = SpigotStore.UsingPlugin.require()
) {

    private val tasks: MutableList<Task> = Collections.synchronizedList(mutableListOf())
    private val asyncExecutor: ExecutorService = Executors.newCachedThreadPool()
    private val scheduler: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()


    /**
     * Schedules a task later using the bukkit schedule. Observe
     * a potential race condition if a task is too quick, then it
     * might be called to be removed before being added.
     *
     * @param task  the task to schedule later.
     * @param ctx the context (synchronous or asynchronous).
     * @param ticks the ticks till it will be called.
     */
    fun scheduleLater(task: Task, ctx: TaskContext, ticks: Long) {
        val job = getJobFor(task)

        when (ctx) {
            TaskContext.BUKKIT -> {
                object : BukkitRunnable() {
                    override fun run() {
                        job.run()
                    }
                }.runTaskLaterAsynchronously(plugin, ticks)
            }

            TaskContext.BACKGROUND -> {
                scheduler.schedule<Future<Runnable>>(
                    { asyncExecutor.submit<Runnable> { job } },
                    ticks * 20, TimeUnit.SECONDS
                )
            }
        }

        tasks.add(task)
    }


    /**
     * Schedules a repeating task later using the bukkit schedule. Observe
     * a potential race condition if a task is too quick, then it
     * might be called to be removed before being added.
     *
     * @param task  the task to schedule later.
     * @param ctx the context (synchronous or asynchronous).
     * @param ticks the ticks till it will be called.
     * @param start the ticks from now to start the repeating task.
     */
    fun scheduleRepeatingTask(task: Task, ctx: TaskContext, start: Long, ticks: Long) {
        val job = getJobFor(task)

        when (ctx) {
            TaskContext.BUKKIT -> {
                object : BukkitRunnable() {
                    override fun run() {
                        job.run()
                    }
                }.runTaskTimerAsynchronously(plugin, start, ticks)
            }

            TaskContext.BACKGROUND -> {
                scheduler.scheduleWithFixedDelay(
                    { asyncExecutor.submit(Callable { job }) },
                    start * 20, ticks * 20, TimeUnit.SECONDS
                )
            }
        }

        tasks.add(task)
    }


    /**
     * Runs a task immediately based on the provided context.
     *
     * @param task the task to execute.
     * @param ctx the context (synchronous or asynchronous).
     */
    fun runTask(task: Task, ctx: TaskContext) {
        val job = getJobFor(task)

        when (ctx) {
            TaskContext.BUKKIT -> {
                object : BukkitRunnable() {
                    override fun run() {
                        job.run()
                    }
                }.runTask(plugin)
            }

            TaskContext.BACKGROUND -> {
                asyncExecutor.submit(job)
            }
        }
    }


    /**
     * Cleans up all the tasks that inherit from the CleanupTask.
     */
    fun shutdown() {
        Bukkit.getScheduler().cancelTasks(plugin)
        scheduler.shutdown()

        tasks.forEach { task ->
            if (task.shouldRunOnCleanup()) {
                try {
                    task.run()
                } catch (e: Exception) {
                    Log.debug("Failed to run task.", e)
                }
            }
        }

        tasks.clear()
    }


    /**
     * Wraps a task in a [Runnable] that handles exception logging and
     * ensures the task is removed from the internal tracking list upon completion.
     *
     * @param task the task to wrap
     * @return a [Runnable] ready for execution
     */
    private fun getJobFor(task: Task): Runnable {
        return Runnable {
            try {
                task.run()
            } catch (e: Exception) {
                Log.debug("Failed to run task.", e)
            } finally {
                tasks.remove(task)
            }
        }
    }

}