package com.khoavo.kvsynology.presentation.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.components.AppleGlassSurface
import com.khoavo.kvsynology.presentation.components.SynoBrandMark
import com.khoavo.kvsynology.presentation.components.SynoIconBadgeTile
import com.khoavo.kvsynology.presentation.components.SynoStatusBadge
import com.khoavo.kvsynology.presentation.i18n.AppStrings
import com.khoavo.kvsynology.presentation.theme.*

/**
 * Floating Apple Liquid Glass Capsule Tab Bar for Compact Mobile (< 600dp).
 */
@Composable
fun SynoBottomNavBar(
    currentRoute: String,
    strings: AppStrings,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val items = Screen.primaryScreens

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        AppleGlassSurface(
            shape = CircleShape,
            shadowElevation = if (syno.isDark) 10.dp else 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) syno.navSelectedTint else syno.navUnselectedTint,
                        label = "tabTint"
                    )
                    val pillBg by animateColorAsState(
                        targetValue = if (isSelected) syno.accentDim else Color.Transparent,
                        label = "tabPill"
                    )
                    val tabIcon = if (isSelected) screen.selectedIcon else screen.unselectedIcon
                    val title = screen.getTitle(strings)
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(CircleShape)
                            .background(pillBg)
                            .selectable(
                                selected = isSelected,
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = syno.accentBright.copy(alpha = 0.22f)),
                                role = Role.Tab,
                                onClick = { onNavigate(screen.route) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = tabIcon,
                                contentDescription = title,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating Apple Liquid Glass Vertical Rail for Foldable / Medium widths (600..839dp).
 */
@Composable
fun SynoNavigationRail(
    currentRoute: String,
    strings: AppStrings,
    unreadNotifCount: Int,
    onNavigate: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val railItems = remember { Screen.primaryScreens + Screen.Settings }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .windowInsetsPadding(
                WindowInsets.systemBars.only(
                    WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.Bottom
                )
            )
            .padding(start = 10.dp, top = 10.dp, bottom = 10.dp)
    ) {
        AppleGlassSurface(
            shape = RoundedCornerShape(26.dp),
            shadowElevation = if (syno.isDark) 8.dp else 10.dp,
            modifier = Modifier
                .width(82.dp)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 12.dp, horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.size(46.dp)
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifCount > 0) {
                                Badge(
                                    containerColor = syno.badgeRed,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = if (unreadNotifCount > 9) "9+" else unreadNotifCount.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "Tất cả chức năng",
                            tint = syno.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = syno.separator, thickness = 0.6.dp, modifier = Modifier.padding(horizontal = 10.dp))
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    railItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        val tint by animateColorAsState(
                            targetValue = if (isSelected) syno.navSelectedTint else syno.navUnselectedTint,
                            label = "railTint"
                        )
                        val tabIcon = if (isSelected) screen.selectedIcon else screen.unselectedIcon
                        val title = screen.getTitle(strings)

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSelected) syno.accentDim else Color.Transparent)
                                .clickable(role = Role.Tab, onClick = { onNavigate(screen.route) })
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tabIcon,
                                contentDescription = title,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Collapsible Apple Liquid Glass Sidebar for Tablet & Desktop (>= 840dp).
 */
@Composable
fun SynoNavigationSidebar(
    currentRoute: String,
    experienceMode: String,
    strings: AppStrings,
    unreadNotifCount: Int,
    onNavigate: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val isBeginner = experienceMode.equals("beginner", ignoreCase = true)
    val coreScreens = remember {
        listOf(Screen.Dashboard, Screen.Monitor, Screen.Files, Screen.Docker, Screen.Download, Screen.Storage, Screen.Notifications)
    }
    val adminScreens = remember {
        listOf(Screen.Packages, Screen.Services, Screen.ReverseProxy, Screen.Firewall, Screen.Permissions, Screen.Traffic, Screen.Snmp, Screen.Terminal, Screen.Mcp)
    }

    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(windowState.sidebarWidthDp.dp)
                .fillMaxHeight()
                .background(syno.glassSurface)
                .windowInsetsPadding(
                    WindowInsets.systemBars.only(
                        WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.Bottom
                    )
                )
                .padding(vertical = 14.dp, horizontal = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    SynoBrandMark(size = 32.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "KV Synology",
                            style = SynoTitle03.copy(fontSize = 16.sp, color = syno.textPrimary),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        SynoStatusBadge(
                            text = if (isBeginner) "Cơ bản" else "Quản trị",
                            color = if (isBeginner) syno.accentBright else syno.signalPurple
                        )
                    }
                }
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.size(44.dp)
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifCount > 0) {
                                Badge(containerColor = syno.badgeRed, contentColor = Color.White) {
                                    Text(
                                        text = if (unreadNotifCount > 9) "9+" else unreadNotifCount.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = strings.notifications,
                            tint = syno.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // All groups including Settings live inside the scrollable list so critical actions
            // never risk clipping at the bottom edge of resized desktop windows (sidebars.md).
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                SidebarSectionLabel(text = "CHÍNH")
                coreScreens.forEach { screen ->
                    SidebarNavRow(
                        screen = screen,
                        selected = currentRoute == screen.route,
                        title = screen.getTitle(strings),
                        badgeCount = if (screen == Screen.Notifications) unreadNotifCount else 0,
                        isDesktop = windowState.isDesktop,
                        onClick = { onNavigate(screen.route) }
                    )
                }

                if (!isBeginner) {
                    Spacer(modifier = Modifier.height(12.dp))
                    SidebarSectionLabel(text = "QUẢN TRỊ HỆ THỐNG")
                    adminScreens.forEach { screen ->
                        SidebarNavRow(
                            screen = screen,
                            selected = currentRoute == screen.route,
                            title = screen.getTitle(strings),
                            badgeCount = 0,
                            isDesktop = windowState.isDesktop,
                            onClick = { onNavigate(screen.route) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                SidebarSectionLabel(text = "HỆ THỐNG")
                SidebarNavRow(
                    screen = Screen.Settings,
                    selected = currentRoute == Screen.Settings.route,
                    title = Screen.Settings.getTitle(strings),
                    badgeCount = 0,
                    isDesktop = windowState.isDesktop,
                    onClick = { onNavigate(Screen.Settings.route) }
                )
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(syno.separator)
        )
    }
}

@Composable
private fun SidebarSectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.6.sp,
        color = SynoTheme.colors.textSecondary,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

@Composable
private fun SidebarNavRow(
    screen: Screen,
    selected: Boolean,
    title: String,
    badgeCount: Int,
    isDesktop: Boolean = false,
    onClick: () -> Unit
) {
    val syno = SynoTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val rowBg by animateColorAsState(
        targetValue = when {
            selected -> syno.accentDim
            isHovered -> syno.hoverOverlay
            else -> Color.Transparent
        },
        label = "sidebarRowBg"
    )
    val tint = if (selected) syno.navSelectedTint else syno.textPrimary
    val icon = if (selected) screen.selectedIcon else screen.unselectedIcon
    val shape = RoundedCornerShape(12.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(shape)
            .background(rowBg)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = syno.accentBright.copy(alpha = 0.16f)),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = if (isDesktop) 8.dp else 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) syno.navSelectedTint else screen.badgeColor(syno),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = if (isDesktop) 13.sp else 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Badge(containerColor = syno.badgeRed, contentColor = Color.White) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Apple-styled Frosted Modal Navigation Drawer Sheet for Compact & Medium screens.
 */
@Composable
fun SynoModalDrawerContent(
    currentRoute: String,
    experienceMode: String,
    strings: AppStrings,
    unreadNotifCount: Int,
    onNavigate: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val syno = SynoTheme.colors
    val isBeginner = experienceMode.equals("beginner", ignoreCase = true)
    val coreScreens = remember {
        listOf(Screen.Dashboard, Screen.Monitor, Screen.Files, Screen.Docker, Screen.Download, Screen.Storage, Screen.Notifications)
    }
    val adminScreens = remember {
        listOf(Screen.Packages, Screen.Services, Screen.ReverseProxy, Screen.Firewall, Screen.Permissions, Screen.Traffic, Screen.Snmp, Screen.Terminal, Screen.Mcp)
    }

    ModalDrawerSheet(
        drawerContainerColor = syno.chromeElevated,
        drawerContentColor = syno.textPrimary,
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotifCount > 0) {
                            Badge(
                                containerColor = syno.badgeRed,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = if (unreadNotifCount > 9) "9+" else unreadNotifCount.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                ) {
                    SynoBrandMark(
                        size = 38.dp,
                        modifier = Modifier.clickable(onClick = onOpenNotifications)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = strings.appTitle,
                        style = SynoTitle03.copy(fontSize = 17.sp, color = syno.textPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isBeginner) "Chế độ Cơ bản" else "Quản trị Nâng cao",
                        fontSize = 12.sp,
                        color = syno.textSecondary
                    )
                }
            }
            IconButton(
                onClick = onCloseDrawer,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = syno.textSecondary)
            }
        }
        HorizontalDivider(color = syno.separator, thickness = 0.6.dp)
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            SidebarSectionLabel(text = "CHÍNH")
            coreScreens.forEach { screen ->
                DrawerInsetRow(
                    screen = screen,
                    selected = currentRoute == screen.route,
                    title = screen.getTitle(strings),
                    badgeCount = if (screen == Screen.Notifications) unreadNotifCount else 0,
                    onClick = { onNavigate(screen.route) }
                )
            }

            if (!isBeginner) {
                Spacer(modifier = Modifier.height(10.dp))
                SidebarSectionLabel(text = "QUẢN TRỊ HỆ THỐNG")
                adminScreens.forEach { screen ->
                    DrawerInsetRow(
                        screen = screen,
                        selected = currentRoute == screen.route,
                        title = screen.getTitle(strings),
                        badgeCount = 0,
                        onClick = { onNavigate(screen.route) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            SidebarSectionLabel(text = "HỆ THỐNG")
            DrawerInsetRow(
                screen = Screen.Settings,
                selected = currentRoute == Screen.Settings.route,
                title = Screen.Settings.getTitle(strings),
                badgeCount = 0,
                onClick = { onNavigate(Screen.Settings.route) }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DrawerInsetRow(
    screen: Screen,
    selected: Boolean,
    title: String,
    badgeCount: Int,
    onClick: () -> Unit
) {
    val syno = SynoTheme.colors
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .clip(shape)
            .background(if (selected) syno.accentDim else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SynoIconBadgeTile(
            icon = if (selected) screen.selectedIcon else screen.unselectedIcon,
            tint = if (selected) syno.navSelectedTint else screen.badgeColor(syno),
            size = 30.dp,
            iconSize = 17.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) syno.navSelectedTint else syno.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Badge(containerColor = syno.badgeRed, contentColor = Color.White) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
