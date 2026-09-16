package com.pe.losjardines.utils.files.xlsx

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UByteVar
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.sizeOf
import kotlinx.cinterop.toKString
import kotlinx.cinterop.usePinned
import platform.zlib.Z_DEFAULT_COMPRESSION
import platform.zlib.Z_DEFAULT_STRATEGY
import platform.zlib.Z_DEFLATED
import platform.zlib.Z_FINISH
import platform.zlib.crc32
import platform.zlib.deflate
import platform.zlib.deflateEnd
import platform.zlib.deflateInit2_
import platform.zlib.inflate
import platform.zlib.inflateEnd
import platform.zlib.inflateInit2_
import platform.zlib.z_stream
import platform.zlib.zlibVersion

/** Archivo dentro de un ZIP, ya descomprimido. */
internal class ZipEntry(val name: String, val data: ByteArray)

/**
 * Lectura y escritura de archivos ZIP (un .xlsx es un ZIP con XML) usando la zlib del sistema.
 * Cubre el formato que usa Excel: entradas sin comprimir o con deflate, sin cifrado ni ZIP64.
 */
@OptIn(ExperimentalForeignApi::class)
internal object ZipArchive {

    private const val LOCAL_HEADER_SIGNATURE = 0x04034b50
    private const val CENTRAL_HEADER_SIGNATURE = 0x02014b50
    private const val END_OF_CENTRAL_DIRECTORY_SIGNATURE = 0x06054b50

    private const val METHOD_STORED = 0
    private const val METHOD_DEFLATED = 8

    // zlib: windowBits negativo = deflate "crudo", sin cabecera zlib, que es lo que usa ZIP.
    private const val RAW_DEFLATE_WINDOW_BITS = -15
    private const val DEFAULT_MEM_LEVEL = 8
    private const val Z_OK = 0
    private const val Z_STREAM_END = 1

    // Fecha fija (1 de enero de 1980, la mínima de ZIP) para que el resultado sea reproducible.
    private const val DOS_TIME = 0
    private const val DOS_DATE = (1 shl 5) or 1

    fun read(zip: ByteArray): List<ZipEntry> {
        val endOffset = findEndOfCentralDirectory(zip)
        val entryCount = zip.readShort(endOffset + 10)
        var offset = zip.readInt(endOffset + 16)

        return List(entryCount) {
            require(zip.readInt(offset) == CENTRAL_HEADER_SIGNATURE) { "Directorio central del ZIP inválido" }

            val flags = zip.readShort(offset + 8)
            val method = zip.readShort(offset + 10)
            val expectedCrc = zip.readInt(offset + 16)
            val compressedSize = zip.readInt(offset + 20)
            val uncompressedSize = zip.readInt(offset + 24)
            val nameLength = zip.readShort(offset + 28)
            val extraLength = zip.readShort(offset + 30)
            val commentLength = zip.readShort(offset + 32)
            val localHeaderOffset = zip.readInt(offset + 42)
            val name = zip.decodeToString(offset + 46, offset + 46 + nameLength)

            require(flags and 0x1 == 0) { "El ZIP contiene entradas cifradas: $name" }
            require(zip.readInt(localHeaderOffset) == LOCAL_HEADER_SIGNATURE) { "Cabecera local inválida: $name" }

            val dataStart = localHeaderOffset + 30 +
                    zip.readShort(localHeaderOffset + 26) +
                    zip.readShort(localHeaderOffset + 28)
            val compressed = zip.copyOfRange(dataStart, dataStart + compressedSize)

            val data = when (method) {
                METHOD_STORED -> compressed
                METHOD_DEFLATED -> inflateRaw(compressed, uncompressedSize)
                else -> error("Método de compresión $method no soportado: $name")
            }
            check(crc32Of(data) == expectedCrc) { "CRC inválido en la entrada $name" }

            offset += 46 + nameLength + extraLength + commentLength
            ZipEntry(name, data)
        }
    }

    fun write(entries: List<ZipEntry>): ByteArray {
        val output = ByteBuilder()
        val centralDirectory = ByteBuilder()

        entries.forEach { entry ->
            val name = entry.name.encodeToByteArray()
            val crc = crc32Of(entry.data)
            val deflated = deflateRaw(entry.data)
            // Si comprimir no reduce el tamaño, se guarda tal cual.
            val (method, payload) = if (deflated.size < entry.data.size) {
                METHOD_DEFLATED to deflated
            } else {
                METHOD_STORED to entry.data
            }
            val localHeaderOffset = output.size

            output.apply {
                int(LOCAL_HEADER_SIGNATURE)
                short(20)                     // versión necesaria para extraer
                short(0)                      // flags
                short(method)
                short(DOS_TIME)
                short(DOS_DATE)
                int(crc)
                int(payload.size)
                int(entry.data.size)
                short(name.size)
                short(0)                      // longitud del campo extra
                bytes(name)
                bytes(payload)
            }

            centralDirectory.apply {
                int(CENTRAL_HEADER_SIGNATURE)
                short(20)                     // versión que lo creó
                short(20)                     // versión necesaria para extraer
                short(0)
                short(method)
                short(DOS_TIME)
                short(DOS_DATE)
                int(crc)
                int(payload.size)
                int(entry.data.size)
                short(name.size)
                short(0)                      // campo extra
                short(0)                      // comentario
                short(0)                      // número de disco
                short(0)                      // atributos internos
                int(0)                        // atributos externos
                int(localHeaderOffset)
                bytes(name)
            }
        }

        val centralDirectoryOffset = output.size
        output.bytes(centralDirectory.toByteArray())
        output.apply {
            int(END_OF_CENTRAL_DIRECTORY_SIGNATURE)
            short(0)
            short(0)
            short(entries.size)
            short(entries.size)
            int(centralDirectory.size)
            int(centralDirectoryOffset)
            short(0)
        }
        return output.toByteArray()
    }

