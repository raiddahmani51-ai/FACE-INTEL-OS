package com.faceintel.os.core

data class StabilityReport(
    val health: SystemHealthReport,
    val recommendations: List<String>
)

class SystemStabilityManager(
    private val monitor: SystemHealthMonitor,
    private val events: EventManager
) {
    private var previousLevel: SystemHealthLevel? = null

    @Synchronized
    fun evaluate(): StabilityReport {
        val health = monitor.inspect()

        val recommendations = buildList {
            if (health.policy.cpuLevel != ResourceAlertLevel.NORMAL) {
                add("راجع العمليات ذات استهلاك المعالج المرتفع")
            }
            if (health.policy.memoryLevel != ResourceAlertLevel.NORMAL) {
                add("راجع تخصيصات الذاكرة قبل تشغيل مهام إضافية")
            }
            if (health.policy.batteryLevel != ResourceAlertLevel.NORMAL) {
                add("قلل المهام غير الضرورية أثناء انخفاض البطارية")
            }
            if (health.diagnostics.failedServices > 0) {
                add("افحص الخدمات الفاشلة وسجل الأخطاء")
            }
            if ("no_running_processes" in health.issues) {
                add("تحقق من سبب توقف جميع العمليات المسجلة")
            }
        }

        if (previousLevel != health.level) {
            events.publish("system.health.changed", health.level.name)
            previousLevel = health.level
        }

        return StabilityReport(health, recommendations)
    }
}
