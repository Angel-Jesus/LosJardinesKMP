package com.pe.losjardines.components.dropdown

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pe.losjardines.values.AppTheme
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.FocusedBorderColor
import com.pe.losjardines.values.GrayTextColor
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SoftTextColor
import com.pe.losjardines.values.UnfocusedBorderColor
import losjardineskmp.core.core_ui.generated.resources.Res
import losjardineskmp.core.core_ui.generated.resources.ic_month
import losjardineskmp.core.core_ui.generated.resources.visibility_lock_icon
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Menú desplegable personalizado que sigue los lineamientos visuales de la marca AJ.
 *
 * @param modifier         Modificador de Compose para controlar el layout externo del componente.
 * @param label            Etiqueta opcional que se muestra encima del desplegable para describir el campo (ej: "País", "Categoría").
 * @param options          Lista de opciones disponibles para seleccionar en el menú desplegable.
 * @param selectedOption   Opción actualmente seleccionada que se muestra en el campo.
 * @param placeholder      Texto opcional que se muestra cuando no hay ninguna opción seleccionada (ej: "Selecciona una opción").
 * @param onOptionSelected Lambda que se ejecuta al seleccionar una opción, recibiendo el valor elegido como parámetro.
 * @param enabled          Indica si el desplegable es interactuable. Si es false, se muestra deshabilitado y no responde a toques.
 * @param typography       Sistema tipográfico de la app. Se toma automáticamente del tema activo si no se especifica.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropDownAJ(
    modifier: Modifier = Modifier,
    label: String? = null,
    options: List<String>,
    selectedOption: String,
    placeholder: String? = null,
    onOptionSelected: (String) -> Unit,
    enabled: Boolean = true,
    typography: AppTypography = LocalAppTypographyCore.current
){
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {

        label?.let {
            Text(
                text = label,
                style = typography.titleSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = !expanded },
            modifier = Modifier.wrapContentWidth()
        ) {

            OutlinedTextField(
                value = selectedOption,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                textStyle = typography.bodyLarge,
                placeholder = if(placeholder != null) {
                    @Composable {
                        Text(
                            text = placeholder,
                            color = SoftTextColor,
                            style = typography.bodyMedium
                        )
                    }
                } else { null },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedPlaceholderColor = FocusedBorderColor,
                    focusedIndicatorColor = FocusedBorderColor
                ),
                shape = RoundedCornerShape(16.dp)
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardSelectorDropDown(
    modifier: Modifier = Modifier,
    options: List<String>,
    selectedOption: String,
    icon: DrawableResource? = null,
    onOptionSelected: (String) -> Unit,
    typography: AppTypography = LocalAppTypographyCore.current
){

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.wrapContentWidth()
    ) {

        Card(
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
            onClick = {
                expanded = true
            },
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(0.dp),
            border = BorderStroke(1.dp, UnfocusedBorderColor),
            shape = RoundedCornerShape(12.dp)
        ){
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                icon?.let {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(resource = icon),
                        contentDescription = null,
                        tint = GrayTextColor
                    )
                }

                Text(
                    text = selectedOption,
                    style = typography.buttonLarge,
                    color = GrayTextColor
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview
@Composable
private fun DropDownAJSelectedPreview() {
    AppTheme {
        Box(modifier = Modifier.background(Color.White).padding(16.dp)) {
            DropDownAJ(
                label = "Tipo de habitación",
                options = listOf("Simple", "Doble", "Matrimonial"),
                selectedOption = "Doble",
                onOptionSelected = {}
            )
        }
    }
}

@Preview
@Composable
private fun DropDownAJPlaceholderPreview() {
    AppTheme {
        Box(modifier = Modifier.background(Color.White).padding(16.dp)) {
            DropDownAJ(
                label = "Tipo de habitación",
                options = listOf("Simple", "Doble", "Matrimonial"),
                selectedOption = "",
                placeholder = "Selecciona una opción",
                onOptionSelected = {}
            )
        }
    }
}

@Preview
@Composable
private fun CardSelectorDropDownPreview() {
    AppTheme {
        Box(modifier = Modifier.background(Color.White).padding(16.dp)) {
            CardSelectorDropDown(
                options = listOf("Enero", "Febrero", "Marzo"),
                icon = Res.drawable.ic_month,
                selectedOption = "Enero",
                onOptionSelected = {}
            )
        }
    }
}
