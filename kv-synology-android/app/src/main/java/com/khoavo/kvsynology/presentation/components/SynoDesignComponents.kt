package com.khoavo.kvsynology.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.khoavo.kvsynology.R
import com.khoavo.kvsynology.presentation.adaptive.LocalSidebarControl
import com.khoavo.kvsynology.presentation.adaptive.LocalWindowState
import com.khoavo.kvsynology.presentation.i18n.LocalAppStrings
import com.khoavo.kvsynology.presentation.theme.*

/**
 * Apple HIG Liquid Glass container for the functional layer ONLY
 * (tab bars, toolbars, sidebars, floating pills, sheets, dialogs).
 * Never use inside content cards or list rows.
 */
@Composable
fun AppleGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tinted: Color? = null,
    shadowElevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val syno = SynoTheme.colors
    val effectiveShadow = if (shadowElevation > 0.dp) {
        shadowElevation
    } else if (syno.isDark) {
        8.dp
    } else {
        12.dp
    }
    val baseFill = tinted ?: syno.glassSurface
    val sheenBrush = Brush.verticalGradient(
        colors = listOf(
            syno.glassSpecular.copy(alpha = if (syno.isDark) 0.16f else 0.45f),
            Color.Transparent,
            Color.Transparent
        )
    )

    Surface(
        modifier = modifier,
        shape = shape,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = effectiveShadow
    ) {
        Box(
            modifier = Modifier
                .background(baseFill, shape)
                .background(sheenBrush, shape)
                .border(0.8.dp, syno.glassBorder, shape),
            content = content
        )
    }
}

/**
 * Clean Apple Grouped Canvas background with ultra-subtle restrained top atmospheric tint.
 */
@Composable
fun SynoAmbientBackground(
    ambientFadeAlpha: Float = 1f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val syno = SynoTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(syno.canvas)
    ) {
        if (ambientFadeAlpha > 0.01f) {
            val topTint = if (syno.isDark) 0.06f else 0.035f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                syno.accentBright.copy(alpha = topTint * ambientFadeAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        content()
    }
}

/**
 * Canonical KV Synology squircle brand emblem.
 */
@Composable
fun SynoBrandMark(
    size: Dp = 28.dp,
    cornerRadius: Dp = (size.value * 0.24f).dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(SynologyBlueLight, SynologyBlue, SynologyBlueDark)
                )
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.25f), shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_logo_glyph),
            contentDescription = "KV Synology",
            modifier = Modifier.size(size * 0.68f)
        )
    }
}

/**
 * Rounded-square SF-style icon medallion used in Apple grouped inset rows & headers.
 */
