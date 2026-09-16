package com.pe.losjardines.utils.files

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.posix.memcpy

actual class PlatformInputStream(private val bytes: ByteArray) {

    @OptIn(ExperimentalForeignApi::class)
    constructor(data: NSData) : this(
        ByteArray(data.length.toInt()).apply {
            if (isNotEmpty()) usePinned { memcpy(it.addressOf(0), data.bytes, data.length) }
        }
    )

    actual fun readBytes(): ByteArray = bytes
    actual fun close() = Unit
}
