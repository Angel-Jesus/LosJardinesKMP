package com.pe.losjardines.presentation.content.utils

import com.pe.losjardines.utils.files.PlatformFile
import com.pe.losjardines.utils.files.PlatformInputStream
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataWithContentsOfFile

actual class ExcelTemplateProvider actual constructor(){
    actual fun openTemplate(fileName: String): PlatformInputStream {
        val path = NSBundle.mainBundle.pathForResource(
            name = fileName.substringBeforeLast('.'),
            ofType = fileName.substringAfterLast('.', missingDelimiterValue = "")
        ) ?: error("No se encontró la plantilla $fileName en el bundle de la app")

        val data = NSData.dataWithContentsOfFile(path) ?: error("No se pudo leer la plantilla $fileName")
        return PlatformInputStream(data)
    }

    actual fun outputFile(fileName: String): PlatformFile {
        val documents = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
            .firstOrNull() as? String
            ?: error("No se encontró la carpeta Documents de la app")
        return PlatformFile("$documents/$fileName")
    }
}