@Composable
fun SynoIconBadgeTile(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    cornerRadius: Dp = 8.dp,
    iconSize: Dp = 18.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(tint.copy(alpha = if (SynoTheme.colors.isDark) 0.20f else 0.13f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun GlassCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    tint: Color = SynoTheme.colors.textPrimary,
    modifier: Modifier = Modifier
) {
    AppleGlassSurface(
        shape = CircleShape,
        shadowElevation = 4.dp,
        modifier = modifier.size(44.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Apple HIG Home Toolbar for DashboardScreen:
 * - Displays the view title ("Overview" / "Tổng quan") rather than repeating the app brand logo.
 * - Groups trailing actions in a monochrome Liquid Glass capsule with >= 44dp touch targets.
 */
@Composable
fun SynoHomeTopBar(
    unreadNotificationsCount: Int,
    onOpenDrawer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onRefresh: () -> Unit,
    onPowerAction: (String) -> Unit,
    onNavigateSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val strings = LocalAppStrings.current
    val windowState = LocalWindowState.current
    val sidebarControl = LocalSidebarControl.current
    var showPowerMenu by remember { mutableStateOf(false) }

    val actionCapsule: @Composable () -> Unit = {
        AppleGlassSurface(
            shape = CircleShape,
            shadowElevation = 4.dp,
            modifier = Modifier.height(44.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier.size(44.dp)
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotificationsCount > 0) {
                                Badge(
                                    containerColor = syno.badgeRed,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = if (unreadNotificationsCount > 9) "9+" else unreadNotificationsCount.toString(),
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

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.refresh,
                        tint = syno.textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { showPowerMenu = true },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PowerSettingsNew,
                            contentDescription = "Nguồn NAS",
                            tint = syno.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = showPowerMenu,
                        onDismissRequest = { showPowerMenu = false },
                        containerColor = syno.chromeElevated
                    ) {
                        DropdownMenuItem(
                            text = { Text("Khởi động lại NAS", color = syno.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = syno.signalOrange)
                            },
                            onClick = {
                                showPowerMenu = false
                                onPowerAction("reboot")
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Tắt nguồn NAS", color = syno.signalRed) },
                            leadingIcon = {
                                Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = syno.signalRed)
                            },
                            onClick = {
                                showPowerMenu = false
                                onPowerAction("shutdown")
                            }
                        )
                    }
                }

                if (windowState.useBottomBar) {
                    IconButton(
                        onClick = onNavigateSettings,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = strings.settings,
                            tint = syno.textPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (windowState.useBottomBar) {
        // Authentic iOS two-row Large Title header on Compact phones: zero title truncation
        Column(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = windowState.contentHorizontalPaddingDp.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassCircleIconButton(
                    icon = Icons.Rounded.Menu,
                    contentDescription = "Menu",
                    onClick = onOpenDrawer
                )
                actionCapsule()
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.dashboard,
                style = TextStyle(
                    fontFamily = SynoDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    letterSpacing = (-0.015).em,
                    color = syno.textPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(
                    horizontal = windowState.contentHorizontalPaddingDp.dp,
                    vertical = if (windowState.isDesktop) 12.dp else 10.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                if (sidebarControl != null) {
                    GlassCircleIconButton(
                        icon = if (sidebarControl.isExpanded) Icons.AutoMirrored.Rounded.MenuOpen else Icons.Rounded.Menu,
                        contentDescription = if (sidebarControl.isExpanded) "Hide sidebar" else "Show sidebar",
                        onClick = sidebarControl.onToggle
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                }

                Text(
                    text = strings.dashboard,
                    style = TextStyle(
                        fontFamily = SynoDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (windowState.isDesktop) 26.sp else 30.sp,
                        lineHeight = if (windowState.isDesktop) 32.sp else 36.sp,
                        letterSpacing = (-0.015).em,
                        color = syno.textPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            actionCapsule()
        }
    }
}

/**
 * Consistent Apple HIG top header bar for all module screens.
 */
@Composable
fun SynoScreenTopBar(
    title: String,
    subtitle: String? = null,
    onOpenDrawer: (() -> Unit)? = null,
    navigationIcon: ImageVector = Icons.Rounded.Menu,
    actions: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val windowState = LocalWindowState.current
    val sidebarControl = LocalSidebarControl.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = windowState.contentHorizontalPaddingDp.dp,
                vertical = if (windowState.isDesktop) 10.dp else 8.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                when {
                    sidebarControl != null -> {
                        GlassCircleIconButton(
                            icon = if (sidebarControl.isExpanded) Icons.AutoMirrored.Rounded.MenuOpen else Icons.Rounded.Menu,
                            contentDescription = if (sidebarControl.isExpanded) "Hide sidebar" else "Show sidebar",
                            onClick = sidebarControl.onToggle
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    onOpenDrawer != null && !windowState.usePermanentSidebar && !windowState.useNavigationRail -> {
                        GlassCircleIconButton(
                            icon = navigationIcon,
                            contentDescription = "Menu",
                            onClick = onOpenDrawer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                }
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = SynoDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = when {
                            windowState.isDesktop -> 24.sp
                            windowState.useBottomBar -> 19.sp
                            else -> 28.sp
                        },
                        lineHeight = when {
                            windowState.isDesktop -> 30.sp
                            windowState.useBottomBar -> 25.sp
                            else -> 34.sp
                        },
                        letterSpacing = (-0.015).em,
                        color = syno.textPrimary
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = actions
            )
        }
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = SynoSubtitle01.copy(
                    color = syno.textSecondary,
                    fontSize = if (windowState.isDesktop) 13.sp else 14.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Apple HIG Grouped Inset Card (content layer — opaque surface, hairline border, hover support).
 */
@Composable
fun SynoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = SynoTheme.colors.card,
    borderColor: Color = SynoTheme.colors.separator,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val syno = SynoTheme.colors
    val isDesktop = LocalWindowState.current.isDesktop
    val shape = RoundedCornerShape(if (isDesktop) 14.dp else 18.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val resolvedBg by animateColorAsState(
        targetValue = if (onClick != null && isHovered) syno.cardHover else containerColor,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardHoverBg"
    )
    val cardBorder = if (syno.isDark) BorderStroke(0.6.dp, borderColor) else BorderStroke(0.5.dp, borderColor)
    val shadow = if (syno.isDark) 0.dp else 1.dp

    val baseModifier = modifier
        .fillMaxWidth()
        .then(if (onClick != null) Modifier.hoverable(interactionSource) else Modifier)

    Surface(
        modifier = if (onClick != null) {
            baseModifier
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = syno.accentBright.copy(alpha = 0.16f)),
                    onClick = onClick
                )
        } else {
            baseModifier
        },
        shape = shape,
        color = resolvedBg,
        border = cardBorder,
        tonalElevation = 0.dp,
        shadowElevation = shadow
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Apple System Settings / Files grouped inset container with titled header & footer.
 */
@Composable
fun SynoGroupedListSection(
    title: String? = null,
    footer: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val syno = SynoTheme.colors
    Column(modifier = modifier.fillMaxWidth()) {
        if (!title.isNullOrBlank()) {
            Text(
                text = title.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
                color = syno.textSecondary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
            )
        }
        SynoCard(contentPadding = PaddingValues(0.dp)) {
            content()
        }
        if (!footer.isNullOrBlank()) {
            Text(
                text = footer,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = syno.textTertiary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp)
            )
        }
    }
}

/**
 * Apple Settings-style inset row (min 52dp height, leading badge tile, hairline indented divider).
 */
@Composable
fun SynoInsetRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = SynoTheme.colors.accentBright,
    trailingText: String? = null,
    showChevron: Boolean = false,
    showDivider: Boolean = true,
    titleColor: Color = SynoTheme.colors.textPrimary,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    val syno = SynoTheme.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                SynoIconBadgeTile(icon = icon, tint = iconTint, size = 30.dp, iconSize = 17.dp)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = titleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = syno.textSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingContent != null) {
                trailingContent()
            } else {
                if (!trailingText.isNullOrBlank()) {
                    Text(
                        text = trailingText,
                        fontSize = 14.sp,
                        color = syno.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showChevron) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = syno.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                color = syno.separator,
                thickness = 0.6.dp,
                modifier = Modifier.padding(start = if (icon != null) 58.dp else 16.dp)
            )
        }
    }
}

/**
 * Apple HIG Segmented Control (track + elevated sliding pill thumb).
 */
@Composable
fun SynoSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        shape = RoundedCornerShape(12.dp),
        color = syno.cardInner,
        border = BorderStroke(0.5.dp, syno.separator)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val bg by animateColorAsState(
                    targetValue = if (selected) {
                        if (syno.isDark) syno.cardHover else Color.White
                    } else {
                        Color.Transparent
                    },
                    label = "segmentBg"
                )
                Surface(
                    onClick = { onSelect(index) },
                    shape = RoundedCornerShape(9.dp),
                    color = bg,
                    shadowElevation = if (selected && !syno.isDark) 1.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) syno.textPrimary else syno.textSecondary,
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

/**
 * Sleek Apple Capsule Filter Pill (>= 44dp accessible hit region, clean selection state).
 */
@Composable
fun SynoFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val bgColor = when {
        selected -> syno.chipSelectedBg
        isHovered -> syno.cardHover
        else -> syno.chipUnselectedBg
    }

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        border = if (selected) null else BorderStroke(0.6.dp, syno.separator),
        interactionSource = interactionSource,
        modifier = modifier
            .heightIn(min = 38.dp)
            .defaultMinSize(minHeight = 40.dp)
            .hoverable(interactionSource)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) syno.chipSelectedContent else syno.accentBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) syno.chipSelectedContent else syno.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Apple HIG rounded inset search bar (44dp height, >= 44dp clear button).
 */
@Composable
fun SynoSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onSearchAction: (() -> Unit)? = null
) {
    val syno = SynoTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(14.dp),
        color = syno.cardInner,
        border = BorderStroke(0.5.dp, syno.separator)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = syno.textSecondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = syno.textTertiary,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = syno.textPrimary,
                        fontSize = 15.sp
                    ),
                    cursorBrush = SolidColor(syno.accentBright),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchAction?.invoke() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = "Xóa",
                        tint = syno.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SynoStatusBadge(
    text: String,
    color: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    val bgAlpha = if (syno.isDark) 0.18f else 0.12f
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = color.copy(alpha = bgAlpha)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                color = color,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SynoSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        ) {
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle.uppercase(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                    color = syno.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(
                text = title,
                style = SynoTitle03.copy(color = syno.textPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            TextButton(
                onClick = onAction,
                modifier = Modifier.heightIn(min = 44.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = actionLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = syno.accentBright
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = syno.accentBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SynoStateLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = SynoTheme.colors.accentBright,
            strokeWidth = 2.5.dp,
            modifier = Modifier.size(34.dp)
        )
    }
}

@Composable
fun SynoStateEmpty(
    message: String,
    icon: ImageVector = Icons.Rounded.Inbox,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(syno.cardInner),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = syno.textSecondary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = message,
                color = syno.textSecondary,
                style = SynoSubtitle01,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun SynoStateError(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val syno = SynoTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(syno.signalRed.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = syno.signalRed,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = message,
                color = syno.textPrimary,
                style = SynoSubtitle01,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Button(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 44.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = syno.accent,
                        contentColor = Color.White
                    )
                ) {
                    Text("Thử lại", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun SynoResponsiveContentContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = LocalWindowState.current.maxContentWidthDp.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxWidth),
            content = content
        )
    }
}

/**
 * Renders 1, 2, or 3 columns inside a parent [LazyColumn] without nested scroll containers.
 */
fun <T> LazyListScope.adaptiveGridItems(
    items: List<T>,
    columns: Int,
    horizontalSpacing: Dp = 14.dp,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit
) {
    val safeCols = columns.coerceAtLeast(1)
    if (safeCols == 1) {
        if (key != null) {
            items(items, key = key) { item ->
                itemContent(item)
            }
        } else {
            items(items) { item ->
                itemContent(item)
            }
        }
    } else {
        val rows = items.chunked(safeCols)
        items(rows) { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                for (colIndex in 0 until safeCols) {
                    if (colIndex < rowItems.size) {
                        Box(modifier = Modifier.weight(1f)) {
                            itemContent(rowItems[colIndex])
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun synoOutlinedTextFieldColors(): TextFieldColors {
    val syno = SynoTheme.colors
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = syno.accentBright,
        unfocusedBorderColor = syno.separator,
        focusedContainerColor = syno.cardInner,
        unfocusedContainerColor = syno.cardInner,
        focusedTextColor = syno.textPrimary,
        unfocusedTextColor = syno.textPrimary,
        focusedLabelColor = syno.accentBright,
        unfocusedLabelColor = syno.textSecondary,
        focusedPlaceholderColor = syno.textTertiary,
        unfocusedPlaceholderColor = syno.textTertiary,
        cursorColor = syno.accentBright
    )
}
