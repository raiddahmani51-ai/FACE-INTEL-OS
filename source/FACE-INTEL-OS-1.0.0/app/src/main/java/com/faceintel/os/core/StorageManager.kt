package com.faceintel.os.core

import java.io.File

class StorageManager(private val root: File) {
    private fun safeFile(path: String): File? {
        if (path.isBlank()) return null
        val base = root.canonicalFile
        val target = File(base, path).canonicalFile
        return if (target.path.startsWith(base.path + File.separator)) target else null
    }

    @Synchronized
    fun write(path: String, content: String): Boolean = try {
        val file = safeFile(path) ?: return false
        file.parentFile?.mkdirs()
        file.writeText(content)
        true
    } catch (_: Exception) { false }

    @Synchronized
    fun read(path: String): String? = try {
        val file = safeFile(path) ?: return null
        if (file.isFile) file.readText() else null
    } catch (_: Exception) { null }

    @Synchronized
    fun delete(path: String): Boolean = try {
        val file = safeFile(path) ?: return false
        file.isFile && file.delete()
    } catch (_: Exception) { false }

    @Synchronized
    fun list(path: String = ""): List<String> = try {
        val file = if (path.isBlank()) root.canonicalFile else safeFile(path)
        file?.list()?.toList() ?: emptyList()
    } catch (_: Exception) { emptyList() }
}
