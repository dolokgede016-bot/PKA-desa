package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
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
import com.example.data.local.PencairanRpdEntity
import com.example.data.local.SumberDanaTerminEntity
import com.example.ui.components.InfoBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SumberDanaChipBadge
import com.example.util.DocumentGenerators
import com.example.util.Formatters

@Composable
fun TerminRpdScreen(
    tahun: Int,
    allRab: List<MasterRabEntity>,
    visibleRab: List<MasterRabEntity>,
    terminList: List<SumberDanaTerminEntity>,
    pencairanList: List<PencairanRpdEntity>,
    allPencairanForExport: List<PencairanRpdEntity>,
    calculateCairLalu: (MasterRabEntity) -> Long,
    onSaveTermin: (String?, String, String, Double, String, String, String) -> String?,
    onDeleteTermin: (String) -> Unit,
    onSavePencairan: (MasterRabEntity, String, String, Long, String, String, String, String, String) -> String?,
    onUpdateStatus: (String, String, String) -> Unit,
    onDeletePencairan: (String) -> Unit,
    onCreateSpj: (PencairanRpdEntity) -> Unit,
    onPreviewRpd: (String) -> Unit
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) }
    var selectedSumberReport by remember { mutableStateOf("DDS") }
    var showTerminDialog by remember { mutableStateOf(false) }
    var showPencairanDialog by remember { mutableStateOf(false) }
    val sumberCodes = remember(allRab) {
        allRab.filter { it.tahunAnggaran == tahun }.map { it.sumberDana }.distinct().sorted().ifEmpty { listOf("DDS", "ADD", "PBK", "PAD", "PBH") }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Termin & Pencairan RPD", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "Format resmi a2.pdf • Tunai & Non-Tunai (CMS)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (subTab == 0) {
                    Button(
                        onClick = { showPencairanDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.testTag("new_pencairan_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ajukan RPD", style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Button(
                        onClick = { showTerminDialog = true },
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.testTag("new_termin_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Termin", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = subTab) {
            Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("Pencairan & RPD") })
            Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("Kelola Termin") })
        }

        if (subTab == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // RPD Generator Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Cetak Dokumen RPD (Format a2.pdf)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "Otomatis terkelompok per Bidang 5.1–5.5 lengkap tanda tangan Kades, Bendahara & Camat Tambakrejo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                sumberCodes.forEach { sd ->
                                    FilterChip(
                                        selected = selectedSumberReport == sd,
                                        onClick = { selectedSumberReport = sd },
                                        label = { Text(sd, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onPreviewRpd(selectedSumberReport) },
                                    modifier = Modifier.weight(1f).testTag("preview_rpd_pdf_button")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Pratinjau / PDF")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val csv = DocumentGenerators.generateRpdCsv(
                                            selectedSumberReport, tahun,
                                            allRab, allPencairanForExport
                                        )
                                        DocumentGenerators.shareFile(
                                            context,
                                            "RPD_${selectedSumberReport}_${tahun}.csv",
                                            csv,
                                            "text/csv"
                                        )
                                    },
                                    modifier = Modifier.testTag("export_rpd_csv_button")
                                ) {
                                    Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Excel/CSV")
                                }
                            }
                        }
                    }
                }

                if (pencairanList.isEmpty()) {
                    item {
                        InfoBannerCard(
                            title = "Belum Ada Transaksi Pencairan",
                            body = "Tekan 'Ajukan RPD' untuk membuat pengajuan Tunai atau Non-Tunai."
                        )
                    }
                }

                items(pencairanList, key = { it.idPencairan }) { p ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    SumberDanaChipBadge(p.sumberDana)
                                    StatusPill(p.statusVerifikasi)
                                    StatusPill(p.metodeCair)
                                }
                                Text(p.tanggal, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(p.uraian, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "${p.noRpd} • ${p.pka} • Rek ${p.kodeRek}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (p.metodeCair == "Non-Tunai" && p.noRekTujuan.isNotBlank()) {
                                Text(
                                    text = "Transfer CMS: ${p.bankTujuan} ${p.noRekTujuan} a.n. ${p.namaPenerima}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Pagu", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Formatters.formatCompactRupiah(p.pagu), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"))
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Diminta", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Formatters.formatCompactRupiah(p.permintaanSekarang), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Sisa Dana", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Formatters.formatCompactRupiah(p.sisaDana), style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"))
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (p.statusVerifikasi == "Diajukan") {
                                    Button(onClick = { onUpdateStatus(p.idPencairan, "Disetujui", "Disetujui") }) {
                                        Text("Setujui", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(onClick = { onUpdateStatus(p.idPencairan, "Ditolak", "Perlu perbaikan") }) {
                                        Text("Tolak", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                if (p.statusVerifikasi == "Disetujui") {
                                    Button(onClick = { onUpdateStatus(p.idPencairan, "Cair", "Dicairkan") }) {
                                        Text("Tandai Cair", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                                OutlinedButton(onClick = { onCreateSpj(p) }) {
                                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Generate SPJ", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { onDeletePencairan(p.idPencairan) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Kelola Termin per Sumber Dana
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sumberCodes, key = { it }) { sd ->
                    val paguSd = allRab.filter { it.tahunAnggaran == tahun && it.sumberDana.equals(sd, true) }.sumOf { it.jumlahPagu }
                    val sdTermins = terminList.filter { it.tahunAnggaran == tahun && it.sumberDana.equals(sd, true) }
                    val totalPct = sdTermins.sumOf { it.persentase }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SumberDanaChipBadge(sd)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(Formatters.formatRupiah(paguSd), style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"))
                                }
                                Text(
                                    text = "Alokasi ${Formatters.formatPercent(totalPct)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (totalPct > 100.01) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (totalPct / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp))
                            )
                            sdTermins.forEach { t ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${t.namaTermin} (${Formatters.formatPercent(t.persentase)})", style = MaterialTheme.typography.labelLarge)
                                        Text(
                                            "${Formatters.formatRupiah(t.paguTermin)} • ${t.tglMulai} s.d. ${t.tglSelesai}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusPill(t.status)
                                    IconButton(onClick = { onDeleteTermin(t.idTermin) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus termin", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTerminDialog) {
        AddTerminDialog(
            sumberCodes = sumberCodes,
            onDismiss = { showTerminDialog = false },
            onSave = onSaveTermin
        )
    }

    if (showPencairanDialog) {
        AddPencairanDialog(
            rabList = visibleRab,
            terminList = terminList,
            calculateCairLalu = calculateCairLalu,
            onDismiss = { showPencairanDialog = false },
            onSave = onSavePencairan
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTerminDialog(
    sumberCodes: List<String>,
    onDismiss: () -> Unit,
    onSave: (String?, String, String, Double, String, String, String) -> String?
) {
    var sumber by remember { mutableStateOf(sumberCodes.firstOrNull() ?: "DDS") }
    var nama by remember { mutableStateOf("Termin Baru") }
    var pct by remember { mutableStateOf("20") }
    var status by remember { mutableStateOf("Aktif") }
    var tglMulai by remember { mutableStateOf("2027-01-15") }
    var tglSelesai by remember { mutableStateOf("2027-06-30") }
    var error by remember { mutableStateOf<String?>(null) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Termin Sumber Dana") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = sumber,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Sumber Dana") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        sumberCodes.forEach { sd ->
                            DropdownMenuItem(text = { Text(sd) }, onClick = { sumber = sd; expanded = false })
                        }
                    }
                }
                OutlinedTextField(nama, { nama = it }, label = { Text("Nama Termin") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pct, { pct = it }, label = { Text("Persentase (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(tglMulai, { tglMulai = it }, label = { Text("Mulai") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(tglSelesai, { tglSelesai = it }, label = { Text("Selesai") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val pVal = pct.toDoubleOrNull() ?: 0.0
                val err = onSave(null, sumber, nama.trim(), pVal, status, tglMulai, tglSelesai)
                if (err != null) error = err else onDismiss()
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
private fun AddPencairanDialog(
    rabList: List<MasterRabEntity>,
    terminList: List<SumberDanaTerminEntity>,
    calculateCairLalu: (MasterRabEntity) -> Long,
    onDismiss: () -> Unit,
    onSave: (MasterRabEntity, String, String, Long, String, String, String, String, String) -> String?
) {
    var selectedRab by remember(rabList) { mutableStateOf(rabList.firstOrNull()) }
    var showRkaPicker by remember { mutableStateOf(false) }
    var permintaan by remember { mutableStateOf("") }
    var metode by remember { mutableStateOf("Tunai") }
    var bank by remember { mutableStateOf("Bank Jatim") }
    var noRek by remember { mutableStateOf("") }
    var penerima by remember { mutableStateOf("") }
    var catatan by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val cairLalu = selectedRab?.let(calculateCairLalu) ?: 0L
    val pagu = selectedRab?.jumlahPagu ?: 0L
    val sisaSebelum = (pagu - cairLalu).coerceAtLeast(0L)
    val req = permintaan.toLongOrNull() ?: 0L
    val sdSaatIni = cairLalu + req
    val sisa = pagu - sdSaatIni
    val matchingTermin = selectedRab?.let { r -> terminList.firstOrNull { it.sumberDana.equals(r.sumberDana, true) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengajuan Pencairan / RPD") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRkaPicker = true }
                        .testTag("rpd_select_rka_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kegiatan / Item RKA (${rabList.size} tersedia)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedRab?.let { "[${it.sumberDana}] ${it.kodeRek} - ${it.uraianItem}" } ?: "Pilih Kegiatan RKA",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selectedRab != null) {
                                Text(
                                    text = "${selectedRab!!.pka} • Keg ${selectedRab!!.kodeKeg}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            Icons.Default.UnfoldMore,
                            contentDescription = "Pilih dari semua item RKA",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (selectedRab != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Pagu (Terkunci): ${Formatters.formatRupiah(pagu)}", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"))
                            Text("Pencairan s/d Lalu: ${Formatters.formatRupiah(cairLalu)}", style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"))
                            Text("Jumlah SD Saat Ini: ${Formatters.formatRupiah(sdSaatIni)}", style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.primary)
                            Text("Sisa Dana: ${Formatters.formatRupiah(sisa)}", style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"), color = if (sisa < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                OutlinedTextField(
                    value = permintaan,
                    onValueChange = { permintaan = it.filter(Char::isDigit); error = null },
                    label = { Text("Permintaan Sekarang (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    trailingIcon = {
                        if (sisaSebelum > 0L) {
                            TextButton(
                                onClick = { permintaan = sisaSebelum.toString(); error = null },
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("Isi Sisa", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("rpd_amount_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = metode == "Tunai", onClick = { metode = "Tunai" }, label = { Text("Tunai") })
                    FilterChip(selected = metode == "Non-Tunai", onClick = { metode = "Non-Tunai (CMS)" }, label = { Text("Non-Tunai (CMS)") })
                }
                if (metode == "Non-Tunai") {
                    OutlinedTextField(bank, { bank = it }, label = { Text("Bank Tujuan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(noRek, { noRek = it }, label = { Text("No. Rekening Tujuan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(penerima, { penerima = it }, label = { Text("Nama Penerima / Penyedia") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                OutlinedTextField(catatan, { catatan = it }, label = { Text("Catatan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = {
                val r = selectedRab
                if (r == null) { error = "Pilih kegiatan terlebih dahulu."; return@Button }
                val err = onSave(
                    r, matchingTermin?.idTermin ?: "TRM-${r.sumberDana}-1",
                    Formatters.todayIso(), req, metode, bank, noRek, penerima, catatan
                )
                if (err != null) error = err else onDismiss()
            }) { Text("Simpan Pengajuan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )

    if (showRkaPicker) {
        RkaPickerDialog(
            rabList = rabList,
            selectedId = selectedRab?.idRab,
            calculateCairLalu = calculateCairLalu,
            onDismiss = { showRkaPicker = false },
            onSelect = { chosen ->
                selectedRab = chosen
                error = null
                showRkaPicker = false
            }
        )
    }
}

@Composable
private fun RkaPickerDialog(
    rabList: List<MasterRabEntity>,
    selectedId: String?,
    calculateCairLalu: (MasterRabEntity) -> Long,
    onDismiss: () -> Unit,
    onSelect: (MasterRabEntity) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterSumber by remember { mutableStateOf("SEMUA") }
    var filterPka by remember { mutableStateOf("SEMUA") }

    val sumberOptions = remember(rabList) {
        listOf("SEMUA") + rabList.map { it.sumberDana }.distinct().sorted()
    }
    val pkaOptions = remember(rabList) {
        listOf("SEMUA") + rabList.map { it.pka }.distinct().sorted()
    }
    val filtered = remember(rabList, query, filterSumber, filterPka) {
        val q = query.trim()
        rabList.filter { item ->
            val matchSumber = filterSumber == "SEMUA" || item.sumberDana.equals(filterSumber, true)
            val matchPka = filterPka == "SEMUA" || item.pka.equals(filterPka, true)
            val matchQuery = q.isEmpty() ||
                item.uraianItem.contains(q, true) ||
                item.namaKegiatan.contains(q, true) ||
                item.kodeRek.contains(q, true) ||
                item.kodeKeg.contains(q, true) ||
                item.pka.contains(q, true) ||
                item.sumberDana.contains(q, true)
            matchSumber && matchPka && matchQuery
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Pilih Item RKA / RAB", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = "Menampilkan ${filtered.size} dari ${rabList.size} item RKA",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Cari uraian, kode rek, keg, PKA...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus pencarian", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("rka_picker_search")
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    sumberOptions.forEach { sd ->
                        FilterChip(
                            selected = filterSumber == sd,
                            onClick = { filterSumber = sd },
                            label = { Text(sd, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pkaOptions.forEach { pka ->
                        FilterChip(
                            selected = filterPka == pka,
                            onClick = { filterPka = pka },
                            label = { Text(pka, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 180.dp, max = 340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                text = "Tidak ada item RKA yang cocok dengan pencarian/filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 20.dp)
                            )
                        }
                    } else {
                        items(filtered, key = { it.idRab }) { r ->
                            val isSelected = r.idRab == selectedId
                            val cair = calculateCairLalu(r)
                            val sisaItem = r.jumlahPagu - cair
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelect(r) }
                                    .testTag("rka_picker_item_${r.idRab}"),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            SumberDanaChipBadge(r.sumberDana)
                                            Text(
                                                text = "${r.kodeKeg} • ${r.kodeRek}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Text(
                                            text = r.pka,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = r.uraianItem,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Pagu: ${Formatters.formatCompactRupiah(r.jumlahPagu)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Sisa: ${Formatters.formatCompactRupiah(sisaItem)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                            color = if (sisaItem <= 0L) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}
