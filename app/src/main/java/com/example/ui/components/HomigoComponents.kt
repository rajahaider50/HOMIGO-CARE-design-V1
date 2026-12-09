/**
 * HOMIGO CARE — Shared Reusable Material 3 Design System Components (Master PDF v6.0 Section 3)
 * Technology: Kotlin / Jetpack Compose
 */
package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.FilterListOff
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.data.AppLanguage
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GreyText
import com.example.ui.theme.InkText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SectionSurface
import com.example.ui.theme.SoftDangerBg
import com.example.ui.theme.SoftGoldBg
import com.example.ui.theme.SoftSuccessBg
import com.example.ui.theme.SoftWarningBg
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.UrduNastaliqFontFamily
import com.example.ui.theme.WarningAmber

fun officialCategoryIcon(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "medical_services", "doctor" -> Icons.Filled.MedicalServices
    "healing", "nurse" -> Icons.Filled.Healing
    "accessibility_new", "physio" -> Icons.Filled.AccessibilityNew
    "biotech", "lab" -> Icons.Filled.Biotech
    "local_pharmacy", "pharmacy" -> Icons.Filled.LocalPharmacy
    "home", "caregiver" -> Icons.Filled.Home
    "videocam", "online" -> Icons.Filled.Videocam
    "emergency" -> Icons.Filled.Emergency
    else -> Icons.AutoMirrored.Filled.Assignment
}

@Composable
fun PrototypeDisclaimerBanner(
    isDemoMode: Boolean,
    onEmergencyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHomigoStrings.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SoftWarningBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = "Prototype safety disclaimer",
                tint = WarningAmber,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.prototypeBanner,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = InkText,
                        fontFamily = if (strings.language == AppLanguage.URDU_NASTALIQ) UrduNastaliqFontFamily else MaterialTheme.typography.labelSmall.fontFamily
                    )
                )
                Text(
                    text = if (isDemoMode) strings.demoModeBanner else strings.liveFirebaseBanner,
                    style = MaterialTheme.typography.labelSmall.copy(color = GreyText)
                )
            }
            TextButton(
                onClick = onEmergencyClick,
                modifier = Modifier.testTag("banner_emergency_1122")
            ) {
                Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("1122", color = DangerRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun HomigoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = PureWhite,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    } else {
        modifier.fillMaxWidth()
    }
    Card(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, BorderTeal),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        content = content
    )
}

@Composable
fun HomigoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = PrimaryTeal,
    icon: ImageVector? = null,
    testTag: String = "homigo_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "buttonScale")
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = PureWhite
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .scale(scale)
            .testTag(testTag)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val normalized = status.lowercase()
    val (bg, fg, icon, label) = when {
        normalized in listOf("approved", "confirmed", "paid", "active", "resolved", "closed", "verified (demo)") ->
            Quad(SoftSuccessBg, SuccessGreen, Icons.Filled.CheckCircle, status.replaceFirstChar { it.uppercase() })
        normalized in listOf("pending", "upcoming", "assigned", "on_way", "open", "arrived", "in_progress") ->
            Quad(SoftWarningBg, WarningAmber, Icons.Filled.Schedule, status.replace("_", " ").replaceFirstChar { it.uppercase() })
        normalized in listOf("rejected", "cancelled", "blocked", "refunded", "suspended", "emergency") ->
            Quad(SoftDangerBg, DangerRed, if (normalized == "blocked") Icons.Filled.Block else Icons.Filled.Cancel, status.replaceFirstChar { it.uppercase() })
        else ->
            Quad(LightTealBg, PrimaryTeal, Icons.Filled.Info, status.replaceFirstChar { it.uppercase() })
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = fg,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1
            )
        }
    }
}

@Composable
fun StatusBadge(
    text: String,
    color: Color,
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.28f))
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun InitialsAvatar(
    name: String,
    photoUrl: String = "",
    size: Dp,
    modifier: Modifier = Modifier
) = InitialsAvatar(name = name, photoUrl = photoUrl, sizeDp = size.value.toInt(), modifier = modifier)

@Composable
fun InitialsAvatar(
    name: String,
    photoUrl: String = "",
    sizeDp: Int = 48,
    modifier: Modifier = Modifier
) {
    val initials = remember(name) {
        name.split(" ")
            .filter { it.isNotBlank() && !it.startsWith("(") }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "HC" }
    }
    val boxModifier = modifier
        .size(sizeDp.dp)
        .clip(CircleShape)
        .background(LightTealBg)
        .semantics { contentDescription = "Avatar for $name" }

    if (photoUrl.startsWith("http://") || photoUrl.startsWith("https://") || photoUrl.startsWith("content://")) {
        SubcomposeAsyncImage(
            model = photoUrl,
            contentDescription = "Photo of $name",
            contentScale = ContentScale.Crop,
            modifier = boxModifier,
            loading = {
                Box(contentAlignment = Alignment.Center) {
                    Text(initials, color = PrimaryTeal, fontWeight = FontWeight.Bold)
                }
            },
            error = {
                Box(contentAlignment = Alignment.Center) {
                    Text(initials, color = PrimaryTeal, fontWeight = FontWeight.Bold)
                }
            }
        )
    } else {
        Box(modifier = boxModifier, contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                color = PrimaryTeal,
                fontWeight = FontWeight.Bold,
                fontSize = (sizeDp / 3).sp
            )
        }
    }
}

