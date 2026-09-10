package com.pe.losjardines.repository.db.mapper

import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.model.TypeRoom
import compelosjardinescache.Countries
import compelosjardinescache.Reason_travel
import compelosjardinescache.Regions
import compelosjardinescache.Type_room

fun Regions.toDomain(): Region = Region(id = this.id, name = this.name)

fun Countries.toDomain(): Country = Country(id = this.id, name = this.name)

fun Reason_travel.toDomain(): TravelReason = TravelReason(id = this.id, code = this.code, description = this.description)

fun Type_room.toDomain(): TypeRoom = TypeRoom(code = this.code, description = this.description.orEmpty())