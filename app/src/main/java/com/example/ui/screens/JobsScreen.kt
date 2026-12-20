package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.location.IndianCities
import com.example.data.location.LocationFilter
import com.example.ui.components.*
import com.example.ui.i18n.LocalStrings
import kotlinx.coroutines.launch

private data class GovtJobPortal(val titleEn: String, val titleHi: String, val portal: String, val note: String)

private val govtJobPortals = listOf(
    GovtJobPortal("National Career Service (NCS)", "राष्ट्रीय करियर सेवा पोर्टल", "ncs.gov.in", "Official Govt of India job portal"),
    GovtJobPortal("Staff Selection Commission", "कर्मचारी चयन आयोग (SSC)", "ssc.gov.in", "Central govt clerical & officer exams"),
    GovtJobPortal("UPSC Official Portal", "संघ लोक सेवा आयोग (UPSC)", "upsc.gov.in", "Civil services & defence notifications"),
    GovtJobPortal("Railway Recruitment Boards", "रेलवे भर्ती बोर्ड (RRB)", "indianrailways.gov.in", "Indian Railways official updates"),
    GovtJobPortal("IBPS Banking Exams", "बैंकिंग भर्ती (IBPS)", "ibps.in", "Public sector bank recruitments")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    currentUser: UserEntity,
    language: AppLanguage,
    locationFilter: LocationFilter,
    searchQuery: String,
    jobs: List<JobServiceEntity>,
    myApplications: List<JobApplicationEntity>,
    allApplications: List<JobApplicationEntity> = emptyList(),
    usersById: Map<Long, UserEntity>,
    onCreateJob: (String, String, String, String, String, String, String, Boolean) -> Unit,
    onApplyJob: (Long, String, String?, String) -> Unit,
    onUpdateApplicationStatus: (Long, String) -> Unit = { _, _ -> },
    onInspectPoster: (Long, String, String) -> Unit,
    onMessagePoster: (Long, String, String) -> Unit
) {
    val strings = LocalStrings.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 Browse, 1 My Apps, 2 Employer, 3 Govt Info
    var kindFilter by remember { mutableStateOf("ALL") }
    var showCreate by remember { mutableStateOf(false) }
    var applyTarget by remember { mutableStateOf<JobServiceEntity?>(null) }
    val appliedIds = remember(myApplications) { myApplications.map { it.jobId }.toSet() }
    val jobsById = remember(jobs) { jobs.associateBy { it.id } }

    val filtered = remember(jobs, locationFilter, searchQuery, kindFilter) {
        jobs.filter { job ->
            val locOk = IndianCities.matchesLocation(job.city, job.state, locationFilter)
            val kindOk = when (kindFilter) {
                "ALL" -> true
                "WFH" -> job.isHomeOrRemote
                else -> job.kind == kindFilter
            }
            val qOk = searchQuery.isBlank() ||
                job.title.contains(searchQuery, ignoreCase = true) ||
                job.companyOrService.contains(searchQuery, ignoreCase = true)
            locOk && kindOk && qOk
        }
    }

    val myPostedJobIds = remember(jobs, currentUser.id) { jobs.filter { it.posterId == currentUser.id }.map { it.id }.toSet() }
    val employerApplications = remember(allApplications, myPostedJobIds) {
        allApplications.filter { it.jobId in myPostedJobIds }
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
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Browse") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Applied (${myApplications.size})") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Employer (${employerApplications.size})") })
                Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("Govt Info") })
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            listOf("ALL" to "All", "JOB" to "Jobs", "WFH" to "Work From Home", "SERVICE" to "Local Services")
                        ) { (key, label) ->
                            FilterChip(selected = kindFilter == key, onClick = { kindFilter = key }, label = { Text(label) })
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
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(text = job.kind)
                                        if (job.isHomeOrRemote) {
                                            StatusPill(
                                                text = "WFH",
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        StatusPill(
                                            text = job.category,
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                                Text(if (language == AppLanguage.HINDI) job.titleHi else job.title, style = MaterialTheme.typography.titleMedium)
                                Text(job.companyOrService, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                Text(job.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                Text(job.salaryOrRate, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("job_apply_${job.id}")
                                        ) { Text(if (isApplied) strings.applied else strings.applyNow, maxLines = 1) }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                if (myApplications.isEmpty()) {
                    item { EmptyModuleState(Icons.Filled.Assignment, "No applications yet", "Apply to a job to track status here.") }
                } else {
                    items(myApplications, key = { it.id }) { app ->
                        val job = jobsById[app.jobId]
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(job?.title ?: "Job #${app.jobId}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(app.note, style = MaterialTheme.typography.bodySmall)
                                if (app.resumeName.isNotBlank()) {
                                    Text("Resume: ${app.resumeName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                StatusPill(text = app.status)
                            }
                        }
                    }
                }
            }

            2 -> {
                if (employerApplications.isEmpty()) {
                    item {
                        EmptyModuleState(
                            Icons.Filled.Badge,
                            "No applicants yet",
                            "Post a job or service to receive and review applications here."
                        )
                    }
                } else {
                    items(employerApplications, key = { it.id }) { app ->
                        val job = jobsById[app.jobId]
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(app.applicantName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    StatusPill(text = app.status)
                                }
                                Text(job?.title ?: "Job #${app.jobId}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                Text(app.note, style = MaterialTheme.typography.bodySmall)
                                if (app.resumeName.isNotBlank()) {
                                    Text("Attached Resume: ${app.resumeName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    TextButton(onClick = { onUpdateApplicationStatus(app.id, "SHORTLISTED") }) { Text("Shortlist") }
                                    TextButton(onClick = { onUpdateApplicationStatus(app.id, "HIRED") }) { Text("Hire") }
                                    TextButton(
                                        onClick = { onUpdateApplicationStatus(app.id, "REJECTED") },
                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) { Text("Reject") }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (language == AppLanguage.HINDI)
                                "सत्यापन के लिए केवल आधिकारिक सरकारी पोर्टल देखें। कोई लाइव सरकारी API कनेक्ट नहीं है।"
                            else "Verify vacancies directly on official portals below. No live govt feed API is connected.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                items(govtJobPortals, key = { it.portal }) { info ->
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (language == AppLanguage.HINDI) info.titleHi else info.titleEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(info.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            StatusPill(text = info.portal)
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
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var note by remember { mutableStateOf("I am interested and available immediately.") }
        var resumeUri by remember { mutableStateOf<String?>(null) }
        var resumeName by remember { mutableStateOf("") }
        var isPicking by remember { mutableStateOf(false) }

        val resumePicker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri: Uri? ->
            if (uri != null) {
                isPicking = true
                scope.launch {
                    val saved = MediaStorageHelper.persistDocument(context, uri, "resumes", "pdf")
                    if (saved != null) {
                        resumeUri = saved.first
                        resumeName = saved.second
                    }
                    isPicking = false
                }
            }
        }

        AlertDialog(
            onDismissRequest = { applyTarget = null },
            title = { Text("${strings.applyNow}: ${job.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Short Note / Experience") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = { resumePicker.launch(arrayOf("application/pdf", "application/msword", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "text/plain")) },
                        enabled = !isPicking,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (resumeName.isBlank()) "Attach Resume (PDF/DOC)" else "Attached: $resumeName")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onApplyJob(job.id, note, resumeUri, resumeName)
                        applyTarget = null
                    },
                    enabled = !isPicking
                ) { Text(strings.submit) }
            },
            dismissButton = { TextButton(onClick = { applyTarget = null }) { Text(strings.cancel) } }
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
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (kind == "JOB") "Job Role" else "Service Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company / Business Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = salary, onValueChange = { salary = it }, label = { Text("Salary or Visit Rate (₹)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text(if (language == AppLanguage.HINDI) "घर से काम (WFH)" else "Work From Home / Remote")
                    Switch(checked = homeRemote, onCheckedChange = { homeRemote = it })
                }
                StateDistrictCityField(selectedCity = city, onCitySelected = { city = it }, label = strings.cityLabel, language = language)
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, maxLines = 2, modifier = Modifier.fillMaxWidth())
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