@Composable
fun HomigoSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    testTag: String = "search_input"
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, color = GreyText, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = PrimaryTeal) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = GreyText)
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryTeal,
            unfocusedBorderColor = BorderTeal,
            focusedContainerColor = PureWhite,
            unfocusedContainerColor = PureWhite
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag)
    )
}

@Composable
fun FilterBarRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    resultCount: Int,
    onClearFilters: () -> Unit,
    hasActiveFilters: Boolean,
    modifier: Modifier = Modifier
) {
    val strings = LocalHomigoStrings.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(options) { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(option) },
                    label = {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) DeepTeal else GreyText
                            )
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = LightTealBg,
                        containerColor = PureWhite
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = BorderTeal,
                        selectedBorderColor = PrimaryTeal
                    ),
                    modifier = Modifier.heightIn(min = 36.dp)
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.resultsCount(resultCount),
                style = MaterialTheme.typography.labelSmall.copy(color = GreyText, fontWeight = FontWeight.SemiBold)
            )
            if (hasActiveFilters) {
                TextButton(
                    onClick = onClearFilters,
                    modifier = Modifier.testTag("clear_filters_button")
                ) {
                    Icon(Icons.Filled.FilterListOff, contentDescription = null, modifier = Modifier.size(16.dp), tint = PrimaryTeal)
                    Spacer(Modifier.width(4.dp))
                    Text(strings.clearFilters, color = PrimaryTeal, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalHomigoStrings.current
    HomigoCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.FilterListOff,
                contentDescription = strings.emptyTitle,
                tint = PrimaryTeal,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = strings.emptyTitle,
                style = MaterialTheme.typography.titleMedium,
                color = InkText
            )
            HomigoButton(
                text = strings.emptyAction,
                onClick = onClearFilters,
                testTag = "empty_clear_filters_button"
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    HomigoCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.FilterListOff,
                contentDescription = message,
                tint = PrimaryTeal,
                modifier = Modifier.size(38.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = InkText
            )
            HomigoButton(
                text = actionLabel,
                onClick = onAction,
                testTag = "empty_action_button"
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = InkText)
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = GreyText
            )
        }
    }
}

@Composable
fun KpiStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    HomigoCard(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = accentColor.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.padding(7.dp).size(18.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = InkText),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = GreyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

fun appointmentStatusColor(status: String): Pair<Color, Color> = when (status.lowercase()) {
    "confirmed", "completed", "approved", "paid" -> SuccessGreen to SoftSuccessBg
    "pending", "on_way", "arrived", "in_progress", "upcoming" -> WarningAmber to SoftWarningBg
    "cancelled", "rejected" -> DangerRed to SoftDangerBg
    else -> PrimaryTeal to LightTealBg
}

@Composable
fun ShimmerSkeletonCard(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmerOffset"
    )
    val brush = Brush.linearGradient(
        colors = listOf(SectionSurface, BorderTeal.copy(alpha = 0.7f), SectionSurface),
        start = Offset(translate - 300f, 0f),
        end = Offset(translate, 200f)
    )
    HomigoCard(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.fillMaxWidth(0.55f).height(18.dp).clip(RoundedCornerShape(8.dp)).background(brush))
            Box(Modifier.fillMaxWidth(0.85f).height(14.dp).clip(RoundedCornerShape(8.dp)).background(brush))
            Box(Modifier.fillMaxWidth(0.4f).height(14.dp).clip(RoundedCornerShape(8.dp)).background(brush))
        }
    }
}

@Composable
fun RatingStarsBadge(rating: Double, count: Long) {
    Surface(
        color = SoftGoldBg,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Star, contentDescription = "Rating", tint = GoldAccent, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = String.format("%.1f (%d)", rating, count),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = InkText)
            )
        }
    }
}

@Composable
fun ReasonInputDialog(
    title: String,
    confirmLabel: String,
    confirmColor: Color = PrimaryTeal,
    initialReason: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var reason by remember { mutableStateOf(initialReason) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.reasonRequired, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        if (it.isNotBlank()) showError = false
                    },
                    label = { Text("Audit Reason") },
                    isError = showError,
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("audit_reason_input")
                )
                if (showError) {
                    Text("Please enter a short reason before continuing.", color = DangerRed, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            HomigoButton(
                text = confirmLabel,
                containerColor = confirmColor,
                onClick = {
                    if (reason.trim().length < 3) showError = true
                    else onConfirm(reason.trim())
                },
                testTag = "confirm_reason_button"
            )
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Emergency1122Sheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val strings = LocalHomigoStrings.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PureWhite,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Emergency, contentDescription = null, tint = DangerRed, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Text(strings.emergency1122, style = MaterialTheme.typography.headlineSmall, color = DangerRed)
            }
            Surface(
                color = SoftDangerBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f))
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = DangerRed)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = strings.emergencyNotResponse,
                        style = MaterialTheme.typography.bodyLarge.copy(color = InkText, fontWeight = FontWeight.Medium)
                    )
                }
            }
            Text(
                text = "Safety Rule: HOMIGO CARE never claims ambulance dispatch. Use official Rescue 1122 directly.",
                style = MaterialTheme.typography.bodyMedium
            )
            HomigoButton(
                text = strings.call1122Now,
                containerColor = DangerRed,
                icon = Icons.Filled.Call,
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122"))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "dial_1122_button"
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}
