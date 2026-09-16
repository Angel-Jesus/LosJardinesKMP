package com.pe.losjardines

import com.google.firebase.FirebasePlatform
import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.FileSystems
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.attribute.PosixFilePermissions
import java.util.Properties

internal class FileFirebasePlatform(
    private val directory: File = appDataDirectory()
) : FirebasePlatform() {

    private val file = File(directory, "firebase.properties")

    private val properties = Properties().apply {
        runCatching {
            if (file.exists()) {
                // Corrige permisos de archivos creados por versiones anteriores.
                restrictToOwner(directory.toPath(), isDirectory = true)
                restrictToOwner(file.toPath(), isDirectory = false)
                file.inputStream().use { load(it) }
            }
        }.onFailure { println("message: no se pudo leer ${file.absolutePath}: ${it.message}") }
    }

    @Synchronized
    override fun store(key: String, value: String) {
        properties.setProperty(key, value)
        persist()
    }

    @Synchronized
    override fun retrieve(key: String): String? = properties.getProperty(key)

    @Synchronized
    override fun clear(key: String) {
        properties.remove(key)
        persist()
    }

    override fun log(msg: String) {
        println("message: $msg")
    }

    override fun getDatabasePath(name: String): File = File(directory, name)

    private fun persist() {
        val temp = File(directory, "${file.name}.tmp")
        runCatching {
            directory.mkdirs()
            restrictToOwner(directory.toPath(), isDirectory = true)

            // El archivo guarda el refresh token: se crea ya restringido, antes de escribir nada.
            Files.deleteIfExists(temp.toPath())
            createOwnerOnlyFile(temp.toPath())
            temp.outputStream().use { properties.store(it, null) }

            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        }.onFailure {
            temp.delete()
            println("message: no se pudo guardar ${file.absolutePath}: ${it.message}")
        }
    }
}

// En Windows %APPDATA% ya es accesible solo por la cuenta del usuario; en macOS y Linux los
// archivos se crean legibles por otras cuentas del equipo, así que se restringen al dueño.
private val isPosix = FileSystems.getDefault().supportedFileAttributeViews().contains("posix")

private fun restrictToOwner(path: Path, isDirectory: Boolean) {
    if (!isPosix || !Files.exists(path)) return
    Files.setPosixFilePermissions(path, PosixFilePermissions.fromString(if (isDirectory) "rwx------" else "rw-------"))
}

private fun createOwnerOnlyFile(path: Path) {
    if (isPosix) {
        Files.createFile(path, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")))
    } else {
        Files.createFile(path)
    }
}

private fun appDataDirectory(): File {
    val os = System.getProperty("os.name").orEmpty().lowercase()
    val home = System.getProperty("user.home")

    val base = when {
        os.contains("win") -> System.getenv("APPDATA")?.let(::File) ?: File(home, "AppData/Roaming")
        os.contains("mac") -> File(home, "Library/Application Support")
        else -> System.getenv("XDG_DATA_HOME")?.let(::File) ?: File(home, ".local/share")
    }

    return File(base, "LosJardines")
}
