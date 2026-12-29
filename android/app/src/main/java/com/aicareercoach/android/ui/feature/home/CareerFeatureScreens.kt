package com.aicareercoach.android.ui.feature.home

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aicareercoach.android.core.salary.KenyanNetPayCalculator
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.Locale
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer

@Composable
fun ScamCheckScreen(viewModel: OfflineCareerViewModel, sharedText: String?, sharedUri: Uri?) {
    val context = LocalContext.current
    val history by viewModel.scamChecks.collectAsStateWithLifecycle()
    var listing by rememberSaveable(sharedText) { mutableStateOf(sharedText.orEmpty()) }
    var url by rememberSaveable {
        mutableStateOf(
            sharedUri?.takeIf { it.scheme == "https" || it.scheme == "http" }?.toString().orEmpty(),
        )
    }
    var scanError by remember { mutableStateOf<String?>(null) }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    DisposableEffect(recognizer) { onDispose { recognizer.close() } }

    val runOcr: (Uri) -> Unit = { uri ->
        val mimeType = context.contentResolver.getType(uri).orEmpty()
        val imageResult = if (mimeType == "application/pdf") {
            runCatching {
                val descriptor = context.contentResolver.openFileDescriptor(uri, "r")
                    ?: error("Unable to open PDF.")
                descriptor.use { fileDescriptor ->
                    val renderer = PdfRenderer(fileDescriptor)
                    try {
                        if (renderer.pageCount == 0) error("PDF has no pages.")
                        val page = renderer.openPage(0)
                        try {
                            Bitmap.createBitmap(page.width * 2, page.height * 2, Bitmap.Config.ARGB_8888)
                                .also { bitmap ->
                                    bitmap.eraseColor(Color.WHITE)
                                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                }
                        } finally {
                            page.close()
                        }
                    } finally {
                        renderer.close()
                    }
                }
            }.map { bitmap -> InputImage.fromBitmap(bitmap, 0) }
        } else {
            runCatching { InputImage.fromFilePath(context, uri) }
        }
        imageResult
            .onSuccess { image ->
                recognizer.process(image)
                    .addOnSuccessListener { result -> listing = result.text }
                    .addOnFailureListener { error -> scanError = error.message ?: "OCR could not read this file." }
            }
            .onFailure { error -> scanError = error.message ?: "Could not open the selected image or PDF." }
    }
    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val type = context.contentResolver.getType(uri).orEmpty()
            if (type.startsWith("image/") || type == "application/pdf") {
                runOcr(uri)
            } else {
                scanError = "Choose an image or PDF file."
            }
        }
    }
    LaunchedEffect(sharedUri) {
        if (sharedUri != null && sharedText.isNullOrBlank()) runOcr(sharedUri)
    }

    FeatureColumn {
        Text("Verify before you apply", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Offline indicator only", "Finds suspicious wording on-device. This score is not an employer verification, does not prove a scam, and is not Gemini analysis.")
        OutlinedTextField(
            value = listing,
            onValueChange = { listing = it },
            label = { Text("Paste job ad or message") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
        )
        OutlinedTextField(
            value = url,
            onValueChange = { url = it },
            label = { Text("Job URL (optional)") },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                enabled = listing.isNotBlank(),
                onClick = { viewModel.checkScamOffline(listing, url.takeIf(String::isNotBlank)) },
            ) {
                Text("Scan offline")
            }
            OutlinedButton(onClick = { pickFile.launch("*/*") }) { Text("OCR image/PDF") }
        }
        scanError?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
        history.firstOrNull()?.let { check ->
            InfoCard(
                "Last check: ${check.riskLevel} • ${check.trustScore}/100",
                check.verdict,
            )
            InfoCard("Indicators to inspect", redFlagsText(check.redFlagsJson))
        }
        Text("Recent checks", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        history.take(10).forEach { check ->
            InfoCard(
                "${check.riskLevel} • ${check.trustScore}/100",
                check.verdict + "\n" + redFlagsText(check.redFlagsJson),
            )
        }
    }
}

@Composable
fun CvCoachScreen(viewModel: OfflineCareerViewModel) {
    val cvs by viewModel.cvs.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }
    var role by rememberSaveable { mutableStateOf("") }
    var profile by rememberSaveable { mutableStateOf("") }
    var people by rememberSaveable { mutableStateOf("") }
    var tool by rememberSaveable { mutableStateOf("") }
    FeatureColumn {
        Text("Evidence-first CV coach", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("No invented achievements", "Answer the two evidence prompts. This offline mode saves a draft only; AI tailoring, email and WhatsApp variants need an approved backend.")
        TextFieldBlock("Draft name", title, { title = it })
        TextFieldBlock("Target role", role, { role = it })
        TextFieldBlock("Your current CV / honest experience", profile, { profile = it }, minLines = 4)
        TextFieldBlock("How many people, items or users were involved?", people, { people = it })
        TextFieldBlock("What tool or measurable outcome changed?", tool, { tool = it })
        Button(
            enabled = role.isNotBlank() && profile.isNotBlank(),
            onClick = {
                viewModel.saveCvDraft(title, role, profile, listOf(people, tool).filter(String::isNotBlank))
            },
        ) { Text("Save offline draft") }
        Text("Saved drafts", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        cvs.forEach { cv ->
            InfoCard(cv.title, "${cv.targetRole}\n${cv.cvContent.take(180)}")
        }
    }
}

@Composable
fun TrackerScreen(viewModel: OfflineCareerViewModel) {
    val context = LocalContext.current
    val requestNotifications = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { }
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    var role by rememberSaveable { mutableStateOf("") }
    var company by rememberSaveable { mutableStateOf("") }
    FeatureColumn {
        Text("Application tracker", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        TextFieldBlock("Role", role, { role = it })
        TextFieldBlock("Company", company, { company = it })
        Button(
            enabled = role.isNotBlank() && company.isNotBlank(),
            onClick = {
                viewModel.addApplication(role.trim(), company.trim())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                role = ""
                company = ""
            },
        ) { Text("Add application") }
        applications.forEach { application ->
            Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                InfoCard(
                    "${application.roleTitle} • ${application.company}",
                    "${application.status} • Applied ${java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(application.appliedAt)}",
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            viewModel.setApplicationStatus(
                                application.id,
                                viewModel.applicationStatusNext(application.status),
                            )
                        },
                    ) { Text("Next: ${viewModel.applicationStatusNext(application.status)}") }
                    application.followUpMessage?.let { message ->
                        OutlinedButton(onClick = { shareText(context, "Follow-up", message) }) {
                            Text("Share follow-up")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SalaryScreen(viewModel: OfflineCareerViewModel) {
    var grossText by rememberSaveable { mutableStateOf("") }
    val gross = grossText.toDoubleOrNull()
    val breakdown = gross?.takeIf { it >= 0.0 }?.let {
        runCatching { KenyanNetPayCalculator.calculate(it) }.getOrNull()
    }
    FeatureColumn {
        Text("Kenya take-home estimate", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard(
            "2026 estimate",
            "Uses 6% NSSF up to KSh 108,000, SHIF at 2.75% (minimum KSh 300), Housing Levy at 1.5%, progressive PAYE and KSh 2,400 personal relief. Not tax advice.",
        )
        TextFieldBlock("Monthly gross pay (KSh)", grossText, { grossText = it })
        breakdown?.let { result ->
            InfoCard(
                "Estimated net: KSh ${result.netKsh.toLong()}",
                "NSSF: ${result.nssfKsh.toLong()}\nSHIF: ${result.shifKsh.toLong()}\nHousing Levy: ${result.housingLevyKsh.toLong()}\nPAYE: ${result.payeKsh.toLong()}",
            )
            Button(onClick = { viewModel.saveSalary(result.grossKsh) }) { Text("Save estimate on device") }
            InfoCard(
                "Negotiation script",
                "Thank you for the offer. Based on the role responsibilities and my experience, could we discuss a gross monthly package closer to KSh ${result.grossKsh.toLong()}? I would also appreciate a breakdown of statutory deductions and benefits.",
            )
        }
        Text("Saved estimates", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        val saved by viewModel.salaries.collectAsStateWithLifecycle()
        saved.take(8).forEach { InfoCard("KSh ${it.grossKsh} gross → KSh ${it.netKsh} estimated net", "Saved locally") }
    }
}

@Composable
fun InterviewScreen(viewModel: OfflineCareerViewModel) {
    val context = LocalContext.current
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var role by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("Tell me about a challenge you solved and what you learned.") }
    var transcript by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableIntStateOf(0) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var message by remember { mutableStateOf<String?>(null) }
    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    DisposableEffect(Unit) { onDispose { recognizer?.destroy() } }
    val words = transcript.trim().split(Regex("\\s+")).filter(String::isNotBlank).size
    val wpm = if (duration > 0) words * 60 / duration else 0
    val fillers = Regex("\\b(uh|um|like)\\b", RegexOption.IGNORE_CASE).findAll(transcript).count()

    fun startListening() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            permission.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            !SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
        ) {
            message = "On-device speech recognition is unavailable on this device."
            return
        }
        recognizer?.destroy()
        recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context).also { service ->
            service.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: android.os.Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() {
                    duration = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt().coerceAtLeast(1)
                }
                override fun onError(error: Int) { message = "Speech recognition stopped (code $error)." }
                override fun onResults(results: android.os.Bundle?) {
                    transcript = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    duration = ((SystemClock.elapsedRealtime() - startedAt) / 1000).toInt().coerceAtLeast(1)
                }
                override fun onPartialResults(partialResults: android.os.Bundle?) {
                    transcript = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull() ?: transcript
                }
                override fun onEvent(eventType: Int, params: android.os.Bundle?) = Unit
            })
            startedAt = SystemClock.elapsedRealtime()
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-KE")
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            service.startListening(intent)
            message = "Listening on-device…"
        }
    }

    FeatureColumn {
        Text("Voice delivery practice", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("On-device only", "Transcription stays on this device. Gemini answer grading is unavailable until a verified backend is configured.")
        TextFieldBlock("Target role", role, { role = it })
        TextFieldBlock("Practice question", question, { question = it }, minLines = 2)
        Button(onClick = ::startListening) { Text("Start on-device recording") }
        message?.let { Text(it) }
        Text("Transcript", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        Text(transcript.ifBlank { "Your transcript will appear here." })
        Text("$wpm words/min • $fillers filler words • ${duration}s")
        if (duration > 90) Text("This answer passed 90 seconds; consider tightening your STAR response.")
        Button(
            enabled = transcript.isNotBlank() && role.isNotBlank(),
            onClick = { viewModel.saveInterview(role, question, transcript, duration, wpm, fillers) },
        ) { Text("Save practice locally") }
        val sessions by viewModel.interviews.collectAsStateWithLifecycle()
        sessions.take(5).forEach {
            InfoCard("${it.role} • ${it.wordsPerMinute} WPM", "${it.fillerCount} fillers • ${it.durationSeconds}s")
        }
    }
}

@Composable
fun SkillGapScreen() {
    var jobDescription by rememberSaveable { mutableStateOf("") }
    var skills by rememberSaveable { mutableStateOf("") }
    val skillSet = skills.split(',', '\n').map(String::trim).filter(String::isNotBlank)
    val missing = skillSet.filterNot { jobDescription.contains(it, ignoreCase = true) }
    FeatureColumn {
        Text("Skill-gap bridge", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Offline keyword comparison", "This is a simple local comparison, not a qualified AI match score. Never treat it as a hiring prediction.")
        TextFieldBlock("Your skills, comma-separated", skills, { skills = it })
        TextFieldBlock("Target job description", jobDescription, { jobDescription = it }, minLines = 5)
        if (skillSet.isNotEmpty() && jobDescription.isNotBlank()) {
            val matched = skillSet.size - missing.size
            val percent = matched * 100 / skillSet.size
            Text("Keyword overlap: $percent%")
            Text("Not found in the listing text: ${missing.joinToString().ifBlank { "none" }}")
            if (percent < 70 && missing.isNotEmpty()) {
                InfoCard(
                    "Weekend proof-of-work idea",
                    "Build a small ${missing.first()} demo: define one real user problem, make a working prototype, write a README with setup steps, and publish screenshots plus tests. Do not claim a production result you have not measured.",
                )
            }
        }
    }
}

@Composable
fun PortfolioScreen(viewModel: OfflineCareerViewModel) {
    val context = LocalContext.current
    val cards by viewModel.portfolio.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }
    var problem by rememberSaveable { mutableStateOf("") }
    var action by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var link by rememberSaveable { mutableStateOf("") }
    FeatureColumn {
        Text("Proof-of-work case study", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Problem → Action → Result", "Describe verifiable work from a class project, attachment, club, hackathon or side hustle.")
        TextFieldBlock("Title", title, { title = it })
        TextFieldBlock("Problem", problem, { problem = it }, minLines = 2)
        TextFieldBlock("What did you do?", action, { action = it }, minLines = 2)
        TextFieldBlock("Outcome you can defend", result, { result = it }, minLines = 2)
        TextFieldBlock("Portfolio/GitHub link (optional)", link, { link = it })
        Button(
            enabled = title.isNotBlank() && problem.isNotBlank() && action.isNotBlank() && result.isNotBlank(),
            onClick = { viewModel.savePortfolioCard(title, problem, action, result, link.takeIf(String::isNotBlank)) },
        ) { Text("Save case study") }
        cards.forEach { card ->
            InfoCard(card.title, "Problem: ${card.problem}\nAction: ${card.action}\nResult: ${card.result}")
            OutlinedButton(onClick = {
                shareText(context, card.title, "Problem: ${card.problem}\nAction: ${card.action}\nResult: ${card.result}\n${card.evidenceLink.orEmpty()}")
            }) { Text("Share case study text") }
        }
    }
}

@Composable
fun AttachmentScreen() {
    val context = LocalContext.current
    FeatureColumn {
        Text("Attachment & industrial training", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("No live intake feed in offline mode", "Check official institution and employer pages for current attachment dates and requirements.")
        InfoCard("Before you apply", "Confirm the organization’s official domain, application deadline, required documents, and whether an institutional introduction letter or logbook is required.")
        InfoCard("Logbook habit", "Record date, task, tools used, supervisor feedback and learning outcome regularly. Do not fabricate attendance or supervisor sign-off.")
        OutlinedButton(onClick = { openUrl(context, "https://www.publicservice.go.ke/") }) { Text("Open Public Service portal") }
        OutlinedButton(onClick = { openUrl(context, "https://www.myjobmag.co.ke/") }) { Text("Open job listings") }
    }
}

@Composable
fun CvAuditorScreen() {
    var text by rememberSaveable { mutableStateOf("") }
    val pagesApprox = (text.length / 3_000) + 1
    val likelyColumns = text.lines().any { line ->
        Regex("\\S{2,}\\s{3,}\\S{2,}").containsMatchIn(line)
    }
    FeatureColumn {
        Text("CV formatting auditor", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Private text scan", "Paste extracted text only. This lightweight heuristic cannot reliably detect visual columns or replace a proper document layout check.")
        TextFieldBlock("Paste CV text", text, { text = it }, minLines = 6)
        if (text.isNotBlank()) {
            val hasEmail = Regex("[\\w.+-]+@[\\w.-]+\\.[A-Za-z]{2,}").containsMatchIn(text)
            val hasPhone = Regex("(\\+?254|0)[17]\\d{8}").containsMatchIn(text)
            InfoCard(
                "Checklist",
                "Email header: ${if (hasEmail) "found" else "not found"}\nPhone header: ${if (hasPhone) "found" else "not found"}\nApproximate length: $pagesApprox page(s)\nPossible two-column spacing: ${if (likelyColumns) "review manually" else "not detected"}",
            )
        }
    }
}

@Composable
fun WarmupScreen(viewModel: OfflineCareerViewModel) {
    val questions = remember {
        listOf(
            "What is one achievement you can explain with evidence?",
            "A recruiter asks for an activation fee. What do you verify first?",
            "Tell me about a time you learned a new tool quickly.",
            "What would you ask a supervisor before accepting an attachment?",
        )
    }
    val streak by viewModel.warmupStreak.collectAsStateWithLifecycle()
    val completed by viewModel.warmupCompletedToday.collectAsStateWithLifecycle()
    val todayIndex = (java.time.LocalDate.now().dayOfYear - 1) % questions.size
    FeatureColumn {
        Text("60-second career warmup", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Today's prompt", questions[todayIndex])
        Text("Current streak: $streak ${if (streak == 1) "day" else "days"}")
        Button(
            enabled = !completed,
            onClick = viewModel::completeDailyWarmup,
        ) { Text(if (completed) "Warmup complete today" else "Complete today's warmup") }
        Text("Streak is stored privately on this device and does not sync.")
    }
}

@Composable
fun PeerSalaryScreen() {
    FeatureColumn {
        Text("Anonymous peer salary snapshots", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard(
            "No crowd data available yet",
            "This build does not upload salaries or display peer submissions. Avoid sharing personal pay details until opt-in, aggregation, moderation and privacy controls are live.",
        )
        Text("Use the offline gross-to-net calculator for a private estimate.")
    }
}

@Composable
fun CreditsScreen(viewModel: OfflineCareerViewModel) {
    val balance by viewModel.creditBalance.collectAsStateWithLifecycle()
    FeatureColumn {
        Text("Micro-credits", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Available on this device: $balance", "The on-device ledger is read-only here. No credits are created unless the authenticated backend confirms a settled purchase.")
        InfoCard(
            "M-Pesa STK Push",
            "KSh 40 CV pack and KSh 100 interview pack are defined by the backend contract. Checkout is disabled until this app has Firebase sign-in, a verified gateway URL and durable server-side settlement.",
        )
        InfoCard(
            "Google Play Billing",
            "Global billing is not wired in this build. Add it only with Play Billing purchase verification and acknowledgement on the backend.",
        )
    }
}

@Composable
fun SavedJobsScreen(viewModel: OfflineCareerViewModel) {
    val context = LocalContext.current
    val jobs by viewModel.savedJobs.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }
    var company by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    FeatureColumn {
        Text("Saved jobs (offline)", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Live search unavailable", "Paste a listing to save it locally. Live JSearch results require a configured backend.")
        TextFieldBlock("Role title", title, { title = it })
        TextFieldBlock("Company", company, { company = it })
        TextFieldBlock("Listing URL", url, { url = it })
        TextFieldBlock("Job description", description, { description = it }, minLines = 3)
        Button(
            enabled = title.isNotBlank() && company.isNotBlank(),
            onClick = { viewModel.saveJob(title, company, description, url.takeIf(String::isNotBlank)) },
        ) { Text("Save job offline") }
        jobs.forEach { job ->
            InfoCard("${job.title} • ${job.company}", job.description)
            Row {
                OutlinedButton(onClick = {
                    shareText(context, job.title, "${job.title} — ${job.company}\n${job.description}\n${job.sourceUrl.orEmpty()}")
                }) { Text("Share text card") }
                OutlinedButton(onClick = { viewModel.unsaveJob(job.id) }) { Text("Remove") }
            }
        }
    }
}

@Composable
fun VaultScreen(viewModel: OfflineCareerViewModel) {
    val docs by viewModel.vaultDocuments.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    val openDocument = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    viewModel.addVaultDocument(
                        uri,
                        title.ifBlank { "Private document" },
                        context.contentResolver.getType(uri) ?: "application/octet-stream",
                    )
                }.onFailure { error = it.message ?: "Could not encrypt this document." }
            }
        }
    }
    FeatureColumn {
        Text("Encrypted local vault", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
        InfoCard("Device-only encryption", "Documents and labels are encrypted with an AES-GCM key held by Android Keystore. They are stored only in app-private storage and are not backed up.")
        TextFieldBlock("Private label (optional)", title, { title = it })
        Button(onClick = { openDocument.launch(arrayOf("application/pdf", "image/*")) }) {
            Text("Import a private document")
        }
        error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
        docs.forEach { document ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(document.title)
                OutlinedButton(onClick = { viewModel.deleteVaultDocument(document.id) }) { Text("Delete") }
            }
        }
        Text("The vault does not open or export decrypted files in this build.")
    }
}

@Composable
private fun FeatureColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

@Composable
private fun TextFieldBlock(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    minLines: Int = 1,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = minLines,
    )
}

private fun shareText(context: android.content.Context, subject: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_TEXT, text)
    context.startActivity(Intent.createChooser(intent, "Share"))
}

private fun openUrl(context: android.content.Context, url: String) {
    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
}

private fun redFlagsText(json: String): String {
    val flags = JSONArray(json)
    if (flags.length() == 0) return "No known text indicators found. That does not prove a listing is safe."
    return (0 until flags.length()).joinToString("\n\n") { index ->
        val flag = flags.getJSONObject(index)
        "${flag.optString("code")}: “${flag.optString("evidence")}”\n${flag.optString("explanation")}"
    }
}
