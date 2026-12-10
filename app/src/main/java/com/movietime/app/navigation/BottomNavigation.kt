package com.movietime.app.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.movietime.app.components.MovieTimeLogo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.NavGraph.Companion.findStartDestination

@Composable
fun BottomNavigationBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        AppScreens.screens.filter { it.showBottomBar }.forEach { screen ->
            val isSelected = currentRoute == screen.route
            val scale by animateFloatAsState(
                targetValue = if (isSelected) 1.1f else 1f,
                animationSpec = tween(durationMillis = 200),
                label = "scale"
            )
            
            val iconColor by animateColorAsState(
                targetValue = if (isSelected) 
                    androidx.compose.material3.MaterialTheme.colorScheme.primary 
                else 
                    androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 200),
                label = "iconColor"
            )
            
            val textColor by animateColorAsState(
                targetValue = if (isSelected) 
                    androidx.compose.material3.MaterialTheme.colorScheme.primary 
                else 
                    androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 200),
                label = "textColor"
            )

            // Dot indicator color: primary when selected, transparent when
            // unselected. The dot slot itself is always rendered so the
            // layout does not jump when selection changes.
            val dotColor by animateColorAsState(
                targetValue = if (isSelected)
                    androidx.compose.material3.MaterialTheme.colorScheme.primary
                else
                    Color.Transparent,
                animationSpec = tween(durationMillis = 200),
                label = "dotColor"
            )

            NavigationBarItem(
                icon = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        // Minimal dot indicator above the icon. Always
                        // rendered (transparent when unselected) so items
                        // do not shift when selection changes.
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(dotColor, CircleShape)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .scale(scale),
                            contentAlignment = Alignment.Center
                        ) {
                            if (screen.iconRes != null) {
                                // MovieTime logo mark as a composable (not the
                                // static red drawable): it follows the theme,
                                // so it is blue in the light theme and red in
                                // the dark theme, never the YouTube look.
                                MovieTimeLogo(
                                    size = 24.dp,
                                    cornerRadius = 6.dp,
                                    contentDescription = stringResource(screen.resourceId)
                                )
                            } else {
                                Icon(
                                    imageVector = screen.icon ?: Icons.Default.Movie, // Provide a fallback icon
                                    contentDescription = stringResource(screen.resourceId),
                                    tint = iconColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Text(
                            text = stringResource(screen.resourceId),
                            color = textColor,
                            fontSize = androidx.compose.material3.MaterialTheme.typography.labelMedium.fontSize,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                    }
                },
                label = null, // We're using custom label in icon
                selected = isSelected,
                onClick = {
                    // Only navigate if we're not already on the selected screen
                    if (currentRoute != screen.route) {
                        navController.navigate(screen.route) {
                            // Avoid multiple copies of the same destination when
                            // reselecting the same item
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                            // Pop up to the current destination to avoid building up a large stack
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                        }
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    unselectedIconColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                    unselectedTextColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}