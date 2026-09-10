package com.pe.losjardines.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pe.losjardines.components.buttom.ButtonAJ
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.BlackTextColor
import com.pe.losjardines.values.DividerColor
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SoftTextColor

@Composable
fun HeaderDesktopComponent(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    textButton: String? = null,
    onClickButton: () -> Unit = {},
    typography: AppTypography = LocalAppTypographyCore.current
){
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = title,
                    style = typography.headerSmall,
                    color = BlackTextColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = subtitle,
                    style = typography.bodyMedium,
                    color = SoftTextColor
                )
            }

            textButton?.let {
                ButtonAJ(
                    modifier = Modifier.width(200.dp),
                    text = textButton,
                    onClick = onClickButton
                )
            }

        }

        HorizontalDivider(modifier = Modifier.fillMaxWidth().height(1.dp), color = DividerColor)
    }
}