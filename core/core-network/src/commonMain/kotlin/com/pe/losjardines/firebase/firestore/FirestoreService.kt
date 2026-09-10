package com.pe.losjardines.firebase.firestore

import com.pe.losjardines.firebase.firestore.model.RegistrationNetwork
import com.pe.losjardines.firebase.firestore.model.ReservationNetwork
import com.pe.losjardines.firebase.firestore.model.RoomStateNetwork
import com.pe.losjardines.firebase.firestore.model.TrashNetwork
import dev.gitlive.firebase.firestore.Direction
import dev.gitlive.firebase.firestore.FirebaseFirestore

class FirestoreService(private val firestore: FirebaseFirestore) {

    suspend fun send(collection: String, registrationNetwork: RegistrationNetwork){
        firestore.collection(collection).document(registrationNetwork.id).set(data = registrationNetwork, merge = true)
    }

    suspend fun sendTrash(trashNetwork: TrashNetwork){
        firestore.collection(FirestoreConstance.TRASH_COLLECTION).document(trashNetwork.id).set(data = trashNetwork, merge = true)
    }

    suspend fun update(collection: String, documentPath: String, data: Map<String, Any>){
        firestore.collection(collection).document(documentPath).update(data)
    }

    suspend fun delete(collection: String, documentPath: String){
        firestore.collection(collection).document(documentPath).delete()
    }

    suspend fun getRoomState(): List<RoomStateNetwork>{
        return firestore.collection(FirestoreConstance.ROOMS_COLLECTION).get().documents.map { it.data<RoomStateNetwork>().copy(room = it.id) }
    }

    suspend fun getRegistrations(
        collection: String,
        dateInit: Long? = null,
        dateLast: Long? = null
    ): List<RegistrationNetwork>{
        return firestore.collection(collection)
            .where {
                if (dateInit == null || dateLast == null) null
                else (FirestoreConstance.DATE_ENTER_FIELD greaterThanOrEqualTo dateInit) and (FirestoreConstance.DATE_ENTER_FIELD lessThanOrEqualTo dateLast)
            }
            .orderBy(FirestoreConstance.DATE_ENTER_FIELD, Direction.DESCENDING)
            .get()
            .documents
            .map { it.data<RegistrationNetwork>().copy(id = it.id) }
    }

    suspend fun sendReservation(reservationNetwork: ReservationNetwork){
        firestore.collection(FirestoreConstance.RESERVATION_COLLECTION).document(reservationNetwork.id).set(data = reservationNetwork, merge = true)
    }

    suspend fun getReservations(): List<ReservationNetwork>{
        return firestore.collection(FirestoreConstance.RESERVATION_COLLECTION)
            .orderBy(FirestoreConstance.DATE_ENTER_FIELD, Direction.DESCENDING)
            .get()
            .documents
            .map { it.data<ReservationNetwork>().copy(id = it.id) }
    }

    suspend fun getReservationsByStatus(
        status: String,
        limit: Long
    ): List<ReservationNetwork>{
        return firestore.collection(FirestoreConstance.RESERVATION_COLLECTION)
            .where{ FirestoreConstance.ATTENTION_STATE_FIELD equalTo status }
            .orderBy(FirestoreConstance.DATE_ENTER_FIELD, Direction.DESCENDING)
            .limit(limit)
            .get()
            .documents
            .map { it.data<ReservationNetwork>().copy(id = it.id) }
    }

    suspend fun getReservation(remoteId: String): ReservationNetwork{
        val snapshot = firestore.collection(FirestoreConstance.RESERVATION_COLLECTION).document(remoteId).get()
        return if(snapshot.exists) snapshot.data<ReservationNetwork>().copy(id = remoteId) else throw Exception("Reservation not found")
    }
}
