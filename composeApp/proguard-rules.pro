# Reglas de R8 para el build release de Android.
# Las reglas de cada librería de terceros usada por un módulo viven en el `consumer-rules.pro`
# de ese módulo; aquí solo va lo que pertenece a la app.

# Conserva nombres de archivo y números de línea en los stack traces. Play Console los
# desofusca con el mapping que AGP incluye dentro del .aab.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
