# Reglas de R8 que este módulo aporta a la app que lo consume.

# --- Apache POI (reporte Excel) ---
# XMLBeans carga por nombre las clases de los esquemas OOXML que indican los archivos .xsb; si R8
# las renombra o elimina, abrir o escribir un .xlsx falla solo en el build release.
-keep class org.apache.xmlbeans.** { *; }
-keep class org.apache.poi.schemas.** { *; }
-keep class org.openxmlformats.schemas.** { *; }
-keep class com.microsoft.schemas.** { *; }
-keep class org.etsi.uri.** { *; }
-keep class org.w3.x2000.** { *; }

# POI registra sus fábricas (WorkbookFactory, XSSFFactory) mediante ServiceLoader y reflexión.
-keep class org.apache.poi.** { *; }

# POI registra sus logs con Log4j API, que busca su implementación en tiempo de ejecución.
-keep class org.apache.logging.log4j.** { *; }

# poi-ooxml-lite solo trae los tipos de esquema que POI usa realmente; el resto se referencia
# pero no existe en el jar (tampoco en debug), así que R8 no debe exigirlos.
-dontwarn org.openxmlformats.schemas.**
-dontwarn com.microsoft.schemas.**
-dontwarn org.etsi.uri.**
-dontwarn org.w3.x2000.**

# APIs de escritorio que Android no incluye (POI las usa al manejar imágenes).
-dontwarn java.awt.**
