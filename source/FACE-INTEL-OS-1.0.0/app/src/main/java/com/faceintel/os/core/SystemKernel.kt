package com.faceintel.os.core

import java.io.File

data class KernelSnapshot(
    val systemName: String,
    val version: String,
    val initialized: Boolean,
    val running: Boolean,
    val diagnostics: DiagnosticReport,
    val memory: MemorySnapshot,
    val processCount: Int,
    val threadCount: Int,
    val appCount: Int,
    val eventListenerCount: Int
)

class SystemKernel(
    storageRoot: File,
    val core: CoreEngine = CoreEngine(),
    val memory: MemoryManager = MemoryManager(),
    val processes: ProcessManager = ProcessManager(),
    val threads: ThreadManager = ThreadManager(),
    val permissions: PermissionManager = PermissionManager(),
    val settings: SystemSettings = SystemSettings(),
    val storage: StorageManager = StorageManager(storageRoot),
    val apps: AppManager = AppManager(),
    val security: SecurityManager = SecurityManager(),
    val updates: UpdateManager = UpdateManager(),
    val network: NetworkManager = NetworkManager(),
    val battery: BatteryManager = BatteryManager(),
    val events: EventManager = EventManager()
) {
    private var initialized = false
    private var running = false

    private val moduleNames = listOf(
        "memory", "processes", "threads", "permissions",
        "settings", "storage", "apps", "security",
        "updates", "network", "battery", "events"
    )

    @Synchronized
    fun initialize(): Boolean {
        if (initialized) return true

        for (module in moduleNames) {
            val registered = core.registerService(
                module,
                object : FaceIntelService {
                    override fun onStart() {
                        events.publish("kernel.module.started", module)
                    }

                    override fun onStop() {
                        events.publish("kernel.module.stopped", module)
                    }
                }
            )

            if (!registered) return false
        }

        initialized = true
        events.publish("kernel.initialized", core.version)
        return true
    }

    @Synchronized
    fun start(): Boolean {
        if (!initialize()) return false
        if (running) return true

        val started = mutableListOf<String>()

        for (module in moduleNames) {
            if (!core.startService(module)) {
                started.asReversed().forEach { core.stopService(it) }
                events.publish("kernel.start.failed", module)
                return false
            }
            started.add(module)
        }

        running = true
        events.publish("kernel.started", core.version)
        return true
    }

    @Synchronized
    fun stop(): Boolean {
        if (!running) return false

        var success = true

        moduleNames.asReversed().forEach { module ->
            if (!core.stopService(module)) success = false
        }

        running = false
        events.publish("kernel.stopped", core.version)
        return success
    }

    @Synchronized
    fun snapshot(): KernelSnapshot {
        return KernelSnapshot(
            systemName = core.systemName,
            version = core.version,
            initialized = initialized,
            running = running,
            diagnostics = SystemDiagnostics(core).runCheck(),
            memory = memory.snapshot(),
            processCount = processes.getAll().size,
            threadCount = threads.getAll().size,
            appCount = apps.getAll().size,
            eventListenerCount = moduleNames.sumOf {
                events.listenerCount(it)
            }
        )
    }
}
