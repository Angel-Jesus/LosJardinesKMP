package com.pe.losjardines.navigation_content.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.pe.losjardines.navigation_content.items.ItemsContentNavScreen
import com.pe.losjardines.values.AppTypography
import com.pe.losjardines.values.BackgroundBrandColor
import com.pe.losjardines.values.BlackTextColor
import com.pe.losjardines.values.DefaultTextColor
import com.pe.losjardines.values.DividerColor
import com.pe.losjardines.values.GrayTextColor
import com.pe.losjardines.values.LocalAppTypographyCore
import com.pe.losjardines.values.SoftTextColor
import losjardineskmp.composeapp.generated.resources.Res
import losjardineskmp.composeapp.generated.resources.logoaj
import losjardineskmp.composeapp.generated.resources.logout
import org.jetbrains.compose.resources.painterResource


val items = listOf(
    ItemsContentNavScreen.DashboardNavScreen,
    ItemsContentNavScreen.ConsultNavScreen,
    ItemsContentNavScreen.RegistrationNavScreen,
    ItemsContentNavScreen.ReservationNavScreen,
    ItemsContentNavScreen.ReservationRegisterNavScreen,
    ItemsContentNavScreen.RoomStatusNavScreen
)

@Composable
fun NavigationSideBarScreen(
    navController: NavHostController,
    onLogout: () -> Unit,
    content: @Composable (() -> Unit),
    typography: AppTypography = LocalAppTypographyCore.current
){
    Row(modifier = Modifier.fillMaxSize().background(Color.White)){
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 18.dp).fillMaxWidth(0.25f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    modifier = Modifier.size(64.dp),
                    painter = painterResource(resource = Res.drawable.logoaj),
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = "Los Jardines",
                        style = typography.titleLarge,
                        color = BlackTextColor
                    )

                    Text(
                        text = "Sistema de hospedaje",
                        style = typography.bodyMedium,
                        color = GrayTextColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                modifier = Modifier.padding(horizontal = 4.dp),
                text = "OPERACIONES",
                style = typography.labelSmall,
                color = SoftTextColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            SelectableCardColumn(
                navController = navController,
                items = items
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onLogout() }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(resource = Res.drawable.logout),
                    contentDescription = "Logout"
                )

                Text(
                    text = "Cerrar sesión",
                    style = typography.bottomNavDefault,
                    color = GrayTextColor
                )
            }
        }

        VerticalDivider(
            modifier = Modifier.fillMaxHeight().width(1.dp),
            color = DividerColor
        )

        Box(
            modifier = Modifier.fillMaxSize(),
            content = { content() }
        )
    }
}

@Composable
private fun SelectableCardColumn(
    navController: NavHostController,
    items: List<ItemsContentNavScreen>,
    typography: AppTypography = LocalAppTypographyCore.current
){
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route?.substringBefore('?')
    val selected = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

    val itemHeight = 54.dp
    val gap = 12.dp

    val offsetY by animateDpAsState(
        targetValue = (itemHeight + gap) * selected,   // alto + separación
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "selectionOffset"
    )

    Box {
        Box(
            Modifier
                .offset(y = offsetY)
                .fillMaxWidth()
                .height(itemHeight)
                .clip(RoundedCornerShape(16.dp))
                .background(BackgroundBrandColor)
        )

        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selected
                val contentColor by animateColorAsState(
                    if (isSelected) DefaultTextColor
                    else GrayTextColor
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            navigateSideBar(navController, item.route)
                        }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(resource = if (isSelected) {
                            item.selectedIcon
                        } else {
                            item.defaultIcon
                        }),
                        contentDescription = item.title,
                        tint = contentColor
                    )

                    Text(
                        text = item.title,
                        style = if (isSelected) typography.bottomNavSelected else typography.bottomNavDefault,
                        color = contentColor
                    )
                }
            }
        }
    }
}

fun navigateSideBar(navController: NavController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().route.orEmpty())
        launchSingleTop = true
    }
}
