package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.AppLanguage
import com.example.data.local.JobApplicationEntity
import com.example.data.local.JobServiceEntity
import com.example.data.local.UserEntity
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.ContactPosterButton
import com.example.ui.components.EmptyModuleState
import com.example.ui.components.PosterInfoBar
import com.example.ui.components.SectionHeaderRow
import com.example.ui.components.StateDistrictCityField
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalStrings

@Composable
fun JobsScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    jobs: List<JobServiceEntity>,
    myApplications: List<JobApplicationEntity>,
    usersById: Map<Long, UserEntity>,
    onCreateJob: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onApplyJob: (Long, String) -> Unit,
    onInspectPoster: (Long, String, String) -> Unit,
    onMessagePoster: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var kindFilter by remember { mutableStateOf("ALL") }
    var showCreate by remember { mutableStateOf(false) }
    var applyTarget by remember { mutableStateOf<JobServiceEntity?>(null) }
    val appliedIds = remember(myApplications) { myApplications.map { it.jobId }.toSet() }

    val filtered = remember(jobs, locationFilter, searchQuery, kindFilter) {
        jobs.filter { job ->
            val locOk = IndianCities.matchesLocation(job.city, job.state, locationFilter)
            val kindOk = kindFilter == "ALL" || job.kind == kindFilter
            val qOk = searchQuery.isBlank() ||
                job.title.contains(searchQuery, ignoreCase = true) ||
                job.companyOrService.contains(searchQuery, ignoreCase = true)
            locOk && kindOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeaderRow(
                title = strings.jobsServices,
                actionLabel = "+ ${strings.postListing}",
                onActionClick = { showCreate = true }
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All", "JOB" to "Jobs", "SERVICE" to "Local Services").forEach { (key, label) ->
                    FilterChip(
                        selected = kindFilter == key,
                        onClick = { kindFilter = key },
                        label = { Text(label) }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyModuleState(
                    icon = Icons.Filled.Work,
                    title = if (language == AppLanguage.HINDI) "कोई नौकरी या सेवा नहीं" else "No jobs or services found",
                    subtitle = if (language == AppLanguage.HINDI) "नई नौकरी या स्थानीय सेवा पोस्ट करें।" else "Post a job opening or offer your skilled service."
                )
            }
        } else {
            items(filtered, key = { it.id }) { job ->
                val isApplied = job.id in appliedIds
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(text = job.kind)
                                StatusPill(
                                    text = job.category,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                            Text(
                                text = "${job.city}, ${job.state}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (language == AppLanguage.HINDI) job.titleHi else job.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = job.companyOrService,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = job.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val posterUser = usersById[job.posterId]
                        val isOwnPost = job.posterId == currentUser.id
                        val contextTag = "${job.kind}: ${job.title}"
                        PosterInfoBar(
                            posterName = job.posterName,
                            posterUser = posterUser,
                            isOwnPost = isOwnPost,
                            locationText = IndianCities.formatCityWithDistrictAndState(job.city, job.state, language),
                            language = language,
                            onClick = { onInspectPoster(job.posterId, job.posterName, contextTag) }
                        )
                        Text(
                            text = job.salaryOrRate,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactPosterButton(
                                isOwnPost = isOwnPost,
                                language = language,
                                modifier = Modifier.weight(1f),
                                onClick = { onInspectPoster(job.posterId, job.posterName, contextTag) }
                            )
                            if (!isOwnPost) {
                                Button(
                                    onClick = { applyTarget = job },
                                    enabled = !isApplied,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("job_apply_${job.id}")
                                ) {
                                    Text(if (isApplied) strings.applied else strings.applyNow, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateJobDialog(
            defaultCity = currentUser.city,
            language = language,
            onDismiss = { showCreate = false },
            onSubmit = { title, company, kind, cat, salary, city, desc, homeRemote ->
                onCreateJob(title, company, kind, cat, salary, city, desc, homeRemote)
                showCreate = false
            }
        )
    }

    applyTarget?.let { job ->
        var note by remember { mutableStateOf("I am interested and available immediately.") }
        AlertDialog(
            onDismissRequest = { applyTarget = null },
            title = { Text("${strings.applyNow}: ${job.title}") },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Short Note / Experience") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onApplyJob(job.id, note)
                    applyTarget = null
                }) { Text(strings.submit) }
            },
            dismissButton = {
                TextButton(onClick = { applyTarget = null }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun CreateJobDialog(
    defaultCity: String,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String, String, String, Boolean) -> Unit
) {
    val strings = LocalStrings.current
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("JOB") }
    var category by remember { mutableStateOf("IT & Tech") }
    var salary by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(defaultCity) }
    var desc by remember { mutableStateOf("") }
    var homeRemote by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${strings.postListing} • ${strings.jobsServices}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("JOB", "SERVICE").forEach { k ->
                        FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(k) })
                    }
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (kind == "JOB") "Job Role" else "Service Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Company / Business Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = salary,
                    onValueChange = { salary = it },
                    label = { Text("Salary or Visit Rate (₹)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                StateDistrictCityField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel, language = language)
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Details") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(title, company, kind, category, salary, city, desc, homeRemote) },
                enabled = title.isNotBlank() && salary.isNotBlank()
            ) { Text(strings.submit) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel) } }
    )
}
