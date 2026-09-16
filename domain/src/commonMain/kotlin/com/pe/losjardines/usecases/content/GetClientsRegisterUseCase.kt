package com.pe.losjardines.usecases.content

import com.pe.losjardines.base.error.Failure
import com.pe.losjardines.base.error.toException
import com.pe.losjardines.base.extensions.getOrThrow
import com.pe.losjardines.domain.model.FilterValues
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.domain.repository.ClientRepository
import com.pe.losjardines.utils.constance.MonthFilter
import com.pe.losjardines.utils.getDateInitToEpochMillis
import com.pe.losjardines.utils.getDateLastToEpochMillis
import com.pe.losjardines.utils.getDateToEpochMillis
import com.pe.losjardines.utils.getLastDayOfMonth
import kotlin.coroutines.cancellation.CancellationException

class GetClientsRegisterUseCase(
    private val clientRepository: ClientRepository
) {
    @Throws(Exception::class, CancellationException::class)
    suspend fun run(filter: FilterValues? = null): List<Registration> {
        if (filter == null) {
            return clientRepository
                .getRegistered(getDateInitToEpochMillis(), getDateLastToEpochMillis(), null)
                .getOrThrow()
        }

        val month = MonthFilter.fromDisplayName(filter.month)
        val year = filter.year.toIntOrNull() ?: 0
        val dateInit = getDateToEpochMillis(1, month?.number ?: 0, year)
            ?: throw Failure.UnknownFailure("Es necesario colocar un mes y un año").toException()
        val dateLast = getDateToEpochMillis(getLastDayOfMonth(year, month?.number ?: 0), month?.number ?: 0, year)
            ?: throw Failure.UnknownFailure("Es necesario colocar un mes y un año").toException()

        return clientRepository
            .getRegistered(dateInit, dateLast, filter.searchDni?.takeIf { it.isNotEmpty() })
            .getOrThrow()
    }
}
