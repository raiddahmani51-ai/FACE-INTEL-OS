package com.faceintel.os.core

data class CrashRecord(
    val id: Long,
    val appId: String,
    val message: String,
    val timestampMillis: Long,
    val recovered: Boolean = false
)

class CrashReporter {
    private val records = mutableListOf<CrashRecord>()
    private var nextId = 1L

    @Synchronized
    fun record(appId: String, message: String): CrashRecord? {
        if (appId.isBlank() || message.isBlank()) return null
        val record = CrashRecord(
            id = nextId++,
            appId = appId,
            message = message,
            timestampMillis = System.currentTimeMillis()
        )
        records.add(record)
        return record
    }

    @Synchronized
    fun markRecovered(id: Long): Boolean {
        val index = records.indexOfFirst { it.id == id }
        if (index < 0 || records[index].recovered) return false
        records[index] = records[index].copy(recovered = true)
        return true
    }

    @Synchronized
    fun get(id: Long): CrashRecord? = records.firstOrNull { it.id == id }

    @Synchronized
    fun latestForApp(appId: String): CrashRecord? =
        records.lastOrNull { it.appId == appId }

    @Synchronized
    fun getAll(): List<CrashRecord> = records.toList()
}
