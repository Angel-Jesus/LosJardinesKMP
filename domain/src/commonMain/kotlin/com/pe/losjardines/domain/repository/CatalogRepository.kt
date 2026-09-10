package com.pe.losjardines.domain.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.model.TypeRoom

/** Catalogos maestros que rellenan los desplegables del registro. */
interface CatalogRepository {
    /**
     * Deja los catalogos disponibles para consultarlos. Es idempotente: si ya lo estan no hace
     * nada. Como se obtienen y donde se guardan es asunto de la implementacion.
     */
    suspend fun ensureAvailable()

    suspend fun getCountries(): Either<Failure, List<Country>>
    suspend fun getRegionsByCountry(countryId: String): Either<Failure, List<Region>>
    suspend fun getTravelReasons(): Either<Failure, List<TravelReason>>
    suspend fun getTypeRooms(): Either<Failure, List<TypeRoom>>
}
