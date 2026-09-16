package com.pe.losjardines.presentation.content.consultation.contract

import com.pe.losjardines.base.ui.BaseUiState
import com.pe.losjardines.domain.model.FilterValues
import com.pe.losjardines.domain.model.Registration
import com.pe.losjardines.utils.constance.MonthFilter

data class ConsultationState(
    val loading: Boolean = false,
    val showClearFilter: Boolean = false,
    val monthFilter: String = MonthFilter.NONE.displayName,
    val yearFilter: String = "",
    val searchDni: String = "",
    val clientsRegister: List<Registration> = emptyList(),
    val errorMessage: String? = null,
    val appliedFilter: FilterValues = FilterValues(monthFilter, yearFilter, searchDni)
): BaseUiState {
    val currentFilter: FilterValues
        get() = FilterValues(monthFilter, yearFilter, searchDni)
}
