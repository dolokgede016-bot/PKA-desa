package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderCopy
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.DocumentPreviewDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.RabImportScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpjScreen
import com.example.ui.screens.TerminRpdScreen
import com.example.ui.theme.SimPkaTheme
import com.example.util.DocxGenerator
import com.example.util.DocumentGenerators
import com.example.viewmodel.AppTab
import com.example.viewmodel.DocumentPreviewData
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimPkaTheme {
                SimPkaApp()
            }
        }
    }
}

private data class NavMeta(
    val tab: AppTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_ITEMS = listOf(
    NavMeta(AppTab.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavMeta(AppTab.RAB, Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy),
    NavMeta(AppTab.TERMIN_RPD, Icons.Filled.AccountBalance, Icons.Outlined.AccountBalance),
    NavMeta(AppTab.SPJ, Icons.Filled.Description, Icons.Outlined.Description),
    NavMeta(AppTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun SimPkaApp(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val config by vm.config.collectAsStateWithLifecycle()
    val tahun by vm.activeTahun.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val selectedSpjId by vm.selectedSpjId.collectAsStateWithLifecycle()
    val rabList by vm.rabList.collectAsStateWithLifecycle()
    val visibleRab by vm.visibleRab.collectAsStateWithLifecycle()
    val terminList by vm.terminList.collectAsStateWithLifecycle()
    val pencairanList by vm.pencairanList.collectAsStateWithLifecycle()
    val visiblePencairan by vm.visiblePencairan.collectAsStateWithLifecycle()
    val visibleSpj by vm.visibleSpj.collectAsStateWithLifecycle()
    val spjItems by vm.spjItems.collectAsStateWithLifecycle()
    val spjSurvei by vm.spjSurvei.collectAsStateWithLifecycle()
    val spjEvaluasi by vm.spjEvaluasi.collectAsStateWithLifecycle()
    val spjFoto by vm.spjFoto.collectAsStateWithLifecycle()
    val logs by vm.logs.collectAsStateWithLifecycle()
    val summary by vm.dashboardSummary.collectAsStateWithLifecycle()
    val importPreview by vm.importPreview.collectAsStateWithLifecycle()
    val previewDoc by vm.previewDoc.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val syncMessage by vm.syncMessage.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        vm.snackbar.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val openRpdPreview: (String) -> Unit = { sumberDana ->
        val html = DocumentGenerators.generateRpdHtml(
            context = context,
            config = config,
            sumberDana = sumberDana,
            tahun = tahun,
            rabList = rabList,
            pencairanList = pencairanList
        )
        val docx = DocxGenerator.generateRpdDocx(
            context = context,
            config = config,
            sumberDana = sumberDana,
            tahun = tahun,
            rabList = rabList,
            pencairanList = pencairanList
        )
        vm.openDocumentPreview(
            DocumentPreviewData(
                title = "RPD $sumberDana TA $tahun",
                fileBaseName = "RPD_${sumberDana}_Dolokgede_${tahun}",
                html = html,
                docxBytes = docx
            )
        )
    }

    val openSpjPreview: (com.example.data.local.SpjHeaderEntity) -> Unit = { header ->
        val itemsForSpj = spjItems.filter { it.idSpj == header.idSpj }
        val surveiForSpj = spjSurvei.filter { it.idSpj == header.idSpj }
        val evalForSpj = spjEvaluasi.filter { it.idSpj == header.idSpj }
        val fotosForSpj = spjFoto.filter { it.idSpj == header.idSpj }
        val html = DocumentGenerators.generateSpj14DocsHtml(
            context = context,
            config = config,
            header = header,
            items = itemsForSpj,
            survei = surveiForSpj,
            evaluasi = evalForSpj,
            fotos = fotosForSpj
        )
        val docx = DocxGenerator.generateSpj14Docx(
            context = context,
            config = config,
            header = header,
            items = itemsForSpj,
            survei = surveiForSpj,
            evaluasi = evalForSpj,
            fotos = fotosForSpj
        )
        vm.openDocumentPreview(
            DocumentPreviewData(
                title = "SPJ 14 Berkas - ${header.namaKegiatan}",
                fileBaseName = "SPJ_${header.idSpj}_${header.tahunAnggaran}",
                html = html,
                docxBytes = docx
            )
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        NAV_ITEMS.forEach { nav ->
                            val active = selectedTab == nav.tab
                            NavigationBarItem(
                                selected = active,
                                onClick = { vm.selectTab(nav.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (active) nav.selectedIcon else nav.unselectedIcon,
                                        contentDescription = nav.tab.label
                                    )
                                },
                                label = { Text(nav.tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${nav.tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail {
                        NAV_ITEMS.forEach { nav ->
                            val active = selectedTab == nav.tab
                            NavigationRailItem(
                                selected = active,
                                onClick = { vm.selectTab(nav.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (active) nav.selectedIcon else nav.unselectedIcon,
                                        contentDescription = nav.tab.label
                                    )
                                },
                                label = { Text(nav.tab.label) },
                                modifier = Modifier.testTag("rail_${nav.tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    if (isBusy) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                    when (selectedTab) {
                        AppTab.DASHBOARD -> DashboardScreen(
                            config = config,
                            tahun = tahun,
                            summary = summary,
                            onNavigate = vm::selectTab,
                            onApprove = { p -> vm.updatePencairanStatus(p.idPencairan, "Disetujui", "Disetujui") },
                            onMarkCair = { p -> vm.updatePencairanStatus(p.idPencairan, "Cair", "Dicairkan") },
                            onOpenRpdPreview = openRpdPreview,
                            onSyncCloud = vm::syncAllToCloud
                        )
                        AppTab.RAB -> RabImportScreen(
                            tahun = tahun,
                            rabList = visibleRab,
                            importPreview = importPreview,
                            onPickImportFile = vm::parseRabImportFile,
                            onConfirmImport = vm::confirmImportRab,
                            onCancelImport = vm::clearImportPreview,
                            onSaveRabItem = vm::saveRabItem,
                            onDeleteRabItem = vm::deleteRabItem
                        )
                        AppTab.TERMIN_RPD -> TerminRpdScreen(
                            tahun = tahun,
                            allRab = rabList,
                            visibleRab = visibleRab,
                            terminList = terminList,
                            pencairanList = visiblePencairan,
                            allPencairanForExport = pencairanList,
                            calculateCairLalu = vm::calculateCairLaluForRab,
                            onSaveTermin = vm::saveTermin,
                            onDeleteTermin = vm::deleteTermin,
                            onSavePencairan = vm::savePencairan,
                            onUpdateStatus = vm::updatePencairanStatus,
                            onDeletePencairan = vm::deletePencairan,
                            onCreateSpj = vm::createSpjFromPencairan,
                            onPreviewRpd = openRpdPreview
                        )
                        AppTab.SPJ -> SpjScreen(
                            spjList = visibleSpj,
                            pencairanList = visiblePencairan,
                            selectedSpjId = selectedSpjId,
                            allItems = spjItems,
                            allSurvei = spjSurvei,
                            allEvaluasi = spjEvaluasi,
                            allFotos = spjFoto,
                            onSelectSpj = vm::selectSpj,
                            onCreateFromPencairan = vm::createSpjFromPencairan,
                            onSaveHeader = vm::saveSpjHeader,
                            onSaveHeaderSilent = vm::saveSpjHeaderSilent,
                            onSaveItem = vm::saveSpjItem,
                            onDeleteItem = vm::deleteSpjItem,
                            onSaveSurvei = vm::saveSurvei,
                            onDeleteSurvei = vm::deleteSurvei,
                            onSaveEvaluasi = vm::saveEvaluasi,
                            onDeleteEvaluasi = vm::deleteEvaluasi,
                            onAddFoto = vm::addSpjFoto,
                            onDeleteFoto = vm::deleteFoto,
                            onPreviewFullSpj = openSpjPreview
                        )
                        AppTab.SETTINGS -> SettingsScreen(
                            config = config,
                            logs = logs,
                            syncMessage = syncMessage,
                            codeGsContent = remember { vm.loadCodeGsFromAssets() },
                            onSaveConfig = vm::saveConfig,
                            onTestConnection = vm::testAppsScriptConnection,
                            onSyncAll = vm::syncAllToCloud,
                            onToast = vm::toast
                        )
                    }
                }
            }
        }
    }

    previewDoc?.let { doc ->
        DocumentPreviewDialog(
            doc = doc,
            onDismiss = vm::closeDocumentPreview
        )
    }
}
