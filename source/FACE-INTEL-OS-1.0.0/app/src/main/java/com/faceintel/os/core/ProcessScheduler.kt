package com.faceintel.os.core

enum class ProcessPriority(val rank: Int) {
    LOW(1),
    NORMAL(2),
    HIGH(3),
    CRITICAL(4)
}

data class ScheduledTask(
    val processId: String,
    val priority: ProcessPriority,
    val sequence: Long
)

class ProcessScheduler {
    private val queue = linkedMapOf<String, ScheduledTask>()
    private var nextSequence = 0L

    @Synchronized
    fun enqueue(
        processId: String,
        priority: ProcessPriority = ProcessPriority.NORMAL
    ): Boolean {
        if (processId.isBlank() || queue.containsKey(processId)) return false

        queue[processId] = ScheduledTask(
            processId,
            priority,
            nextSequence++
        )
        return true
    }

    @Synchronized
    fun next(): ScheduledTask? {
        val selected = queue.values
            .sortedWith(
                compareByDescending<ScheduledTask> { it.priority.rank }
                    .thenBy { it.sequence }
            )
            .firstOrNull() ?: return null

        queue.remove(selected.processId)
        return selected
    }

    @Synchronized
    fun cancel(processId: String): Boolean {
        return queue.remove(processId) != null
    }

    @Synchronized
    fun peek(): ScheduledTask? {
        return queue.values
            .sortedWith(
                compareByDescending<ScheduledTask> { it.priority.rank }
                    .thenBy { it.sequence }
            )
            .firstOrNull()
    }

    @Synchronized
    fun size(): Int = queue.size

    @Synchronized
    fun getAll(): List<ScheduledTask> = queue.values.toList()
}
