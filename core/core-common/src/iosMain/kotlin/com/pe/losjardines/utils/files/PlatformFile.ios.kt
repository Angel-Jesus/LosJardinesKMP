package com.pe.losjardines.utils.files

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.create
import platform.Foundation.writeToFile

actual class PlatformFile(actual val path: String) {
    actual val name: String get() = path.substringAfterLast('/')
    actual fun exists(): Boolean = NSFileManager.defaultManager.fileExistsAtPath(path)
    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    fun writeBytes(bytes: ByteArray) {
        val directory = path.substringBeforeLast('/', missingDelimiterValue = "")
        if (directory.isNotEmpty()) {
            NSFileManager.defaultManager.createDirectoryAtPath(
                path = directory,
                withIntermediateDirectories = true,
                attributes = null,
                error = null
            )
        }

        val data = bytes.usePinned { pinned ->
            NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
        }
        check(data.writeToFile(path, atomically = true)) { "No se pudo escribir el archivo $path" }
    }
}
