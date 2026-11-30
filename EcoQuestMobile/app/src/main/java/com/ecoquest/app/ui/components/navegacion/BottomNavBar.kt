package com.ecoquest.app.ui.components.navegacion

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BottomNavTab(val label: String, val routePrefix: String) {
    HOME("Home", "Home"),
    EVENTOS("Eventos", "Eventos"),
    MAPA("Mapa", "Mapa"),
    COMUNIDADES("Comunidad", "Comunidades"),
    TIENDA("Tienda", "Tienda"),
    PERFIL("Perfil", "Perfil")
}

private data class NavIconSet(
    val filled: ImageVector,
    val outlined: ImageVector
)

private val iconMap = mapOf(
    BottomNavTab.HOME to NavIconSet(Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab.EVENTOS to NavIconSet(Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomNavTab.MAPA to NavIconSet(Icons.Filled.Map, Icons.Outlined.Map),
    BottomNavTab.COMUNIDADES to NavIconSet(Icons.Filled.Groups, Icons.Outlined.Groups),
    BottomNavTab.TIENDA to NavIconSet(Icons.Filled.Storefront, Icons.Outlined.Storefront),
    BottomNavTab.PERFIL to NavIconSet(Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = when {
        currentRoute?.contains("Home", ignoreCase = true) == true && currentRoute?.contains("Evento", ignoreCase = true) != true -> 0
        currentRoute?.contains("Evento", ignoreCase = true) == true -> 1
        currentRoute?.contains("Mapa", ignoreCase = true) == true -> 2
        currentRoute?.contains("Comunidad", ignoreCase = true) == true -> 3
        currentRoute?.contains("Tienda", ignoreCase = true) == true -> 4
        currentRoute?.contains("Perfil", ignoreCase = true) == true || currentRoute?.contains("Ajustes", ignoreCase = true) == true -> 5
        else -> 0
    }

    val density = LocalDensity.current
    var rowWidth by remember { mutableStateOf(0.dp) }

    val navBackground = MaterialTheme.colorScheme.primary
    val isNavDark = remember(navBackground) { navBackground.luminance() < 0.5f }
    val navContentColor = if (isNavDark) Color.White else Color(0xFF1C1B1F)
    val highlightAlpha = if (isNavDark) 0.18f else 0.12f

    val animatedOffset by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tabOffset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .padding(bottom = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(navBackground)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            if (rowWidth > 0.dp) {
                val tabWidth = rowWidth / BottomNavTab.entries.size
                Box(
                    modifier = Modifier
                        .offset(x = tabWidth * animatedOffset)
                        .width(tabWidth)
                        .height(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(navContentColor.copy(alpha = highlightAlpha))
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        rowWidth = with(density) { coordinates.size.width.toDp() }
                    },
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavTab.entries.forEachIndexed { index, tab ->
                    val isSelected = index == selectedIndex
                    val icons = iconMap[tab]!!

                    val textAlpha by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.6f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "textAlpha"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0.95f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessHigh
                        ),
                        label = "scale"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = navContentColor,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "iconTint"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .scale(scale)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) icons.filled else icons.outlined,
                                contentDescription = tab.label,
                                tint = iconTint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = navContentColor.copy(alpha = textAlpha)
                            )
                        }
                    }
                }
            }
        }
    }
}
