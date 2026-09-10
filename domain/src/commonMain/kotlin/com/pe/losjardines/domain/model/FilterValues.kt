package com.pe.losjardines.domain.model

data class FilterValues(
    val month: String,
    val year: String,
    val searchDni: String? = null
)
