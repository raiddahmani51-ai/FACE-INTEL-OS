package com.faceintel.os.core

data class MemoryAllocation(
    val owner: String,
    val bytes: Long
)

data class MemorySnapshot(
    val capacityBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val allocations: List<MemoryAllocation>
)

class MemoryManager(
    val capacityBytes: Long = 512L * 1024L * 1024L
) {
    private val allocations = mutableMapOf<String, Long>()

    init {
        require(capacityBytes > 0) {
            "Memory capacity must be positive"
        }
    }

    @Synchronized
    fun reserve(owner: String, bytes: Long): Boolean {
        if (owner.isBlank() || bytes <= 0) return false
        if (allocations.containsKey(owner)) return false

        val used = usedBytes()
        if (bytes > capacityBytes - used) return false

        allocations[owner] = bytes
        return true
    }

    @Synchronized
    fun release(owner: String): Boolean {
        return allocations.remove(owner) != null
    }

    @Synchronized
    fun releaseAll(): Long {
        val released = usedBytes()
        allocations.clear()
        return released
    }

    @Synchronized
    fun usedBytes(): Long {
        return allocations.values.sum()
    }

    @Synchronized
    fun freeBytes(): Long {
        return capacityBytes - usedBytes()
    }

    @Synchronized
    fun snapshot(): MemorySnapshot {
        val used = usedBytes()
        val items = allocations
            .map { MemoryAllocation(it.key, it.value) }
            .sortedBy { it.owner }

        return MemorySnapshot(
            capacityBytes = capacityBytes,
            usedBytes = used,
            freeBytes = capacityBytes - used,
            allocations = items
        )
    }
}
