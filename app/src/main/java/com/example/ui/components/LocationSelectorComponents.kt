package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.AppLanguage
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.i18n.LocalStrings

enum class LocationPickerStep {
    STATE, DISTRICT, CITY
}

@Composable
fun LocationSelectorChip(
    locationFilter: LocationFilter,
    language: AppLanguage,
    onFilterSelected: (LocationFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }
    val displayText = remember(locationFilter, language) {
        IndianCities.formatFilterChipLabel(locationFilter, language)
    }

    Surface(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag("city_selector_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationOn,
                contentDescription = "Select State, District or City",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = displayText,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 120.dp)
            )
            Icon(
                imageVector = Icons.Filled.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    if (showPicker) {
        StateDistrictCityPickerDialog(
            initialFilter = locationFilter,
            language = language,
            allowAllScope = true,
            onDismiss = { showPicker = false },
            onConfirm = { chosen ->
                onFilterSelected(chosen)
                showPicker = false
            }
        )
    }
}

@Composable
fun StateDistrictCityField(
    selectedCity: String,
    onCitySelected: (String) -> Unit,
    label: String,
    language: AppLanguage = AppLanguage.ENGLISH,
    modifier: Modifier = Modifier
) {
    val strings = LocalStrings.current
    val resolvedCity = remember(selectedCity) {
        IndianCities.findByName(selectedCity) ?: IndianCities.all.first()
    }
    var pickerStep by remember { mutableStateOf<LocationPickerStep?>(null) }

    val stateLabel = if (language == AppLanguage.HINDI) resolvedCity.stateHi else resolvedCity.state
    val districtLabel = if (language == AppLanguage.HINDI) resolvedCity.districtHi else resolvedCity.districtEn
    val cityLabel = if (language == AppLanguage.HINDI) resolvedCity.nameHi else resolvedCity.nameEn

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("state_district_city_field")
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable { pickerStep = LocationPickerStep.STATE }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "$cityLabel • $districtLabel, $stateLabel",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Filled.EditLocationAlt,
                        contentDescription = strings.selectLocationTitle,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // 3-step quick jump pills for State, District, City
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssistChip(
                        onClick = { pickerStep = LocationPickerStep.STATE },
                        label = {
                            Text(
                                text = "${strings.stateLabel}: $stateLabel",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("form_pick_state_button")
                    )
                    AssistChip(
                        onClick = { pickerStep = LocationPickerStep.DISTRICT },
                        label = {
                            Text(
                                text = "${strings.districtLabel}: $districtLabel",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("form_pick_district_button")
                    )
                    AssistChip(
                        onClick = { pickerStep = LocationPickerStep.CITY },
                        label = {
                            Text(
                                text = "${strings.cityTownLabel}: $cityLabel",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("form_pick_city_button")
                    )
                }
            }
        }
    }

    pickerStep?.let { step ->
        StateDistrictCityPickerDialog(
            initialFilter = LocationFilter(
                state = resolvedCity.state,
                district = resolvedCity.districtEn,
                city = resolvedCity.nameEn
            ),
            initialStep = step,
            language = language,
            allowAllScope = false,
            onDismiss = { pickerStep = null },
            onConfirm = { chosen ->
                val finalCity = if (chosen.city != IndianCities.ALL && chosen.city.isNotBlank()) {
                    chosen.city
                } else {
                    IndianCities.citiesForDistrict(chosen.state, chosen.district).firstOrNull()?.nameEn
                        ?: IndianCities.citiesInState(chosen.state).firstOrNull()?.nameEn
                        ?: resolvedCity.nameEn
                }
                onCitySelected(finalCity)
                pickerStep = null
            }
        )
    }
}

@Composable
fun StateDistrictCityPickerDialog(
    initialFilter: LocationFilter,
    language: AppLanguage,
    allowAllScope: Boolean,
    initialStep: LocationPickerStep? = null,
    onDismiss: () -> Unit,
    onConfirm: (LocationFilter) -> Unit
) {
    val strings = LocalStrings.current
    var searchQuery by remember { mutableStateOf("") }

    var draftState by remember {
        mutableStateOf(
            if (initialFilter.isAllIndia) "" else initialFilter.state
        )
    }
    var draftDistrict by remember {
        mutableStateOf(
            if (initialFilter.district == IndianCities.ALL) "" else initialFilter.district
        )
    }
    var activeStep by remember {
        mutableStateOf(
            initialStep ?: when {
                initialFilter.isAllIndia -> LocationPickerStep.STATE
                initialFilter.district == IndianCities.ALL || initialFilter.district.isBlank() -> LocationPickerStep.DISTRICT
                else -> LocationPickerStep.CITY
            }
        )
    }

    val districtsInDraftState = remember(draftState) {
        if (draftState.isBlank()) emptyList() else IndianCities.districtsForState(draftState)
    }
    val citiesInDraftDistrict = remember(draftState, draftDistrict) {
        if (draftState.isBlank() || draftDistrict.isBlank()) emptyList()
        else IndianCities.citiesForDistrict(draftState, draftDistrict)
    }
    val searchResults = remember(searchQuery) {
        IndianCities.search(searchQuery)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .heightIn(max = 680.dp)
                .testTag("location_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.selectLocationTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("location_dialog_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = strings.cancel)
                    }
                }

                // Instant bilingual search input
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = strings.searchLocationHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("location_search_input")
                )

                if (searchQuery.isNotBlank()) {
                    // Instant Search Results across States, Districts, and Cities
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (searchResults.states.isNotEmpty()) {
                            item {
                                Text(
                                    text = "${strings.stateLabel} (${searchResults.states.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(searchResults.states, key = { "s_${it.nameEn}" }) { state ->
                                LocationOptionRow(
                                    title = if (language == AppLanguage.HINDI) state.nameHi else state.nameEn,
                                    subtitle = if (language == AppLanguage.HINDI) state.nameEn else state.nameHi,
                                    badge = strings.stateLabel,
                                    onClick = {
                                        draftState = state.nameEn
                                        draftDistrict = ""
                                        searchQuery = ""
                                        activeStep = LocationPickerStep.DISTRICT
                                    }
                                )
                            }
                        }

                        if (searchResults.districts.isNotEmpty()) {
                            item {
                                Text(
                                    text = "${strings.districtLabel} (${searchResults.districts.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            items(searchResults.districts, key = { "d_${it.stateEn}_${it.nameEn}" }) { dist ->
                                val title = if (language == AppLanguage.HINDI) dist.nameHi else dist.nameEn
                                val sub = if (language == AppLanguage.HINDI) "${dist.nameEn} • ${dist.stateHi}" else "${dist.nameHi} • ${dist.stateEn}"
                                LocationOptionRow(
                                    title = title,
                                    subtitle = sub,
                                    badge = strings.districtLabel,
                                    onClick = {
                                        draftState = dist.stateEn
                                        draftDistrict = dist.nameEn
                                        searchQuery = ""
                                        activeStep = LocationPickerStep.CITY
                                    }
                                )
                            }
                        }

                        if (searchResults.cities.isNotEmpty()) {
                            item {
                                Text(
                                    text = "${strings.cityTownLabel} (${searchResults.cities.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                            items(searchResults.cities, key = { "c_${it.state}_${it.districtEn}_${it.nameEn}" }) { city ->
                                val title = if (language == AppLanguage.HINDI) city.nameHi else city.nameEn
                                val sub = if (language == AppLanguage.HINDI)
                                    "${city.districtHi}, ${city.stateHi}" else "${city.districtEn}, ${city.state}"
                                LocationOptionRow(
                                    title = title,
                                    subtitle = sub,
                                    badge = strings.cityTownLabel,
                                    onClick = {
                                        onConfirm(LocationFilter(city.state, city.districtEn, city.nameEn))
                                    }
                                )
                            }
                        }

                        if (searchResults.states.isEmpty() && searchResults.districts.isEmpty() && searchResults.cities.isEmpty()) {
                            item {
                                EmptyModuleState(
                                    icon = Icons.Filled.LocationOff,
                                    title = if (language == AppLanguage.HINDI) "कोई स्थान नहीं मिला" else "No location matched",
                                    subtitle = if (language == AppLanguage.HINDI) "कोई अन्य राज्य, जिला या शहर लिखें।" else "Try another state, district, or city name."
                                )
                            }
                        }
                    }
                } else {
                    // Quick All India + Popular Cities strip
                    if (allowAllScope) {
                        Surface(
                            onClick = { onConfirm(LocationFilter()) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (initialFilter.isAllIndia) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("location_all_india_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = strings.allStates,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (initialFilter.isAllIndia) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    // Popular Cities quick-select strip
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = strings.popularCitiesTitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IndianCities.popularCities, key = { it.nameEn }) { popCity ->
                                val selected = initialFilter.city.equals(popCity.nameEn, ignoreCase = true)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onConfirm(LocationFilter(popCity.state, popCity.districtEn, popCity.nameEn))
                                    },
                                    label = {
                                        Text(if (language == AppLanguage.HINDI) popCity.nameHi else popCity.nameEn)
                                    }
                                )
                            }
                        }
                    }

                    // 3-Step Cascading Navigation Tabs: State -> District -> City (scrollable so full names never clip)
                    val statePillText = if (draftState.isBlank()) {
                        "1. ${strings.stateLabel}"
                    } else {
                        val st = IndianCities.findState(draftState)
                        if (language == AppLanguage.HINDI) st?.nameHi ?: draftState else st?.nameEn ?: draftState
                    }
                    val districtPillText = if (draftDistrict.isBlank()) {
                        "2. ${strings.districtLabel}"
                    } else {
                        val d = districtsInDraftState.firstOrNull { it.nameEn == draftDistrict }
                        if (language == AppLanguage.HINDI) d?.nameHi ?: draftDistrict else d?.nameEn ?: draftDistrict
                    }
                    val cityPillText = "3. ${strings.cityTownLabel}"

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "step_state") {
                            FilterChip(
                                selected = activeStep == LocationPickerStep.STATE,
                                onClick = { activeStep = LocationPickerStep.STATE },
                                label = { Text(statePillText, maxLines = 1) },
                                modifier = Modifier.testTag("location_step_state")
                            )
                        }
                        item(key = "arrow_1") {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        item(key = "step_district") {
                            FilterChip(
                                selected = activeStep == LocationPickerStep.DISTRICT,
                                enabled = draftState.isNotBlank(),
                                onClick = { activeStep = LocationPickerStep.DISTRICT },
                                label = { Text(districtPillText, maxLines = 1) },
                                modifier = Modifier.testTag("location_step_district")
                            )
                        }
                        item(key = "arrow_2") {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        item(key = "step_city") {
                            FilterChip(
                                selected = activeStep == LocationPickerStep.CITY,
                                enabled = draftDistrict.isNotBlank(),
                                onClick = { activeStep = LocationPickerStep.CITY },
                                label = { Text(cityPillText, maxLines = 1) },
                                modifier = Modifier.testTag("location_step_city")
                            )
                        }
                    }

                    // Active step summary header with full count
                    val stepSummary = when (activeStep) {
                        LocationPickerStep.STATE -> {
                            val total = IndianCities.states.size
                            if (language == AppLanguage.HINDI) "$total राज्य एवं केंद्र शासित प्रदेश"
                            else "$total States & Union Territories"
                        }
                        LocationPickerStep.DISTRICT -> {
                            val stObj = IndianCities.findState(draftState)
                            val stName = if (language == AppLanguage.HINDI) stObj?.nameHi ?: draftState else stObj?.nameEn ?: draftState
                            val count = districtsInDraftState.size
                            if (language == AppLanguage.HINDI) "$stName • $count जिले"
                            else "$stName • $count ${if (count == 1) "District" else "Districts"}"
                        }
                        LocationPickerStep.CITY -> {
                            val dObj = districtsInDraftState.firstOrNull { it.nameEn == draftDistrict }
                            val dName = if (language == AppLanguage.HINDI) dObj?.nameHi ?: draftDistrict else dObj?.nameEn ?: draftDistrict
                            val count = citiesInDraftDistrict.size
                            if (language == AppLanguage.HINDI) "$dName • $count शहर/कस्बे"
                            else "$dName • $count ${if (count == 1) "City/Town" else "Cities/Towns"}"
                        }
                    }
                    Text(
                        text = stepSummary,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .testTag("location_step_summary")
                    )

                    // Cascading Options List
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        when (activeStep) {
                            LocationPickerStep.STATE -> {
                                items(IndianCities.states, key = { "st_${it.nameEn}" }) { state ->
                                    val distCount = IndianCities.districtsForState(state.nameEn).size
                                    val isCurrent = draftState.equals(state.nameEn, ignoreCase = true)
                                    val distUnit = if (distCount == 1) "District" else "Districts"
                                    LocationOptionRow(
                                        title = if (language == AppLanguage.HINDI) state.nameHi else state.nameEn,
                                        subtitle = if (language == AppLanguage.HINDI)
                                            "${state.nameEn} • $distCount जिले"
                                        else "${state.nameHi} • $distCount $distUnit",
                                        badge = null,
                                        isSelected = isCurrent,
                                        modifier = Modifier.testTag("state_opt_${state.nameEn.lowercase().replace(" ", "_")}"),
                                        onClick = {
                                            draftState = state.nameEn
                                            draftDistrict = ""
                                            activeStep = LocationPickerStep.DISTRICT
                                        }
                                    )
                                }
                            }

                            LocationPickerStep.DISTRICT -> {
                                if (allowAllScope && draftState.isNotBlank()) {
                                    item(key = "all_dist") {
                                        val stateDisplay = IndianCities.findState(draftState)?.let {
                                            if (language == AppLanguage.HINDI) it.nameHi else it.nameEn
                                        } ?: draftState
                                        LocationOptionRow(
                                            title = "${strings.allDistricts} ($stateDisplay)",
                                            subtitle = if (language == AppLanguage.HINDI)
                                                "पूरे राज्य की पोस्ट और लोग देखें"
                                            else "Show listings across the entire state",
                                            badge = strings.stateLabel,
                                            isSelected = initialFilter.state == draftState && initialFilter.district == IndianCities.ALL,
                                            modifier = Modifier.testTag("location_whole_state_button"),
                                            onClick = {
                                                onConfirm(LocationFilter(draftState, IndianCities.ALL, IndianCities.ALL))
                                            }
                                        )
                                    }
                                }
                                items(districtsInDraftState, key = { "dist_${it.stateEn}_${it.nameEn}" }) { dist ->
                                    val cityCount = IndianCities.citiesForDistrict(dist.stateEn, dist.nameEn).size
                                    val isCurrent = draftDistrict.equals(dist.nameEn, ignoreCase = true)
                                    val cityUnit = if (cityCount == 1) "City/Town" else "Cities/Towns"
                                    LocationOptionRow(
                                        title = if (language == AppLanguage.HINDI) dist.nameHi else dist.nameEn,
                                        subtitle = if (language == AppLanguage.HINDI)
                                            "${dist.nameEn} • $cityCount शहर/कस्बे"
                                        else "${dist.nameHi} • $cityCount $cityUnit",
                                        badge = null,
                                        isSelected = isCurrent,
                                        modifier = Modifier.testTag("district_opt_${dist.nameEn.lowercase().replace(" ", "_")}"),
                                        onClick = {
                                            draftDistrict = dist.nameEn
                                            activeStep = LocationPickerStep.CITY
                                        }
                                    )
                                }
                            }

                            LocationPickerStep.CITY -> {
                                if (allowAllScope && draftState.isNotBlank() && draftDistrict.isNotBlank()) {
                                    item(key = "all_city") {
                                        val distDisplay = districtsInDraftState.firstOrNull { it.nameEn == draftDistrict }?.let {
                                            if (language == AppLanguage.HINDI) it.nameHi else it.nameEn
                                        } ?: draftDistrict
                                        LocationOptionRow(
                                            title = "${strings.allCities} ($distDisplay)",
                                            subtitle = if (language == AppLanguage.HINDI)
                                                "पूरे जिले के सभी शहर चुनें"
                                            else "Include all towns & cities in this district",
                                            badge = strings.districtLabel,
                                            isSelected = initialFilter.state == draftState &&
                                                initialFilter.district == draftDistrict &&
                                                initialFilter.city == IndianCities.ALL,
                                            modifier = Modifier.testTag("location_whole_district_button"),
                                            onClick = {
                                                onConfirm(LocationFilter(draftState, draftDistrict, IndianCities.ALL))
                                            }
                                        )
                                    }
                                }
                                items(citiesInDraftDistrict, key = { "ct_${it.state}_${it.districtEn}_${it.nameEn}" }) { city ->
                                    val isCurrent = initialFilter.city.equals(city.nameEn, ignoreCase = true)
                                    LocationOptionRow(
                                        title = if (language == AppLanguage.HINDI) city.nameHi else city.nameEn,
                                        subtitle = if (language == AppLanguage.HINDI)
                                            "${city.nameEn} • ${city.districtHi}, ${city.stateHi}"
                                        else "${city.nameHi} • ${city.districtEn}, ${city.state}",
                                        badge = null,
                                        isSelected = isCurrent,
                                        modifier = Modifier.testTag("city_opt_${city.nameEn.lowercase().replace(" ", "_")}"),
                                        onClick = {
                                            onConfirm(LocationFilter(city.state, city.districtEn, city.nameEn))
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationOptionRow(
    title: String,
    subtitle: String,
    badge: String?,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (!badge.isNullOrBlank()) {
                    StatusPill(text = badge)
                }
                Icon(
                    imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
