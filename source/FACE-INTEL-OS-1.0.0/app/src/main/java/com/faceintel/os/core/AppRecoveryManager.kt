package com.faceintel.os.core

class AppRecoveryManager(
    private val lifecycle: AppLifecycleManager,
    private val reporter: CrashReporter,
    private val maxAttempts: Int = 3
) {
    private val attempts = mutableMapOf<String, Int>()

    init {
        require(maxAttempts >= 0) { "maxAttempts cannot be negative" }
    }

    @Synchronized
    fun handleCrash(appId: String, message: String): Boolean {
        if (appId.isBlank() || message.isBlank()) return false

        val record = reporter.record(appId, message) ?: return false
        lifecycle.crash(appId)

        val used = attempts[appId] ?: 0
        if (used >= maxAttempts) return false

        attempts[appId] = used + 1
        val recovered = lifecycle.recoverAfterCrash(appId)

        if (recovered) reporter.markRecovered(record.id)
        return recovered
    }

    @Synchronized
    fun attemptsFor(appId: String): Int = attempts[appId] ?: 0

    @Synchronized
    fun resetAttempts(appId: String) {
        if (appId.isNotBlank()) attempts.remove(appId)
    }
}
