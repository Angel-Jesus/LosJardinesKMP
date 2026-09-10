package com.pe.losjardines.repository.firestore.mapper

import com.pe.losjardines.firebase.firestore.model.RoomStateNetwork
import com.pe.losjardines.domain.model.Room

fun RoomStateNetwork.toData(): Room = Room(this.room, this.price, this.state)