package com.pe.losjardines.domain.model

data class Registration(
    val collection: String,
    val id: Long? = null,
    val remoteId: String = "",
    val country: String,
    val dateEnter: String,
    val dateExit: String,
    val fee: String,
    val name: String,
    val sex: String,
    val typeDocument: String,
    val numberDocument: String,
    val observation: String = "",
    val reasonTravel: String,
    val region: String,
    val typeRoom: String,
    val room: String,
    val companions: List<String> = emptyList()
)
