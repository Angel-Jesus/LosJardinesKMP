package com.pe.losjardines.utils

/**
 * Como obtiene sus datos cada plataforma.
 *
 * Lo resuelve el compilador por target y lo consume unicamente la capa de inyeccion, que con el
 * elige que implementacion de repositorio registrar. Ni el dominio ni la presentacion conocen
 * esta bifurcacion.
 */
enum class DataStrategy {
    /** La base local es la fuente de verdad y la nube se sincroniza en paralelo. */
    LOCAL_FIRST,

    /** Sin copia local de contenido: cada operacion va contra la nube. */
    REMOTE_ONLY
}

expect val platformDataStrategy: DataStrategy
