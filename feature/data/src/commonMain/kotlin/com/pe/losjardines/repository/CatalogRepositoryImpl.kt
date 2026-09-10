package com.pe.losjardines.repository

import com.pe.losjardines.base.either.Either
import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.domain.model.Country
import com.pe.losjardines.domain.model.Region
import com.pe.losjardines.domain.model.TravelReason
import com.pe.losjardines.domain.model.TypeRoom
import com.pe.losjardines.domain.repository.CatalogRepository
import com.pe.losjardines.repository.source.LocalDataSource

internal class CatalogRepositoryImpl(
    private val local: LocalDataSource
) : CatalogRepository {

    override suspend fun ensureAvailable() {
        if (local.isSyncronized()) return

        local.syncCountries()
        local.syncRegions()
        local.syncReasonTravels()
        local.syncTypeRooms()
    }

    override suspend fun getCountries(): Either<Failure, List<Country>> = local.getCountries()

    override suspend fun getRegionsByCountry(countryId: String): Either<Failure, List<Region>> =
        local.getRegionsByCountry(countryId)

    override suspend fun getTravelReasons(): Either<Failure, List<TravelReason>> = local.getReasonTravels()

    override suspend fun getTypeRooms(): Either<Failure, List<TypeRoom>> = local.getTypeRoom()
}
