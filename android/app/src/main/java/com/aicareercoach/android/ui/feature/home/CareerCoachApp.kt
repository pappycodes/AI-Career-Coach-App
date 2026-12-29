package com.aicareercoach.android.ui.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

enum class CareerSection(val label: String) {
    HOME("Home"), VERIFY("Verify"), CV("CV Coach"), TRACKER("Tracker"),
    TOOLS("Tools"), SALARY("Salary"), INTERVIEW("Interview"), SKILLS("Skill gap"),
    PORTFOLIO("Portfolio"), ATTACHMENT("Attachments"), AUDITOR("CV audit"),
    WARMUP("Warmup"), PEER_SALARY("Peer salaries"), VAULT("Vault"),
    JOBS("Saved jobs"), CREDITS("Credits"), SETTINGS("Settings"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareerCoachApp(
    sharedText: String? = null,
    sharedUri: android.net.Uri? = null,
    initialSection: CareerSection = CareerSection.HOME,
    viewModel: OfflineCareerViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val section = CareerSection.values().firstOrNull {
        it.name == backStack?.destination?.route
    } ?: initialSection
    LaunchedEffect(initialSection) {
        if (section != initialSection) {
            navController.navigate(initialSection.name) { launchSingleTop = true }
        }
    }
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text("AI Career Coach", fontWeight = FontWeight.Bold)
                    Text(section.label, style = MaterialTheme.typography.labelMedium)
                }
            })
        },
        bottomBar = {
            NavigationBar {
                listOf(CareerSection.HOME, CareerSection.VERIFY, CareerSection.CV,
                    CareerSection.TRACKER, CareerSection.TOOLS).forEach { destination ->
                    NavigationBarItem(
                        selected = section == destination,
                        onClick = {
                            navController.navigate(destination.name) {
                                launchSingleTop = true
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                restoreState = true
                            }
                        },
                        icon = { Text(destination.label.take(1)) },
                        label = { Text(destination.label) },
                    )
                }
            }
        },
    ) { insets ->
        NavHost(
            navController = navController,
            startDestination = initialSection.name,
            modifier = Modifier.fillMaxSize().padding(insets).padding(horizontal = 16.dp),
        ) {
            CareerSection.values().forEach { destination ->
                composable(destination.name) {
                    when (destination) {
                        CareerSection.HOME -> HomeDashboard(viewModel) {
                            navController.navigate(it.name) { launchSingleTop = true }
                        }
                        CareerSection.VERIFY -> ScamCheckScreen(viewModel, sharedText, sharedUri)
                        CareerSection.CV -> CvCoachScreen(viewModel)
                        CareerSection.TRACKER -> TrackerScreen(viewModel)
                        CareerSection.TOOLS -> ToolsScreen {
                            navController.navigate(it.name) { launchSingleTop = true }
                        }
                        CareerSection.SALARY -> SalaryScreen(viewModel)
                        CareerSection.INTERVIEW -> InterviewScreen(viewModel)
                        CareerSection.SKILLS -> SkillGapScreen()
                        CareerSection.PORTFOLIO -> PortfolioScreen(viewModel)
                        CareerSection.ATTACHMENT -> AttachmentScreen()
                        CareerSection.AUDITOR -> CvAuditorScreen()
                        CareerSection.WARMUP -> WarmupScreen(viewModel)
                        CareerSection.PEER_SALARY -> PeerSalaryScreen()
                        CareerSection.VAULT -> VaultScreen(viewModel)
                        CareerSection.JOBS -> SavedJobsScreen(viewModel)
                        CareerSection.CREDITS -> CreditsScreen(viewModel)
                        CareerSection.SETTINGS -> SettingsScreen(viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDashboard(viewModel: OfflineCareerViewModel, onOpen: (CareerSection) -> Unit) {
    val applications by viewModel.applications.collectAsStateWithLifecycle()
    val jobs by viewModel.savedJobs.collectAsStateWithLifecycle()
    val checks by viewModel.scamChecks.collectAsStateWithLifecycle()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            InfoCard(
                "Your career toolkit, ready offline",
                "Save job listings, application details, scam-check history and CV drafts on this device.",
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStat("Saved jobs", jobs.size.toString(), Modifier.weight(1f))
                MiniStat("Applications", applications.size.toString(), Modifier.weight(1f))
                MiniStat("Checks", checks.size.toString(), Modifier.weight(1f))
            }
        }
        items(listOf(
            CareerSection.VERIFY to "Offline red-flag scan; not an employer verification or AI assessment.",
            CareerSection.CV to "Create an honest CV draft and answer evidence prompts before rewriting.",
            CareerSection.SALARY to "Estimate 2026 Kenyan deductions locally; always verify statutory rates.",
            CareerSection.INTERVIEW to "Practice with on-device speech recognition, pace and filler-word counts.",
            CareerSection.TOOLS to "Open portfolio, attachments, skill-gap ideas, CV audit, warmup and vault.",
        )) { (destination, description) ->
            InfoCard(destination.label, description) { onOpen(destination) }
        }
        item {
            InfoCard(
                "AI and payments",
                "AI grading, live job search and M-Pesa checkout are not activated in this build. No API keys are stored in the app.",
            )
        }
    }
}

@Composable
private fun ToolsScreen(onOpen: (CareerSection) -> Unit) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(listOf(
            CareerSection.SALARY, CareerSection.INTERVIEW, CareerSection.SKILLS,
            CareerSection.PORTFOLIO, CareerSection.ATTACHMENT, CareerSection.AUDITOR,
            CareerSection.WARMUP, CareerSection.PEER_SALARY, CareerSection.VAULT,
            CareerSection.JOBS, CareerSection.CREDITS, CareerSection.SETTINGS,
        )) { destination ->
            InfoCard(destination.label, "Open ${destination.label.lowercase()}.") {
                onOpen(destination)
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
internal fun InfoCard(title: String, description: String, onClick: (() -> Unit)? = null) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick ?: {},
        enabled = onClick != null,
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun SettingsScreen(viewModel: OfflineCareerViewModel) {
    val textOnly by viewModel.textOnlyMode.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        InfoCard("Text-only fast mode", "Keep screens lightweight and use cached data.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Enable text-only mode")
            Switch(checked = textOnly, onCheckedChange = viewModel::setTextOnlyMode)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Dark theme")
            Switch(checked = darkTheme, onCheckedChange = viewModel::setDarkTheme)
        }
        InfoCard(
            "AI and M-Pesa",
            "AI, live job and payment requests are disabled until an approved backend URL and secure server configuration are provided. Do not put provider keys in this app.",
        )
        InfoCard(
            "Salary assumptions",
            "The calculator uses a 2026 estimate. Confirm PAYE with KRA, NSSF with NSSF and SHIF with SHA; rates may change.",
        )
    }
}
