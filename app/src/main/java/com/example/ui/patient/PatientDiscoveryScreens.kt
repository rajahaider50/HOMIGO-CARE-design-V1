/**
 * HOMIGO CARE — Patient Discovery Screens (PA-05 Home, PA-06 Categories, PA-07 Doctor List + Filter + Sort, PA-08 Doctor Detail)
 * Technology: Kotlin / Jetpack Compose Material 3
 */
package com.example.ui.patient

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PatientDestination
import com.example.data.PatientWorkspaceSnapshot
import com.example.data.ProfessionalProfile
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HomigoButton
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoSearchBar
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.RatingStarsBadge
import com.example.ui.components.StatusBadge
import com.example.ui.components.officialCategoryIcon
import com.example.ui.theme.BorderTeal
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.GreyText
import com.example.ui.theme.LightTealBg
import com.example.ui.theme.LocalHomigoStrings
import com.example.ui.theme.PrimaryTeal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftDangerBg

@Composable
fun PatientHomeScreen(
    snapshot: PatientWorkspaceSnapshot,
    onSearchQuery: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onQuickFilter: ((DoctorFilterState) -> DoctorFilterState) -> Unit,
    onOpenDoctorDetail: (String) -> Unit,
    onNavigate: (PatientDestination) -> Unit,
    onTrackAppointment: (String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var searchDraft by remember { mutableStateOf("") }
    var greetingVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { greetingVisible = true }

    val upcoming = remember(snapshot.appointments) {
        snapshot.appointments.firstOrNull { it.status.lowercase() in listOf("pending", "confirmed", "on_way", "arrived", "in_progress") }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AnimatedVisibility(visible = greetingVisible, enter = slideInVertically(initialOffsetY = { 24 })) {
                HomigoCard(containerColor = PureWhite) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Assalam-o-Alaikum, ${snapshot.profile.name.substringBefore(" (")}", style = MaterialTheme.typography.titleLarge, color = DeepTeal)
                                Text("${snapshot.profile.city} • ${snapshot.profile.area.ifBlank { "Home Care" }}", style = MaterialTheme.typography.bodySmall, color = GreyText)
                            }
                            OutlinedButton(
                                onClick = { onNavigate(PatientDestination.EMERGENCY) },
                                border = BorderStroke(1.dp, DangerRed),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("pa_home_emergency_button")
                            ) {
                                Icon(Icons.Filled.Emergency, contentDescription = "Emergency 1122", tint = DangerRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("1122", color = DangerRed, fontWeight = FontWeight.Bold)
                            }
                        }
                        HomigoSearchBar(
                            query = searchDraft,
                            onQueryChange = { searchDraft = it },
                            placeholder = "Search doctor, nurse, physio, city...",
                            testTag = "pa_home_search"
                        )
                        if (searchDraft.isNotBlank()) {
                            HomigoButton(
                                text = "Search \"${searchDraft.trim()}\"",
                                onClick = { onSearchQuery(searchDraft.trim()) },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "pa_home_search_submit"
                            )
                        }
                    }
                }
            }
        }

        if (upcoming != null) {
            item {
                HomigoCard(
                    onClick = { onTrackAppointment(upcoming.id) },
                    containerColor = LightTealBg
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Active Visit • Arrival OTP: ${upcoming.arrivalOtp}", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
                            Text("${upcoming.professionalName} • ${upcoming.scheduledSlot}", style = MaterialTheme.typography.bodyMedium)
                        }
                        StatusBadge(upcoming.status)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.categoriesTitle, style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { onNavigate(PatientDestination.CATEGORIES) }) {
                    Text("View All", color = PrimaryTeal)
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(snapshot.categories, key = { it.id }) { cat ->
                    val count = snapshot.approvedProfessionals.count { it.category.equals(cat.name, ignoreCase = true) }
                    HomigoCard(
                        onClick = { onSelectCategory(cat.name) },
                        modifier = Modifier.width(120.dp).testTag("pa_cat_${cat.name}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(color = LightTealBg, shape = RoundedCornerShape(12.dp)) {
                                Icon(
                                    imageVector = officialCategoryIcon(cat.iconKey),
                                    contentDescription = cat.name,
                                    tint = PrimaryTeal,
                                    modifier = Modifier.padding(10.dp).size(24.dp)
                                )
                            }
                            Text(cat.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            Text("$count verified", style = MaterialTheme.typography.labelSmall, color = GreyText)
                        }
                    }
                }
            }
        }

        item {
            Text("Quick Filters", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            onQuickFilter { it.copy(todayOnly = true) }
                            onNavigate(PatientDestination.DOCTOR_LIST)
                        },
                        label = { Text("Today Available") }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            onQuickFilter { it.copy(visitMode = "Home") }
                            onNavigate(PatientDestination.DOCTOR_LIST)
                        },
                        label = { Text("Home Visit") }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            onQuickFilter { it.copy(visitMode = "Online") }
                            onNavigate(PatientDestination.DOCTOR_LIST)
                        },
                        label = { Text("Online Video") }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = {
                            onQuickFilter { it.copy(maxFeePkr = 2500L) }
                            onNavigate(PatientDestination.DOCTOR_LIST)
                        },
                        label = { Text("Under PKR 2,500") }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Top Verified Professionals (${snapshot.approvedProfessionals.size})", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { onNavigate(PatientDestination.DOCTOR_LIST) }) {
                    Text("Filter & Sort", color = PrimaryTeal)
                }
            }
        }

        items(snapshot.approvedProfessionals, key = { it.id }) { doc ->
            ProfessionalListCard(doc = doc, onClick = { onOpenDoctorDetail(doc.id) })
        }

        item {
            HomigoCard(containerColor = SoftDangerBg, onClick = { onNavigate(PatientDestination.EMERGENCY) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Emergency, contentDescription = "Emergency 1122", tint = DangerRed)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Need Urgent Emergency Help?", style = MaterialTheme.typography.titleSmall, color = DangerRed)
                        Text("HOMIGO is not an ambulance service. Tap to call Rescue 1122.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PatientCategoriesScreen(
    snapshot: PatientWorkspaceSnapshot,
    onSelectCategory: (String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.categoriesTitle, style = MaterialTheme.typography.headlineSmall)
            Text("Tap any clinical category to browse verified professionals.", style = MaterialTheme.typography.bodyMedium)
        }
        items(snapshot.categories, key = { it.id }) { cat ->
            val proCount = snapshot.approvedProfessionals.count { it.category.equals(cat.name, ignoreCase = true) }
            val srvCount = snapshot.services.count { it.categoryName.equals(cat.name, ignoreCase = true) }
            HomigoCard(onClick = { onSelectCategory(cat.name) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(color = LightTealBg, shape = RoundedCornerShape(14.dp)) {
                        Icon(
                            imageVector = officialCategoryIcon(cat.iconKey),
                            contentDescription = cat.name,
                            tint = PrimaryTeal,
                            modifier = Modifier.padding(12.dp).size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleMedium)
                        Text(cat.description, style = MaterialTheme.typography.bodyMedium)
                        Text("$proCount professionals • $srvCount services", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDoctorListScreen(
    snapshot: PatientWorkspaceSnapshot,
    filterState: DoctorFilterState,
    filteredDoctors: List<ProfessionalProfile>,
    onUpdateFilter: ((DoctorFilterState) -> DoctorFilterState) -> Unit,
    onClearFilters: () -> Unit,
    onOpenDoctorDetail: (String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    var showFilterSheet by remember { mutableStateOf(false) }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }, containerColor = PureWhite) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Filter & Sort Professionals", style = MaterialTheme.typography.titleLarge)

                Text("City", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Lahore", "Karachi", "Islamabad", "Rawalpindi")) { city ->
                        FilterChip(
                            selected = filterState.city == city,
                            onClick = { onUpdateFilter { it.copy(city = city) } },
                            label = { Text(city) }
                        )
                    }
                }

                Text("Gender & Visit Mode", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Female", "Male").forEach { g ->
                        FilterChip(selected = filterState.gender == g, onClick = { onUpdateFilter { it.copy(gender = g) } }, label = { Text(g) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Home", "Online").forEach { mode ->
                        FilterChip(selected = filterState.visitMode == mode, onClick = { onUpdateFilter { it.copy(visitMode = mode) } }, label = { Text(mode) })
                    }
                }

                Text("Language", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "English", "Urdu", "Punjabi", "Sindhi")) { lang ->
                        FilterChip(selected = filterState.language == lang, onClick = { onUpdateFilter { it.copy(language = lang) } }, label = { Text(lang) })
                    }
                }

                Text("Max Fee: PKR ${filterState.maxFeePkr}", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = filterState.maxFeePkr.toFloat(),
                    onValueChange = { v -> onUpdateFilter { it.copy(maxFeePkr = v.toLong()) } },
                    valueRange = 1000f..5000f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Available Today Only", style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = filterState.todayOnly, onCheckedChange = { v -> onUpdateFilter { it.copy(todayOnly = v) } })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Min Rating 4.8★", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = filterState.minRating >= 4.8,
                        onCheckedChange = { v -> onUpdateFilter { it.copy(minRating = if (v) 4.8 else 0.0) } }
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onClearFilters(); showFilterSheet = false }, modifier = Modifier.weight(1f)) {
                        Text(strings.clearFilters)
                    }
                    HomigoButton(text = "Apply (${filteredDoctors.size})", onClick = { showFilterSheet = false }, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomigoSearchBar(
                query = filterState.query,
                onQueryChange = { q -> onUpdateFilter { it.copy(query = q) } },
                placeholder = "Search doctor, speciality, area...",
                testTag = "pa_doctor_search_input"
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val cats = listOf("All") + snapshot.categories.map { it.name }
                items(cats) { c ->
                    FilterChip(
                        selected = filterState.category == c,
                        onClick = { onUpdateFilter { it.copy(category = c) } },
                        label = { Text(c) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = LightTealBg)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showFilterSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("pa_open_filter_sheet")
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("All Filters")
                }
                val nextSort = DoctorSortOption.entries[(filterState.sortOption.ordinal + 1) % DoctorSortOption.entries.size]
                OutlinedButton(
                    onClick = { onUpdateFilter { it.copy(sortOption = nextSort) } },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("pa_cycle_sort_button")
                ) {
                    Icon(Icons.Filled.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(filterState.sortOption.label, maxLines = 1)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.resultsCount(filteredDoctors.size), style = MaterialTheme.typography.labelLarge, color = GreyText)
                if (filterState.hasActiveFilters) {
                    TextButton(onClick = onClearFilters, modifier = Modifier.testTag("pa_clear_doctor_filters")) {
                        Text(strings.clearFilters, color = PrimaryTeal)
                    }
                }
            }
        }

        if (filteredDoctors.isEmpty()) {
            item { EmptyStateCard(onClearFilters = onClearFilters) }
        } else {
            items(filteredDoctors, key = { it.id }) { doc ->
                ProfessionalListCard(doc = doc, onClick = { onOpenDoctorDetail(doc.id) })
            }
        }
    }
}

@Composable
fun ProfessionalListCard(doc: ProfessionalProfile, onClick: () -> Unit) {
    HomigoCard(onClick = onClick, modifier = Modifier.testTag("pa_doc_card_${doc.id}")) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(name = doc.name, photoUrl = doc.photoUrl, sizeDp = 52)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(doc.name, style = MaterialTheme.typography.titleMedium)
                    Text("${doc.speciality} • ${doc.experienceYears} yrs exp", style = MaterialTheme.typography.bodySmall, color = GreyText)
                    Text("${doc.city} (${doc.area}) • ${doc.gender}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                }
                RatingStarsBadge(doc.rating, doc.reviewCount)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(doc.verificationBadge)
                Text("Fee: PKR ${doc.feePkr} (Sim)", style = MaterialTheme.typography.labelLarge, color = DeepTeal)
            }
        }
    }
}

@Composable
fun PatientDoctorDetailScreen(
    snapshot: PatientWorkspaceSnapshot,
    professional: ProfessionalProfile?,
    onBookNow: (String) -> Unit
) {
    val strings = LocalHomigoStrings.current
    if (professional == null) {
        EmptyStateCard(onClearFilters = {})
        return
    }
    val reviews = remember(snapshot.reviews, professional.id) {
        snapshot.reviews.filter { it.professionalId == professional.id }
    }
    val matchingServices = remember(snapshot.services, professional.category) {
        snapshot.services.filter { it.categoryName.equals(professional.category, ignoreCase = true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(name = professional.name, photoUrl = professional.photoUrl, sizeDp = 64)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(professional.name, style = MaterialTheme.typography.titleLarge)
                            Text("${professional.category} • ${professional.speciality}", style = MaterialTheme.typography.bodyMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${professional.verificationBadge} • ${professional.licenceNo}", style = MaterialTheme.typography.labelSmall, color = PrimaryTeal)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RatingStarsBadge(professional.rating, professional.reviewCount)
                        StatusBadge(if (professional.availabilityToday) "Available Today" else "Next Day")
                    }
                    Text(professional.bio, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider(color = BorderTeal)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${professional.city}, ${professional.area} • Languages: ${professional.languages.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Transparent Fee Breakup (Simulated PKR)", style = MaterialTheme.typography.titleMedium)
                    }
                    val srv = matchingServices.firstOrNull()
                    val platformFee = srv?.platformFeePkr ?: 200L
                    val travelFee = srv?.travelFeePkr ?: 300L
                    Text("Professional Fee: PKR ${professional.feePkr}", style = MaterialTheme.typography.bodyMedium)
                    Text("Platform Fee: PKR $platformFee", style = MaterialTheme.typography.bodyMedium)
                    Text("Home Visit Travel Fee: PKR $travelFee (PKR 0 for Online)", style = MaterialTheme.typography.bodyMedium)
                    Text("Total Home Visit: PKR ${professional.feePkr + platformFee + travelFee}", style = MaterialTheme.typography.titleSmall, color = DeepTeal)
                }
            }
        }

        item {
            HomigoCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = PrimaryTeal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Next Available Slots", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("Today 04:30 PM • Today 07:00 PM • Tomorrow 11:00 AM", style = MaterialTheme.typography.bodyMedium, color = DeepTeal)
                    HomigoButton(
                        text = strings.bookAppointmentLabel,
                        onClick = { onBookNow(professional.id) },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "pa_detail_book_button"
                    )
                }
            }
        }

        item {
            Text("Patient Reviews (${reviews.size})", style = MaterialTheme.typography.titleMedium)
        }
        items(reviews, key = { it.id }) { rev ->
            HomigoCard {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rev.patientName, style = MaterialTheme.typography.titleSmall)
                        RatingStarsBadge(rev.rating, 1L)
                    }
                    Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
