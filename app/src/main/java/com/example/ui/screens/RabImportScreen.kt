package com.example.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MasterRabEntity
import com.example.ui.components.InfoBannerCard
import com.example.ui.components.SumberDanaChipBadge
import com.example.util.Formatters
import com.example.util.RabImportResult
import java.util.UUID

@Composable
fun RabImportScreen(
    tahun: Int,
    rabList: List<MasterRabEntity>,
    importPreview: RabImportResult?,
    onPickImportFile: (android.net.Uri, String) -> Unit,
    onConfirmImport: (replaceTahun: Boolean) -> Unit,
    onCancelImport: () -> Unit,
    onSaveRabItem: (MasterRabEntity) -> Unit,
    onDeleteRabItem: (String) -> Unit
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    var filterSumber by remember { mutableStateOf("SEMUA") }
    var filterPka by remember { mutableStateOf("SEMUA") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            var name = "A1.xlsx"
            context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) name = c.getString(idx) ?: name
            }
            onPickImportFile(uri, name)
        }
    }

    val sumberOptions = remember(rabList) { listOf("SEMUA") + rabList.map { it.sumberDana }.distinct().sorted() }
    val pkaOptions = remember(rabList) { listOf("SEMUA") + rabList.map { it.pka }.distinct().sorted() }

    val filtered = remember(rabList, search, filterSumber, filterPka) {
        rabList.filter { item ->
            val matchS = filterSumber == "SEMUA" || item.sumberDana.equals(filterSumber, true)
            val matchP = filterPka == "SEMUA" || item.pka.equals(filterPka, true)
            val q = search.trim().lowercase()
            val matchQ = q.isEmpty() || item.uraianItem.lowercase().contains(q) ||
                item.namaKegiatan.lowercase().contains(q) ||
                item.kodeRek.lowercase().contains(q) ||
                item.kodeKeg.lowercase().contains(q)
            matchS && matchP && matchQ
        }
    }

    val totalFiltered = filtered.sumOf { it.jumlahPagu }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Master RAB TA $tahun", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${rabList.size} item • Total ${Formatters.formatRupiah(rabList.sumOf { it.jumlahPagu })}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showAddDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.testTag("rab_add_manual_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Item", style = MaterialTheme.typography.labelMedium)
                    }
                    Button(
                        onClick = {
                            filePicker.launch(
                                arrayOf(
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                    "text/csv",
                                    "text/comma-separated-values",
                                    "application/octet-stream"
                                )
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.testTag("rab_import_xlsx_button")
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Impor A1", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Daftar RAB") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Rekap PKA") })
            Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("Sumber Dana") })
        }

        when (subTab) {
            0 -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Cari kode rek, kegiatan, uraian...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("rab_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sumberOptions.forEach { sd ->
                            FilterChip(
                                selected = filterSumber == sd,
                                onClick = { filterSumber = sd },
                                label = { Text(sd, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    if (pkaOptions.size > 2) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pkaOptions.forEach { pka ->
                                FilterChip(
                                    selected = filterPka == pka,
                                    onClick = { filterPka = pka },
                                    label = { Text(pka, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }

                    Text(
                        text = "Menampilkan ${filtered.size} baris • Subtotal ${Formatters.formatRupiah(totalFiltered)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filtered, key = { it.idRab }) { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            SumberDanaChipBadge(item.sumberDana)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${item.kodeKeg} • ${item.kodeRek}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onDeleteRabItem(item.idRab) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Hapus item",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = item.uraianItem,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.pka} • ${item.namaKegiatan}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${if (item.vol % 1.0 == 0.0) item.vol.toLong() else item.vol} ${item.satuan} × ${Formatters.formatRupiah(item.hargaSatuan)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = Formatters.formatRupiah(item.jumlahPagu),
                                            style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                val grand = rabList.sumOf { it.jumlahPagu }.coerceAtLeast(1L)
                val byPka = rabList.groupBy { it.pka }.entries.sortedByDescending { e -> e.value.sumOf { it.jumlahPagu } }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        InfoBannerCard(
                            title = "Rekap Anggaran per PKA",
                            body = "Dihitung otomatis dari sheet Master RAB TA $tahun sesuai struktur A1.xlsx."
                        )
                    }
                    items(byPka, key = { it.key }) { (pka, items) ->
                        val pagu = items.sumOf { it.jumlahPagu }
                        val pct = (pagu.toDouble() / grand.toDouble()) * 100.0
                        val kegCount = items.map { it.kodeKeg }.distinct().size
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(pka, style = MaterialTheme.typography.titleMedium)
                                    Text(Formatters.formatPercent(pct), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                Text(
                                    text = "$kegCount Kegiatan • ${items.size} Baris Belanja",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = Formatters.formatRupiah(pagu),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            2 -> {
                val grand = rabList.sumOf { it.jumlahPagu }.coerceAtLeast(1L)
                val bySd = rabList.groupBy { it.sumberDana }.entries.sortedByDescending { e -> e.value.sumOf { it.jumlahPagu } }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(bySd, key = { it.key }) { (sd, items) ->
                        val pagu = items.sumOf { it.jumlahPagu }
                        val pct = (pagu.toDouble() / grand.toDouble()) * 100.0
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SumberDanaChipBadge(sd)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(Formatters.sumberDanaFullName(sd), style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(Formatters.formatPercent(pct), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${Formatters.formatRupiah(pagu)} (${items.size} item)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Import Preview Dialog
    if (importPreview != null) {
        AlertDialog(
            onDismissRequest = onCancelImport,
            title = { Text("Pratinjau Impor ${importPreview.sheetName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${importPreview.items.size} baris terbaca • Total ${Formatters.formatRupiah(importPreview.items.sumOf { it.jumlahPagu })}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (importPreview.duplicateCount > 0) {
                        Text(
                            text = "Peringatan: ${importPreview.duplicateCount} baris berpotensi duplikat terdeteksi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    importPreview.warnings.forEach { w ->
                        Text(w, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    importPreview.items.take(5).forEach { r ->
                        Text(
                            text = "• [${r.sumberDana}] ${r.pka} | ${r.kodeRek} — ${r.uraianItem} (${Formatters.formatCompactRupiah(r.jumlahPagu)})",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (importPreview.items.size > 5) {
                        Text("...dan ${importPreview.items.size - 5} baris lainnya.", style = MaterialTheme.typography.labelSmall)
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onConfirmImport(false) }) { Text("Append") }
                    Button(onClick = { onConfirmImport(true) }) { Text("Replace TA $tahun") }
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelImport) { Text("Batal") }
            }
        )
    }

    if (showAddDialog) {
        AddRabItemDialog(
            tahun = tahun,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSaveRabItem(it)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddRabItemDialog(
    tahun: Int,
    onDismiss: () -> Unit,
    onSave: (MasterRabEntity) -> Unit
) {
    var pka by remember { mutableStateOf("NUR EFENDIK") }
    var kodeKeg by remember { mutableStateOf("2.3.10") }
    var namaKeg by remember { mutableStateOf("") }
    var kodeRek by remember { mutableStateOf("5.3.5.03") }
    var uraian by remember { mutableStateOf("") }
    var sumber by remember { mutableStateOf("DDS") }
    var vol by remember { mutableStateOf("1") }
    var satuan by remember { mutableStateOf("LS") }
    var harga by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Item RAB TA $tahun") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(pka, { pka = it }, label = { Text("PKA") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(kodeKeg, { kodeKeg = it }, label = { Text("Kode Keg") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(kodeRek, { kodeRek = it }, label = { Text("Kode Rek") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(namaKeg, { namaKeg = it }, label = { Text("Nama Kegiatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(uraian, { uraian = it }, label = { Text("Uraian Item") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(sumber, { sumber = it.uppercase() }, label = { Text("Sumber (DDS/ADD)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(vol, { vol = it }, label = { Text("Vol") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(0.7f))
                    OutlinedTextField(satuan, { satuan = it.uppercase() }, label = { Text("Satuan") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
                OutlinedTextField(harga, { harga = it.filter(Char::isDigit) }, label = { Text("Harga Satuan (Rp)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val v = vol.toDoubleOrNull() ?: 1.0
                    val h = harga.toLongOrNull() ?: 0L
                    if (uraian.isNotBlank() && h > 0L) {
                        onSave(
                            MasterRabEntity(
                                idRab = "RAB-M-${UUID.randomUUID().toString().take(6).uppercase()}",
                                tahunAnggaran = tahun,
                                pka = pka.trim().uppercase(),
                                kodeKeg = kodeKeg.trim(),
                                namaKegiatan = namaKeg.ifBlank { uraian },
                                kodeRek = kodeRek.trim(),
                                uraianItem = uraian.trim(),
                                sumberDana = sumber.trim().uppercase(),
                                vol = v,
                                satuan = satuan.trim().uppercase(),
                                hargaSatuan = h,
                                jumlahPagu = (v * h).toLong(),
                                jenisBelanja = "Barang"
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
