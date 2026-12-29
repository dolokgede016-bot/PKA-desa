package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LogAktivitasEntity
import com.example.ui.components.SectionHeader
import com.example.util.DocumentGenerators

@Composable
fun SettingsScreen(
    config: Map<String, String>,
    logs: List<LogAktivitasEntity>,
    syncMessage: String?,
    codeGsContent: String,
    onSaveConfig: (Map<String, String>) -> Unit,
    onTestConnection: (String) -> Unit,
    onSyncAll: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var desa by remember(config) { mutableStateOf(config["desa"] ?: "DESA DOLOKGEDE") }
    var kecamatan by remember(config) { mutableStateOf(config["kecamatan"] ?: "KECAMATAN TAMBAKREJO") }
    var pemkab by remember(config) { mutableStateOf(config["pemkab"] ?: "PEMERINTAH KABUPATEN BOJONEGORO") }
    var tahun by remember(config) { mutableStateOf(config["tahun_anggaran"] ?: "2027") }
    var kades by remember(config) { mutableStateOf(config["kades_nama"] ?: "Nunuk Sri Rahayu") }
    var sekdes by remember(config) { mutableStateOf(config["sekdes_nama"] ?: "Rudik Krisdianto") }
    var bendahara by remember(config) { mutableStateOf(config["bendahara_nama"] ?: "Sugiyanto") }
    var camat by remember(config) { mutableStateOf(config["camat_nama"] ?: "Kasmari, S.STP") }
    var camatNip by remember(config) { mutableStateOf(config["camat_nip"] ?: "19781120 199912 1 001") }
    var tempatTtd by remember(config) { mutableStateOf(config["tempat_ttd"] ?: "Penari") }
    var prefix by remember(config) { mutableStateOf(config["prefix_nomor_surat"] ?: "020/") }
    var webAppUrl by remember(config) { mutableStateOf(config["apps_script_url"] ?: "") }
    var showCodeGsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Pengaturan Sistem", style = MaterialTheme.typography.titleLarge)
            Text(
                "Profil Desa Dolokgede & Integrasi Google Sheets (Native Android)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Google Apps Script / Sheets Sync
        item {
            SectionHeader(
                title = "Integrasi Google Sheets & Drive",
                subtitle = "Backend Web App Apps Script (code.gs)"
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = webAppUrl,
                        onValueChange = { webAppUrl = it },
                        label = { Text("URL Web App Apps Script (https://script.google.com/...)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("apps_script_url_input")
                    )
                    if (!syncMessage.isNullOrBlank()) {
                        Text(syncMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onTestConnection(webAppUrl) },
                            modifier = Modifier.weight(1f).testTag("test_connection_button")
                        ) { Text("Tes Koneksi") }
                        Button(
                            onClick = {
                                onSaveConfig(mapOf("apps_script_url" to webAppUrl.trim()))
                                onSyncAll()
                            },
                            modifier = Modifier.weight(1f).testTag("sync_all_button")
                        ) {
                            Icon(Icons.Default.CloudSync, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Sinkron")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showCodeGsDialog = true },
                            modifier = Modifier.weight(1f).testTag("view_code_gs_button")
                        ) {
                            Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Lihat code.gs")
                        }
                        OutlinedButton(
                            onClick = {
                                DocumentGenerators.shareFile(context, "code.gs", codeGsContent, "text/plain")
                            },
                            modifier = Modifier.weight(1f).testTag("share_code_gs_button")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Bagikan .gs")
                        }
                    }
                    Text(
                        text = "Cara Deploy: Buat Google Spreadsheet baru → Ekstensi → Apps Script → tempel code.gs → jalankan setupDatabase() → Deploy sebagai Aplikasi Web (Akses: Siapa saja) → tempel URL ke kolom di atas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Village Header & Officials Config
        item {
            SectionHeader(
                title = "Kop & Pejabat Desa",
                subtitle = "Digunakan otomatis pada RPD a2.pdf & 14 berkas SPJ"
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(pemkab, { pemkab = it }, label = { Text("Pemerintah Kabupaten") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(kecamatan, { kecamatan = it }, label = { Text("Kecamatan") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(desa, { desa = it }, label = { Text("Nama Desa") }, modifier = Modifier.weight(1.4f))
                        OutlinedTextField(tahun, { tahun = it.filter(Char::isDigit) }, label = { Text("TA Aktif") }, modifier = Modifier.weight(0.8f))
                    }
                    OutlinedTextField(kades, { kades = it }, label = { Text("Kepala Desa (PKPKD)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(sekdes, { sekdes = it }, label = { Text("Sekretaris Desa (Verifikator)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bendahara, { bendahara = it }, label = { Text("Bendahara Desa") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(camat, { camat = it }, label = { Text("Camat Tambakrejo") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(camatNip, { camatNip = it }, label = { Text("NIP Camat") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(tempatTtd, { tempatTtd = it }, label = { Text("Tempat TTD RPD") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(prefix, { prefix = it }, label = { Text("Prefix No. Surat") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onSaveConfig(
                                mapOf(
                                    "pemkab" to pemkab.trim(),
                                    "kecamatan" to kecamatan.trim(),
                                    "desa" to desa.trim(),
                                    "tahun_anggaran" to tahun.trim().ifBlank { "2027" },
                                    "kades_nama" to kades.trim(),
                                    "sekdes_nama" to sekdes.trim(),
                                    "bendahara_nama" to bendahara.trim(),
                                    "camat_nama" to camat.trim(),
                                    "camat_nip" to camatNip.trim(),
                                    "tempat_ttd" to tempatTtd.trim(),
                                    "prefix_nomor_surat" to prefix.trim(),
                                    "apps_script_url" to webAppUrl.trim()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_config_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Simpan Pengaturan")
                    }
                }
            }
        }

        // Log Aktivitas Ringkas
        if (logs.isNotEmpty()) {
            item {
                SectionHeader(title = "Log Aktivitas Terbaru", subtitle = "Audit trail lokal")
            }
            items(logs.take(10), key = { it.id }) { log ->
                Text(
                    text = "[${log.timestamp.takeLast(8)}] ${log.user} • ${log.aksi}: ${log.detail}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showCodeGsDialog) {
        AlertDialog(
            onDismissRequest = { showCodeGsDialog = false },
            title = { Text("Kode Backend Google Apps Script (code.gs)") },
            text = {
                Column(
                    modifier = Modifier
                        .height(340.dp)
                        .verticalScroll(rememberScrollState())
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = codeGsContent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(codeGsContent))
                    onToast("code.gs berhasil disalin ke clipboard!")
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Salin Semua")
                }
            },
            dismissButton = { TextButton(onClick = { showCodeGsDialog = false }) { Text("Tutup") } }
        )
    }
}