    private fun findEndOfCentralDirectory(zip: ByteArray): Int {
        // El registro final mide 22 bytes y puede ir seguido de un comentario de hasta 65535 bytes.
        val lowest = maxOf(0, zip.size - 22 - 0xFFFF)
        for (offset in zip.size - 22 downTo lowest) {
            if (zip.readInt(offset) == END_OF_CENTRAL_DIRECTORY_SIGNATURE) return offset
        }
        error("El archivo no es un ZIP válido")
    }

    private fun crc32Of(data: ByteArray): Int {
        if (data.isEmpty()) return 0
        return data.usePinned {
            crc32(0u, it.addressOf(0).reinterpret<UByteVar>(), data.size.convert()).toInt()
        }
    }

    private fun inflateRaw(compressed: ByteArray, uncompressedSize: Int): ByteArray {
        val output = ByteArray(uncompressedSize)
        if (uncompressedSize == 0) return output

        memScoped {
            val stream = alloc<z_stream>()
            check(inflateInit2_(stream.ptr, RAW_DEFLATE_WINDOW_BITS, zlibVersion()?.toKString(), sizeOf<z_stream>().toInt()) == Z_OK) {
                "No se pudo iniciar la descompresión"
            }
            try {
                compressed.usePinned { input ->
                    output.usePinned { out ->
                        stream.next_in = if (compressed.isEmpty()) null else input.addressOf(0).reinterpret()
                        stream.avail_in = compressed.size.convert()
                        stream.next_out = out.addressOf(0).reinterpret()
                        stream.avail_out = output.size.convert()
                        check(inflate(stream.ptr, Z_FINISH) == Z_STREAM_END) { "Datos comprimidos inválidos" }
                    }
                }
            } finally {
                inflateEnd(stream.ptr)
            }
        }
        return output
    }

    private fun deflateRaw(data: ByteArray): ByteArray {
        if (data.isEmpty()) return data
        // Cota superior holgada del tamaño comprimido para datos que no se pueden reducir.
        val buffer = ByteArray(data.size + data.size / 1000 + 64)
        var written = 0

        memScoped {
            val stream = alloc<z_stream>()
            check(
                deflateInit2_(
                    stream.ptr,
                    Z_DEFAULT_COMPRESSION,
                    Z_DEFLATED,
                    RAW_DEFLATE_WINDOW_BITS,
                    DEFAULT_MEM_LEVEL,
                    Z_DEFAULT_STRATEGY,
                    zlibVersion()?.toKString(),
                    sizeOf<z_stream>().toInt()
                ) == Z_OK
            ) { "No se pudo iniciar la compresión" }
            try {
                data.usePinned { input ->
                    buffer.usePinned { out ->
                        stream.next_in = input.addressOf(0).reinterpret()
                        stream.avail_in = data.size.convert()
                        stream.next_out = out.addressOf(0).reinterpret()
                        stream.avail_out = buffer.size.convert()
                        check(deflate(stream.ptr, Z_FINISH) == Z_STREAM_END) { "No se pudo comprimir" }
                        written = stream.total_out.toInt()
                    }
                }
            } finally {
                deflateEnd(stream.ptr)
            }
        }
        return buffer.copyOf(written)
    }

    private fun ByteArray.readShort(offset: Int): Int =
        (this[offset].toInt() and 0xFF) or ((this[offset + 1].toInt() and 0xFF) shl 8)

    private fun ByteArray.readInt(offset: Int): Int =
        readShort(offset) or (readShort(offset + 2) shl 16)

    /** Acumula bytes en little-endian, el orden que usa el formato ZIP. */
    private class ByteBuilder {
        private var buffer = ByteArray(64 * 1024)
        var size = 0
            private set

        fun short(value: Int) {
            ensure(2)
            buffer[size++] = value.toByte()
            buffer[size++] = (value shr 8).toByte()
        }

        fun int(value: Int) {
            short(value and 0xFFFF)
            short((value ushr 16) and 0xFFFF)
        }

        fun bytes(value: ByteArray) {
            ensure(value.size)
            value.copyInto(buffer, size)
            size += value.size
        }

        fun toByteArray(): ByteArray = buffer.copyOf(size)

        private fun ensure(extra: Int) {
            if (size + extra > buffer.size) {
                buffer = buffer.copyOf(maxOf(buffer.size * 2, size + extra))
            }
        }
    }
}
