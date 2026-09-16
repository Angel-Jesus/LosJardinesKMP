`This is a Kotlin Multiplatform project targeting Android, iOS, Desktop.

* `/composeApp` is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - `commonMain` is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    `iosMain` would be the right folder for such calls.

* `/iosApp` contains iOS applications. Even if you’re sharing your UI with Compose Multiplatform, 
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.


## Generar el ejecutable de Windows

El instalador de Windows solo se puede generar **desde una computadora con Windows**: `jpackage` no compila de forma cruzada.

### Requisitos (una sola vez)

1. **JDK 17 o 21 completo**, por ejemplo [Eclipse Temurin](https://adoptium.net/). Tiene que incluir `jpackage.exe` en su carpeta `bin`.
   El JDK que trae Android Studio (JBR) **no** incluye `jpackage`, así que no sirve para empaquetar.
2. Variable de entorno `JAVA_HOME` apuntando a ese JDK, por ejemplo `C:\Program Files\Eclipse Adoptium\jdk-17.0.x-hotspot`.
3. **Android SDK** instalado (Android Studio lo instala). Gradle lo necesita para configurar el proyecto aunque solo se empaquete desktop.
4. Archivo `local.properties` en la raíz del proyecto. No está en git, así que hay que crearlo:

   ```properties
   sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
   PROJECT_ID=...
   APPLICATION_ID=...
   API_KEY=...
   ```

   Si faltan `PROJECT_ID`, `APPLICATION_ID` o `API_KEY`, el ejecutable se genera igual pero **no podrá conectarse a Firebase**.

WiX Toolset, que usa `jpackage` para crear instaladores en Windows, lo descarga el plugin de Compose automáticamente.

### Comandos

Desde una terminal (CMD o PowerShell) en la raíz del proyecto:

```bat
gradlew.bat :composeApp:packageExe
```

o, para un instalador `.msi`:

```bat
gradlew.bat :composeApp:packageMsi
```

El instalador queda en `composeApp\build\compose\binaries\main\exe\` (o `\msi\`). Instala **LosJardines** en la cuenta del usuario, sin pedir permisos de administrador, y crea acceso directo y entrada en el menú Inicio.

Para probar la app empaquetada sin instalarla:

```bat
gradlew.bat :composeApp:runDistributable
```

### Nueva versión

Sube `packageVersion` en `composeApp/build.gradle.kts` (formato `MAYOR.MENOR.BUILD`) antes de generar el instalador. **No cambies `upgradeUuid`**: es lo que permite que Windows instale la versión nueva como actualización de la anterior.

### Si la app funciona desde el IDE pero no instalada

Casi siempre falta un módulo del JDK en el runtime empaquetado. Ejecuta:

```bat
gradlew.bat :composeApp:suggestRuntimeModules
```

y agrega los módulos que sugiera a `modules(...)` en `nativeDistributions`.

## Arquitectura

La estructura modular, las capas, el flujo de dependencias y las decisiones de diseño están documentadas en [ARCHITECTURE.md](ARCHITECTURE.md).

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…