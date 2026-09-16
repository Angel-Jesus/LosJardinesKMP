package com.pe.losjardines.components.picker

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pe.losjardines.components.buttom.ButtonAJ
import com.pe.losjardines.utils.toDateStringResult
import com.pe.losjardines.utils.toEpochMillis
import com.pe.losjardines.values.AppTheme
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.BackgroundBrandColor
import com.pe.losjardines.values.BackgroundBrandInvertedColor
import com.pe.losjardines.values.BackgroundBrandLightColor
import com.pe.losjardines.values.BackgroundLightColor
import com.pe.losjardines.values.BlackTextColor
import com.pe.losjardines.values.BrandIconColor
import com.pe.losjardines.values.BrandTextColor
import com.pe.losjardines.values.DividerColor
import com.pe.losjardines.values.FocusedBorderColor
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SoftTextColor
import com.pe.losjardines.values.UnfocusedBorderColor
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.ui.tooling.preview.Preview

private val DIALOG_WIDTH = 360.dp
private val DIALOG_SHAPE = RoundedCornerShape(14.dp)
private val ACTION_BUTTON_WIDTH = 120.dp

private fun Long.toLocalDate(): LocalDate =
    Instant.fromEpochMilliseconds(this)
        .toLocalDateTime(TimeZone.UTC)
        .date

@OptIn(ExperimentalMaterial3Api::class)
private class RangeSelectableDates(
    private val minDate: LocalDate?,
    private val maxDate: LocalDate?
) : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
        val date = utcTimeMillis.toLocalDate()
        val afterMin = minDate == null || date >= minDate
        val beforeMax = maxDate == null || date <= maxDate
        return afterMin && beforeMax
    }

    override fun isSelectableYear(year: Int): Boolean {
        val afterMin = minDate == null || year >= minDate.year
        val beforeMax = maxDate == null || year <= maxDate.year
        return afterMin && beforeMax
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun NativeDatePicker(
    initialDate: LocalDate?,
    minDate: LocalDate?,
    maxDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val currentOnDateSelected by rememberUpdatedState(onDateSelected)
    val currentOnDismiss by rememberUpdatedState(onDismiss)

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialDate?.toEpochMillis(),
        yearRange = (minDate?.year ?: DatePickerDefaults.YearRange.first)..
                (maxDate?.year ?: DatePickerDefaults.YearRange.last),
        selectableDates = remember(minDate, maxDate) { RangeSelectableDates(minDate, maxDate) }
    )

    Dialog(
        onDismissRequest = { currentOnDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        DesktopDatePickerContent(
            state = datePickerState,
            onCancel = { currentOnDismiss() },
            onConfirm = {
                datePickerState.selectedDateMillis?.let { currentOnDateSelected(it.toLocalDate()) }
                currentOnDismiss()
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DesktopDatePickerContent(
    state: DatePickerState,
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    typography: AppTypography = LocalAppTypographyCore.current
) {
    val focusRequester = remember { FocusRequester() }
    val hasSelection = state.selectedDateMillis != null

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .width(DIALOG_WIDTH)
            .shadow(elevation = 12.dp, shape = DIALOG_SHAPE)
            .clip(DIALOG_SHAPE)
            .background(BackgroundLightColor)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Escape -> {
                        onCancel()
                        true
                    }
                    Key.Enter, Key.NumPadEnter -> {
                        if (hasSelection) onConfirm()
                        true
                    }
                    else -> false
                }
            }
    ) {
        DatePicker(
            state = state,
            title = {
                Text(
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp),
                    text = "Selecciona una fecha",
                    style = typography.titleSmall,
                    color = SoftTextColor
                )
            },
            headline = {
                Text(
                    modifier = Modifier.padding(start = 24.dp, end = 12.dp, bottom = 12.dp),
                    text = state.selectedDateMillis?.toLocalDate()?.toDateStringResult() ?: "Sin fecha",
                    style = typography.headerMedium,
                    color = if (hasSelection) BlackTextColor else SoftTextColor
                )
            },
            showModeToggle = true,
            colors = desktopDatePickerColors()
        )

        HorizontalDivider(color = DividerColor)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ButtonAJ(
                modifier = Modifier.width(ACTION_BUTTON_WIDTH),
                text = "Cancelar",
                textStyle = typography.buttonMedium,
                verticalSpacing = 0.dp,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BackgroundBrandInvertedColor,
                    contentColor = BrandIconColor
                ),
                onClick = onCancel
            )

            ButtonAJ(
                modifier = Modifier.width(ACTION_BUTTON_WIDTH),
                text = "Aceptar",
                textStyle = typography.buttonMedium,
                verticalSpacing = 0.dp,
                enabled = hasSelection,
                onClick = onConfirm
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun desktopDatePickerColors() = DatePickerDefaults.colors(
    containerColor = BackgroundLightColor,
    titleContentColor = SoftTextColor,
    headlineContentColor = BlackTextColor,
    weekdayContentColor = SoftTextColor,
    subheadContentColor = SoftTextColor,
    navigationContentColor = BlackTextColor,
    yearContentColor = BlackTextColor,
    currentYearContentColor = BrandTextColor,
    selectedYearContentColor = Color.White,
    selectedYearContainerColor = BackgroundBrandColor,
    dayContentColor = BlackTextColor,
    selectedDayContentColor = Color.White,
    selectedDayContainerColor = BackgroundBrandColor,
    todayContentColor = BrandTextColor,
    todayDateBorderColor = BackgroundBrandColor,
    dayInSelectionRangeContainerColor = BackgroundBrandLightColor,
    dividerColor = DividerColor,
    dateTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = FocusedBorderColor,
        unfocusedBorderColor = UnfocusedBorderColor,
        focusedLabelColor = FocusedBorderColor,
        cursorColor = FocusedBorderColor
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun DesktopDatePickerContentPreview() {
    AppTheme {
        Box(modifier = Modifier.padding(24.dp)) {
            DesktopDatePickerContent(
                state = rememberDatePickerState(
                    initialSelectedDateMillis = LocalDate(2026, 9, 15).toEpochMillis()
                ),
                onCancel = {},
                onConfirm = {}
            )
        }
    }
}
