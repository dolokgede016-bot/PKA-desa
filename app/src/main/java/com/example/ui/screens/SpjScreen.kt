package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.local.PencairanRpdEntity
import com.example.data.local.SpjEvaluasiTpkEntity
import com.example.data.local.SpjFotoProgresEntity
import com.example.data.local.SpjHeaderEntity
import com.example.data.local.SpjItemEntity
import com.example.data.local.SpjSurveiHargaEntity
import com.example.ui.components.InfoBannerCard
import com.example.ui.components.StatusPill
import com.example.ui.components.SumberDanaChipBadge
import com.example.util.Formatters
import com.example.util.TaxCalculator
import java.io.File
import java.util.UUID

private val SPJ_14_DOCS = listOf(
    "1. Surat Permintaan Pelaksanaan Paket Pekerjaan (PKA ke TPK)",
    "2. Surat Tugas Survei Harga (Ketua TPK)",
    "3. Berita Acara Survei Harga & Lampiran (3 Toko Pembanding)",
    "4. Surat Permintaan Penawaran & Rencana/Jadwal Pengadaan",
    "5. Surat Penawaran Harga & Daftar Kuantitas/Harga (+PPN & Terbilang)",
    "6. Berita Acara Evaluasi Dokumen Penawaran & Tabel Checklist",
    "7. Berita Acara Hasil Negosiasi Teknis dan Harga",
    "8. Berita Acara Penetapan Calon Penyedia",
    "9. Surat Perintah Kerja (SPK) & Klausul Denda 1/1000 per hari",
    "10. Surat Penyerahan Hasil Pekerjaan 100% (Penyedia ke TPK)",
    "11. Berita Acara Penerimaan Barang (Penyedia ke PKA)",
    "12. BAST Hasil Pekerjaan (TPK ke PKA)",
    "13. BAST Hasil Pekerjaan (PKA ke Kepala Desa / PKPKD)",
    "14. Lampiran Dokumentasi Foto (Material, 0%, 50%, 100%)"
)

@Composable
fun SpjScreen(
    spjList: List<SpjHeaderEntity>,
    pencairanList: List<PencairanRpdEntity>,
    selectedSpjId: String?,
    allItems: List<SpjItemEntity>,
    allSurvei: List<SpjSurveiHargaEntity>,
    allEvaluasi: List<SpjEvaluasiTpkEntity>,
    allFotos: List<SpjFotoProgresEntity>,
    onSelectSpj: (String?) -> Unit,
    onCreateFromPencairan: (PencairanRpdEntity) -> Unit,
    onSaveHeader: (SpjHeaderEntity) -> Unit,
    onSaveHeaderSilent: (SpjHeaderEntity) -> Unit = onSaveHeader,
    onSaveItem: (SpjItemEntity) -> Unit,
    onDeleteItem: (String) -> Unit,
    onSaveSurvei: (SpjSurveiHargaEntity) -> Unit,
    onDeleteSurvei: (String) -> Unit,
    onSaveEvaluasi: (SpjEvaluasiTpkEntity) -> Unit,
    onDeleteEvaluasi: (String) -> Unit,
    onAddFoto: (Uri, String, String, String) -> Unit,
    onDeleteFoto: (String) -> Unit,
    onPreviewFullSpj: (SpjHeaderEntity) -> Unit
) {
    val activeHeader = spjList.find { it.idSpj == selectedSpjId }

    if (activeHeader != null) {
        BackHandler { onSelectSpj(null) }
        SpjDetailEditor(
            header = activeHeader,
            items = allItems.filter { it.idSpj == activeHeader.idSpj },
            survei = allSurvei.filter { it.idSpj == activeHeader.idSpj }.sortedBy { it.peringkat },
            evaluasi = allEvaluasi.filter { it.idSpj == activeHeader.idSpj },
            fotos = allFotos.filter { it.idSpj == activeHeader.idSpj },
            onBack = { onSelectSpj(null) },
            onSaveHeader = onSaveHeader,
            onSaveHeaderSilent = onSaveHeaderSilent,
            onSaveItem = onSaveItem,
            onDeleteItem = onDeleteItem,
            onSaveSurvei = onSaveSurvei,
            onDeleteSurvei = onDeleteSurvei,
            onSaveEvaluasi = onSaveEvaluasi,
            onDeleteEvaluasi = onDeleteEvaluasi,
            onAddFoto = onAddFoto,
            onDeleteFoto = onDeleteFoto,
            onPreviewFullSpj = { onPreviewFullSpj(activeHeader) }
        )
    } else {
        SpjListOverview(
            spjList = spjList,
            pencairanList = pencairanList,
            allSurvei = allSurvei,
            allFotos = allFotos,
            onSelectSpj = onSelectSpj,
            onCreateFromPencairan = onCreateFromPencairan,
            onPreviewFullSpj = onPreviewFullSpj
        )
    }
}

@Composable
private fun SpjListOverview(
    spjList: List<SpjHeaderEntity>,
    pencairanList: List<PencairanRpdEntity>,
    allSurvei: List<SpjSurveiHargaEntity>,
    allFotos: List<SpjFotoProgresEntity>,
    onSelectSpj: (String) -> Unit,
    onCreateFromPencairan: (PencairanRpdEntity) -> Unit,
    onPreviewFullSpj: (SpjHeaderEntity) -> Unit
) {
    var showCreatePicker by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Otomatisasi SPJ & Foto", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "14 dokumen pengadaan berurutan sesuai format a3.pdf",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showCreatePicker = true },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.testTag("spj_create_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Paket Baru", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (spjList.isEmpty()) {
            item {
                InfoBannerCard(
                    title = "Belum Ada Paket SPJ",
                    body = "Tekan 'Paket Baru' untuk menghasilkan 14 dokumen SPJ langsung dari transaksi RPD."
                )
            }
        }

        items(spjList, key = { it.idSpj }) { h ->
            val storeCount = allSurvei.count { it.idSpj == h.idSpj }
            val fotoCount = allFotos.count { it.idSpj == h.idSpj }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectSpj(h.idSpj) }
                    .testTag("spj_card_${h.idSpj}"),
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
                            SumberDanaChipBadge(h.sumberDana)
                            StatusPill(h.statusSpj)
                        }
                        Text(h.tglSurat, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(h.namaKegiatan, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${h.pka} • ${h.noSuratDasar} • ${h.penyediaTerpilih}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${Formatters.formatRupiah(h.nilaiNegosiasi)} • $storeCount toko • $fotoCount foto",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSelectSpj(h.idSpj) },
                            modifier = Modifier.weight(1f)
                        ) { Text("Lengkapi Data", style = MaterialTheme.typography.labelMedium) }
                        Button(
                            onClick = { onPreviewFullSpj(h) },
                            modifier = Modifier.weight(1f).testTag("export_spj_14_${h.idSpj}")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("14 Berkas PDF", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }

    if (showCreatePicker) {
        AlertDialog(
            onDismissRequest = { showCreatePicker = false },
            title = { Text("Pilih Transaksi RPD") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (pencairanList.isEmpty()) {
                        Text("Belum ada transaksi pencairan RPD.")
                    } else {
                        pencairanList.forEach { p ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCreateFromPencairan(p)
                                        showCreatePicker = false
                                    }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(p.uraian, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${p.noRpd} • ${Formatters.formatRupiah(p.permintaanSekarang)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCreatePicker = false }) { Text("Tutup") } }
        )
    }
}

@Composable
private fun SpjDetailEditor(
    header: SpjHeaderEntity,
    items: List<SpjItemEntity>,
    survei: List<SpjSurveiHargaEntity>,
    evaluasi: List<SpjEvaluasiTpkEntity>,
    fotos: List<SpjFotoProgresEntity>,
    onBack: () -> Unit,
    onSaveHeader: (SpjHeaderEntity) -> Unit,
    onSaveHeaderSilent: (SpjHeaderEntity) -> Unit,
    onSaveItem: (SpjItemEntity) -> Unit,
    onDeleteItem: (String) -> Unit,
    onSaveSurvei: (SpjSurveiHargaEntity) -> Unit,
    onDeleteSurvei: (String) -> Unit,
    onSaveEvaluasi: (SpjEvaluasiTpkEntity) -> Unit,
    onDeleteEvaluasi: (String) -> Unit,
    onAddFoto: (Uri, String, String, String) -> Unit,
    onDeleteFoto: (String) -> Unit,
    onPreviewFullSpj: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var showAddStore by remember { mutableStateOf(false) }
    var showAddItem by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<SpjItemEntity?>(null) }
    var showAddTpk by remember { mutableStateOf(false) }
    var selectedFotoKategori by remember { mutableStateOf("Material") }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAddFoto(uri, header.idSpj, selectedFotoKategori, "Dokumentasi $selectedFotoKategori - ${header.namaKegiatan}")
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { ok ->
        val uri = pendingCameraUri
        if (ok && uri != null) {
            onAddFoto(uri, header.idSpj, selectedFotoKategori, "Foto kamera $selectedFotoKategori")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Detail Header Bar
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, tonalElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("spj_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(header.namaKegiatan, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${header.noSuratDasar} • ${header.pka}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = onPreviewFullSpj,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.testTag("spj_export_bundle_button")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cetak 14", style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        PrimaryScrollableTabRow(selectedTabIndex = tab, edgePadding = 8.dp) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Data Inti") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Item & Pajak") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("3 Toko") })
            Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("TPK") })
            Tab(selected = tab == 4, onClick = { tab = 4 }, text = { Text("Foto (${fotos.size})") })
            Tab(selected = tab == 5, onClick = { tab = 5 }, text = { Text("14 Berkas") })
        }

        when (tab) {
            0 -> {
                var noSurat by remember(header.idSpj) { mutableStateOf(header.noSuratDasar) }
                var lokasi by remember(header.idSpj) { mutableStateOf(header.lokasi) }
                var penyedia by remember(header.idSpj) { mutableStateOf(header.penyediaTerpilih) }
                var alamatPenyedia by remember(header.idSpj) { mutableStateOf(header.alamatPenyedia) }
                var direktur by remember(header.idSpj) { mutableStateOf(header.direkturPenyedia) }
                var npwp by remember(header.idSpj) { mutableStateOf(header.npwpPenyedia) }
                var ketuaTpk by remember(header.idSpj) { mutableStateOf(header.ketuaTpk) }
                var waktuHari by remember(header.idSpj) { mutableStateOf(header.waktuPelaksanaanHari.toString()) }
                var tglMulai by remember(header.idSpj) { mutableStateOf(header.tglMulai) }
                var tglSelesai by remember(header.idSpj) {
                    mutableStateOf(
                        header.tglSelesai.ifBlank {
                            Formatters.calculateEndDateIso(header.tglMulai, header.waktuPelaksanaanHari)
                        }
                    )
                }
                var tglSurat by remember(header.idSpj) { mutableStateOf(header.tglSurat) }
                var tglSurvei by remember(header.idSpj) { mutableStateOf(header.tglSurvei) }
                var tglPenawaran by remember(header.idSpj) { mutableStateOf(header.tglPenawaran) }
                var tglEvaluasi by remember(header.idSpj) { mutableStateOf(header.tglEvaluasi) }
                var tglNegosiasi by remember(header.idSpj) { mutableStateOf(header.tglNegosiasi) }
                var tglSpk by remember(header.idSpj) { mutableStateOf(header.tglSpk) }
                var tglSerahTerima by remember(header.idSpj) { mutableStateOf(header.tglSerahTerima) }
                var activeDateField by remember { mutableStateOf<String?>(null) }
                var autoUrutSurat by remember(header.idSpj) { mutableStateOf(true) }
                var skipWeekends by remember(header.idSpj) { mutableStateOf(true) }

                val durasiInt = (waktuHari.toIntOrNull() ?: 1).coerceAtLeast(1)
                val scheduleWarnings = remember(
                    tglSurat, tglSurvei, tglPenawaran, tglEvaluasi,
                    tglNegosiasi, tglSpk, tglMulai, tglSelesai, tglSerahTerima
                ) {
                    Formatters.validateSpjSchedule(
                        tglSurat = tglSurat,
                        tglSurvei = tglSurvei,
                        tglPenawaran = tglPenawaran,
                        tglEvaluasi = tglEvaluasi,
                        tglNegosiasi = tglNegosiasi,
                        tglSpk = tglSpk,
                        tglMulai = tglMulai,
                        tglSelesai = tglSelesai,
                        tglSerahTerima = tglSerahTerima
                    )
                }

                fun persistCurrentSchedule(days: Int = durasiInt) {
                    onSaveHeaderSilent(
                        header.copy(
                            noSuratDasar = noSurat.trim(),
                            lokasi = lokasi.trim(),
                            penyediaTerpilih = penyedia.trim(),
                            alamatPenyedia = alamatPenyedia.trim(),
                            direkturPenyedia = direktur.trim(),
                            npwpPenyedia = npwp.trim(),
                            ketuaTpk = ketuaTpk.trim(),
                            waktuPelaksanaanHari = days,
                            tglSurat = tglSurat,
                            tglSurvei = tglSurvei,
                            tglPenawaran = tglPenawaran,
                            tglEvaluasi = tglEvaluasi,
                            tglNegosiasi = tglNegosiasi,
                            tglSpk = tglSpk,
                            tglSerahTerima = tglSerahTerima,
                            tglMulai = tglMulai,
                            tglSelesai = tglSelesai
                        )
                    )
                }

                fun applyAutoCascade(startIso: String, days: Int, skipWk: Boolean = skipWeekends) {
                    val s = Formatters.generateSpjSchedule(startIso, days, skipWeekends = skipWk)
                    tglMulai = s.tglMulai
                    tglSelesai = s.tglSelesai
                    tglSpk = s.tglSpk
                    tglNegosiasi = s.tglNegosiasi
                    tglEvaluasi = s.tglEvaluasi
                    tglPenawaran = s.tglPenawaran
                    tglSurvei = s.tglSurvei
                    tglSurat = s.tglSurat
                    tglSerahTerima = s.tglSerahTerima
                    waktuHari = s.durasiHari.toString()
                    persistCurrentSchedule(s.durasiHari)
                }

                val tglMintaPenawaran = remember(tglSurvei, tglPenawaran) {
                    Formatters.deriveTglPermintaanPenawaran(tglSurvei, tglPenawaran)
                }

                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        InfoBannerCard(
                            title = "Single Source of Truth",
                            body = "Satu kali isi data inti & jadwal otomatis mengisi seluruh 14 dokumen Word (.docx) & PDF, klausul denda 1/1000 SPK, dan Terbilang Rupiah."
                        )
                    }
                    // === JADWAL & DURASI PEKERJAAN (AUTO-CALC) ===
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column {
                                    Text("Jadwal Pelaksanaan & Otomatisasi 14 Surat", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${Formatters.formatTanggalIndo(tglMulai)} s.d. ${Formatters.formatTanggalIndo(tglSelesai)} ($durasiInt hari kalender)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DatePickerField(
                                        label = "Tgl Mulai",
                                        isoDate = tglMulai,
                                        modifier = Modifier.weight(1.2f).testTag("spj_tgl_mulai_picker"),
                                        onClick = { activeDateField = "mulai" }
                                    )
                                    OutlinedTextField(
                                        value = waktuHari,
                                        onValueChange = { raw ->
                                            val digits = raw.filter(Char::isDigit).take(4)
                                            waktuHari = digits
                                            val d = digits.toIntOrNull()
                                            if (d != null && d >= 1) {
                                                if (autoUrutSurat) {
                                                    val s = Formatters.generateSpjSchedule(tglMulai, d, skipWeekends)
                                                    tglSelesai = s.tglSelesai
                                                    tglSerahTerima = s.tglSerahTerima
                                                    tglSpk = s.tglSpk
                                                    tglNegosiasi = s.tglNegosiasi
                                                    tglEvaluasi = s.tglEvaluasi
                                                    tglPenawaran = s.tglPenawaran
                                                    tglSurvei = s.tglSurvei
                                                    tglSurat = s.tglSurat
                                                } else {
                                                    val end = Formatters.calculateEndDateIso(tglMulai, d)
                                                    tglSelesai = end
                                                    tglSerahTerima = if (skipWeekends) Formatters.shiftToNextWeekday(end) else end
                                                }
                                                persistCurrentSchedule(d)
                                            }
                                        },
                                        label = { Text("Durasi (Hari)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(0.8f).testTag("spj_durasi_hari_input")
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DatePickerField(
                                        label = "Tgl Selesai (Otomatis)",
                                        isoDate = tglSelesai,
                                        modifier = Modifier.weight(1f).testTag("spj_tgl_selesai_picker"),
                                        onClick = { activeDateField = "selesai" }
                                    )
                                    OutlinedButton(
                                        onClick = { applyAutoCascade(tglMulai, durasiInt, skipWeekends) },
                                        modifier = Modifier.align(Alignment.CenterVertically).height(52.dp).testTag("spj_auto_schedule_button")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Auto 14 Surat", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(7, 14, 21, 30, 45, 60).forEach { preset ->
                                        FilterChip(
                                            selected = durasiInt == preset,
                                            onClick = {
                                                if (autoUrutSurat) {
                                                    applyAutoCascade(tglMulai, preset, skipWeekends)
                                                } else {
                                                    waktuHari = preset.toString()
                                                    val end = Formatters.calculateEndDateIso(tglMulai, preset)
                                                    tglSelesai = end
                                                    tglSerahTerima = if (skipWeekends) Formatters.shiftToNextWeekday(end) else end
                                                    persistCurrentSchedule(preset)
                                                }
                                            },
                                            label = { Text("$preset hr", style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FilterChip(
                                        selected = autoUrutSurat,
                                        onClick = {
                                            val next = !autoUrutSurat
                                            autoUrutSurat = next
                                            if (next) applyAutoCascade(tglMulai, durasiInt, skipWeekends)
                                        },
                                        label = { Text("Auto Urut 14 Surat", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("spj_toggle_auto_urut")
                                    )
                                    FilterChip(
                                        selected = skipWeekends,
                                        onClick = {
                                            val next = !skipWeekends
                                            skipWeekends = next
                                            if (autoUrutSurat) applyAutoCascade(tglMulai, durasiInt, next)
                                        },
                                        label = { Text("Lewati Sabtu/Minggu", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("spj_toggle_skip_weekend")
                                    )
                                }

                                if (scheduleWarnings.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Warning,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                scheduleWarnings.forEach { w ->
                                                    Text(
                                                        text = w,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onErrorContainer
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                Text(
                                    text = "Ketuk tahapan di bawah untuk mengubah tanggal surat satuan:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StageDateRow("1. Permintaan PKA→TPK", tglSurat, "spj_stage_surat") { activeDateField = "surat" }
                                    StageDateRow("2–3. Survei Harga (3 Toko)", tglSurvei, "spj_stage_survei") { activeDateField = "survei" }
                                    StageDateRow(
                                        label = "4–5. Penawaran (Undangan: ${Formatters.formatTanggalIndo(tglMintaPenawaran)})",
                                        isoDate = tglPenawaran,
                                        tag = "spj_stage_penawaran"
                                    ) { activeDateField = "penawaran" }
                                    StageDateRow("6. Evaluasi Penawaran", tglEvaluasi, "spj_stage_evaluasi") { activeDateField = "evaluasi" }
                                    StageDateRow("7–8. Negosiasi & Penetapan", tglNegosiasi, "spj_stage_negosiasi") { activeDateField = "negosiasi" }
                                    StageDateRow("9. Surat Perintah Kerja (SPK)", tglSpk, "spj_stage_spk") { activeDateField = "spk" }
                                    StageDateRow("10–13. BAST / Serah Terima", tglSerahTerima, "spj_stage_bast") { activeDateField = "bast" }
                                }
                                Text(
                                    text = "Perubahan tanggal otomatis tersimpan agar menu Cetak 14 selalu memakai jadwal terbaru.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    item { OutlinedTextField(noSurat, { noSurat = it }, label = { Text("No. Surat Dasar / SPK") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(lokasi, { lokasi = it }, label = { Text("Lokasi Kegiatan") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(penyedia, { penyedia = it }, label = { Text("Penyedia Terpilih") }, modifier = Modifier.fillMaxWidth()) }
                    item { OutlinedTextField(alamatPenyedia, { alamatPenyedia = it }, label = { Text("Alamat Penyedia") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(direktur, { direktur = it }, label = { Text("Direktur/Pemilik") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(npwp, { npwp = it }, label = { Text("NPWP") }, modifier = Modifier.weight(1f))
                        }
                    }
                    item { OutlinedTextField(ketuaTpk, { ketuaTpk = it }, label = { Text("Ketua TPK") }, modifier = Modifier.fillMaxWidth()) }
                    item {
                        val activeLabels = buildList {
                            if (header.ppnPersen > 0.0) add("PPN ${TaxCalculator.formatRate(header.ppnPersen)}")
                            if (header.pph23_15Enabled) add("PPh 23 1,5%")
                            if (header.pph23_2Enabled) add("PPh 23 2%")
                            if (header.pph21_5Enabled) add("PPh 21 5%")
                            if (header.pajakMaminNominal > 0L || header.pajakMaminPersen > 0.0) add("Pajak Mamin")
                            if (header.pajakGalianCNominal > 0L || header.pajakGalianCPersen > 0.0) add("Galian C (MBLB)")
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Pajak Aktif", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (activeLabels.isEmpty()) "Belum ada pajak dipilih" else activeLabels.joinToString(" • "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                TextButton(
                                    onClick = { tab = 1 },
                                    modifier = Modifier.testTag("spj_goto_item_pajak_button")
                                ) {
                                    Text("Atur Pajak")
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                onSaveHeader(
                                    header.copy(
                                        noSuratDasar = noSurat.trim(),
                                        lokasi = lokasi.trim(),
                                        penyediaTerpilih = penyedia.trim(),
                                        alamatPenyedia = alamatPenyedia.trim(),
                                        direkturPenyedia = direktur.trim(),
                                        npwpPenyedia = npwp.trim(),
                                        ketuaTpk = ketuaTpk.trim(),
                                        waktuPelaksanaanHari = durasiInt,
                                        tglSurat = tglSurat,
                                        tglSurvei = tglSurvei,
                                        tglPenawaran = tglPenawaran,
                                        tglEvaluasi = tglEvaluasi,
                                        tglNegosiasi = tglNegosiasi,
                                        tglSpk = tglSpk,
                                        tglSerahTerima = tglSerahTerima,
                                        tglMulai = tglMulai,
                                        tglSelesai = tglSelesai,
                                        statusSpj = "Lengkap"
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_spj_header_button")
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Draft SPJ & Jadwal")
                        }
                    }
                }

                val currentField = activeDateField
                if (currentField != null) {
                    val initialIso = when (currentField) {
                        "mulai" -> tglMulai
                        "selesai" -> tglSelesai
                        "surat" -> tglSurat
                        "survei" -> tglSurvei
                        "penawaran" -> tglPenawaran
                        "evaluasi" -> tglEvaluasi
                        "negosiasi" -> tglNegosiasi
                        "spk" -> tglSpk
                        "bast" -> tglSerahTerima
                        else -> tglMulai
                    }
                    SpjDatePickerModal(
                        fieldKey = currentField,
                        initialIso = initialIso,
                        onDismiss = { activeDateField = null },
                        onDateSelected = { pickedIso ->
                            when (currentField) {
                                "mulai" -> {
                                    if (autoUrutSurat) {
                                        applyAutoCascade(pickedIso, durasiInt, skipWeekends)
                                    } else {
                                        tglMulai = pickedIso
                                        tglSpk = if (skipWeekends) Formatters.shiftToPreviousWeekday(pickedIso) else pickedIso
                                        val computedEnd = Formatters.calculateEndDateIso(pickedIso, durasiInt)
                                        tglSelesai = computedEnd
                                        tglSerahTerima = if (skipWeekends) Formatters.shiftToNextWeekday(computedEnd) else computedEnd
                                        persistCurrentSchedule(durasiInt)
                                    }
                                }
                                "selesai" -> {
                                    val newDays = Formatters.calculateDurationDaysInclusive(tglMulai, pickedIso)
                                    tglSelesai = pickedIso
                                    tglSerahTerima = if (skipWeekends) Formatters.shiftToNextWeekday(pickedIso) else pickedIso
                                    waktuHari = newDays.toString()
                                    persistCurrentSchedule(newDays)
                                }
                                "surat" -> {
                                    tglSurat = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                                "survei" -> {
                                    tglSurvei = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                                "penawaran" -> {
                                    tglPenawaran = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                                "evaluasi" -> {
                                    tglEvaluasi = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                                "negosiasi" -> {
                                    tglNegosiasi = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                                "spk" -> {
                                    tglSpk = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                                "bast" -> {
                                    tglSerahTerima = pickedIso
                                    persistCurrentSchedule(durasiInt)
                                }
                            }
                            activeDateField = null
                        }
                    )
                }
            }
            1 -> {
                var ppn by remember(header.idSpj, header.ppnPersen) {
                    mutableStateOf(if (header.ppnPersen % 1.0 == 0.0) header.ppnPersen.toLong().toString() else header.ppnPersen.toString())
                }
                var maminPersen by remember(header.idSpj, header.pajakMaminPersen) {
                    mutableStateOf(
                        when {
                            header.pajakMaminPersen <= 0.0 -> ""
                            header.pajakMaminPersen % 1.0 == 0.0 -> header.pajakMaminPersen.toLong().toString()
                            else -> header.pajakMaminPersen.toString()
                        }
                    )
                }
                var maminNominal by remember(header.idSpj, header.pajakMaminNominal) {
                    mutableStateOf(if (header.pajakMaminNominal > 0L) header.pajakMaminNominal.toString() else "")
                }
                var galianCPersen by remember(header.idSpj, header.pajakGalianCPersen) {
                    mutableStateOf(
                        when {
                            header.pajakGalianCPersen <= 0.0 -> ""
                            header.pajakGalianCPersen % 1.0 == 0.0 -> header.pajakGalianCPersen.toLong().toString()
                            else -> header.pajakGalianCPersen.toString()
                        }
                    )
                }
                var galianCNominal by remember(header.idSpj, header.pajakGalianCNominal) {
                    mutableStateOf(if (header.pajakGalianCNominal > 0L) header.pajakGalianCNominal.toString() else "")
                }

                val parsedPpn = ppn.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val parsedMaminPct = maminPersen.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val parsedMaminNom = maminNominal.filter(Char::isDigit).toLongOrNull() ?: 0L
                val parsedGalianPct = galianCPersen.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val parsedGalianNom = galianCNominal.filter(Char::isDigit).toLongOrNull() ?: 0L

                val liveHeader = header.copy(
                    ppnPersen = parsedPpn,
                    pajakMaminPersen = parsedMaminPct,
                    pajakMaminNominal = parsedMaminNom,
                    pajakGalianCPersen = parsedGalianPct,
                    pajakGalianCNominal = parsedGalianNom
                )
                val breakdown = TaxCalculator.calculate(liveHeader, items)

                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Live Summary Card
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                TaxSummaryRow("Subtotal / DPP", breakdown.subtotalDpp)
                                if (breakdown.ppnNominal > 0L) {
                                    TaxSummaryRow("PPN (${TaxCalculator.formatRate(parsedPpn)})", breakdown.ppnNominal)
                                }
                                breakdown.activeExtraTaxLines.forEach { line ->
                                    TaxSummaryRow(line.label, line.amount)
                                }
                                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
                                TaxSummaryRow("Total Nilai SPK (+PPN)", breakdown.totalNilaiSpk, bold = true, accent = true)
                                if (breakdown.totalPotonganPajak > 0L) {
                                    TaxSummaryRow("Total Semua Pajak", breakdown.totalSemuaPajak, bold = true)
                                    TaxSummaryRow("Bersih Diterima Penyedia", breakdown.bersihDiterimaPenyedia, bold = true)
                                }
                                Text(
                                    "Terbilang: ${Formatters.terbilangRupiah(breakdown.totalNilaiSpk)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Direct Tax Selection & Inputs Card inside Item & Pajak tab
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Pilih Pajak yang Dikenakan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = parsedPpn == 11.0,
                                        onClick = {
                                            val nextPpn = if (parsedPpn == 11.0) 0.0 else 11.0
                                            ppn = if (nextPpn == 0.0) "0" else "11"
                                            onSaveHeaderSilent(liveHeader.copy(ppnPersen = nextPpn))
                                        },
                                        label = { Text("PPN 11%", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("tax_chip_ppn_11")
                                    )
                                    FilterChip(
                                        selected = header.pph23_15Enabled,
                                        onClick = {
                                            onSaveHeaderSilent(liveHeader.copy(pph23_15Enabled = !header.pph23_15Enabled))
                                        },
                                        label = { Text("PPh 23 1,5%", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("tax_chip_pph23_15")
                                    )
                                    FilterChip(
                                        selected = header.pph23_2Enabled,
                                        onClick = {
                                            onSaveHeaderSilent(liveHeader.copy(pph23_2Enabled = !header.pph23_2Enabled))
                                        },
                                        label = { Text("PPh 23 2%", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("tax_chip_pph23_2")
                                    )
                                    FilterChip(
                                        selected = header.pph21_5Enabled,
                                        onClick = {
                                            onSaveHeaderSilent(liveHeader.copy(pph21_5Enabled = !header.pph21_5Enabled))
                                        },
                                        label = { Text("PPh 21 5%", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("tax_chip_pph21_5")
                                    )
                                }

                                OutlinedTextField(
                                    value = ppn,
                                    onValueChange = { ppn = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                                    label = { Text("Tarif PPN (%) — isi 0 jika non-PPN") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth().testTag("tax_ppn_input")
                                )

                                HorizontalDivider()

                                // Pajak Mamin
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Pajak Mamin (Makan & Minum)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    FilterChip(
                                        selected = parsedMaminPct == 10.0 && parsedMaminNom == 0L,
                                        onClick = {
                                            val active = parsedMaminPct == 10.0 && parsedMaminNom == 0L
                                            val nextPct = if (active) 0.0 else 10.0
                                            maminPersen = if (active) "" else "10"
                                            maminNominal = ""
                                            onSaveHeaderSilent(liveHeader.copy(pajakMaminPersen = nextPct, pajakMaminNominal = 0L))
                                        },
                                        label = { Text("10%", style = MaterialTheme.typography.labelSmall) },
                                        modifier = Modifier.testTag("tax_chip_mamin_10")
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = maminPersen,
                                        onValueChange = { maminPersen = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                                        label = { Text("Tarif (%)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(0.75f).testTag("tax_mamin_persen_input")
                                    )
                                    OutlinedTextField(
                                        value = maminNominal,
                                        onValueChange = { maminNominal = it.filter(Char::isDigit) },
                                        label = { Text("Nominal Rp (Opsional)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1.25f).testTag("tax_mamin_nominal_input")
                                    )
                                }

                                // Pajak Galian C (MBLB)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Pajak Galian C (MBLB)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("10", "20").forEach { pctOpt ->
                                            val pctVal = pctOpt.toDouble()
                                            val active = parsedGalianPct == pctVal && parsedGalianNom == 0L
                                            FilterChip(
                                                selected = active,
                                                onClick = {
                                                    val nextPct = if (active) 0.0 else pctVal
                                                    galianCPersen = if (active) "" else pctOpt
                                                    galianCNominal = ""
                                                    onSaveHeaderSilent(liveHeader.copy(pajakGalianCPersen = nextPct, pajakGalianCNominal = 0L))
                                                },
                                                label = { Text("$pctOpt%", style = MaterialTheme.typography.labelSmall) },
                                                modifier = Modifier.testTag("tax_chip_galian_$pctOpt")
                                            )
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = galianCPersen,
                                        onValueChange = { galianCPersen = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                                        label = { Text("Tarif (%)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(0.75f).testTag("tax_galian_persen_input")
                                    )
                                    OutlinedTextField(
                                        value = galianCNominal,
                                        onValueChange = { galianCNominal = it.filter(Char::isDigit) },
                                        label = { Text("Nominal Rp (Opsional)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1.25f).testTag("tax_galian_nominal_input")
                                    )
                                }

                                Text(
                                    "Pilihan chip langsung tersimpan otomatis. Tekan Simpan Pajak jika mengubah angka tarif/nominal manual.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { onSaveHeader(liveHeader) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_spj_tax_button")
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Simpan Pengaturan Pajak")
                                }
                            }
                        }
                    }

                    // Add Item Action
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Daftar Item (${items.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                onClick = { showAddItem = true },
                                modifier = Modifier.testTag("add_spj_item_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tambah Item")
                            }
                        }
                    }

                    items(items, key = { it.idItem }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingItem = item }
                                .testTag("spj_item_card_${item.idItem}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.namaBarang, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${item.spesifikasi} • ${item.vol} ${item.satuan} × ${Formatters.formatRupiah(item.hargaSatuanNego)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        Formatters.formatRupiah((item.vol * item.hargaSatuanNego).toLong()),
                                        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = { editingItem = item },
                                    modifier = Modifier.testTag("edit_spj_item_${item.idItem}")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit item", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteItem(item.idItem) },
                                    modifier = Modifier.testTag("delete_spj_item_${item.idItem}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus item", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        InfoBannerCard(
                            title = "Survei Harga (Minimal 3 Toko Pembanding)",
                            body = "Saat ini tercatat ${survei.size} toko. Peringkat 1 otomatis digunakan pada BA Penetapan & SPK."
                        )
                    }
                    item {
                        OutlinedButton(onClick = { showAddStore = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Store, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Toko Pembanding")
                        }
                    }
                    items(survei, key = { it.idSurvei }) { s ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, if (s.peringkat == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill("Peringkat ${s.peringkat}")
                                        StatusPill(s.statusAdmin)
                                    }
                                    IconButton(onClick = { onDeleteSurvei(s.idSurvei) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus toko", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Text(s.namaToko, style = MaterialTheme.typography.titleSmall)
                                Text("${s.alamatToko} • Ref: ${s.namaPemberiRef}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(Formatters.formatRupiah(s.totalHarga), style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), color = MaterialTheme.colorScheme.primary)
                                Text(s.keterangan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            3 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        OutlinedButton(onClick = { showAddTpk = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Anggota TPK")
                        }
                    }
                    items(evaluasi, key = { it.idEval }) { e ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${e.namaTpk} (${e.jabatanTpk})", style = MaterialTheme.typography.titleSmall)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(e.statusAdmin)
                                        StatusPill(e.statusTeknis)
                                        StatusPill(e.statusHarga)
                                    }
                                }
                                IconButton(onClick = { onDeleteEvaluasi(e.idEval) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Hapus TPK", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
            4 -> {
                val categories = listOf("Material", "Progres_0", "Progres_50", "Progres_100")
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    item {
                        Text("Kategori Dokumentasi", style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            categories.forEach { cat ->
                                FilterChip(
                                    selected = selectedFotoKategori == cat,
                                    onClick = { selectedFotoKategori = cat },
                                    label = { Text(cat.replace("_", " ")) }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val dir = File(context.filesDir, "photos").apply { mkdirs() }
                                    val file = File(dir, "cam_${System.currentTimeMillis()}.jpg")
                                    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                },
                                modifier = Modifier.weight(1f).testTag("spj_camera_button")
                            ) {
                                Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Kamera")
                            }
                            OutlinedButton(
                                onClick = {
                                    galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.weight(1f).testTag("spj_gallery_button")
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Galeri")
                            }
                        }
                    }
                    items(fotos, key = { it.idFoto }) { f ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    StatusPill(f.kategori.replace("_", " "))
                                    IconButton(onClick = { onDeleteFoto(f.idFoto) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Hapus foto", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                                AsyncImage(
                                    model = File(f.localPath),
                                    contentDescription = f.keterangan,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(f.keterangan, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = if (f.driveFileUrl.isNotBlank()) "Drive: ${f.driveFileUrl}" else "Tersimpan lokal (siap unggah saat URL Sheets aktif)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            5 -> {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        Button(
                            onClick = onPreviewFullSpj,
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("print_all_14_spj_button")
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cetak / Export 1 Berkas Lengkap (PDF / Word)")
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    items(SPJ_14_DOCS) { docName ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(docName, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddStore) {
        var nama by remember { mutableStateOf("") }
        var alamat by remember { mutableStateOf("") }
        var ref by remember { mutableStateOf("") }
        var total by remember { mutableStateOf("") }
        var rank by remember { mutableStateOf((survei.size + 1).toString()) }
        AlertDialog(
            onDismissRequest = { showAddStore = false },
            title = { Text("Tambah Toko Pembanding") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(nama, { nama = it }, label = { Text("Nama Toko / CV") }, singleLine = true)
                    OutlinedTextField(alamat, { alamat = it }, label = { Text("Alamat") }, singleLine = true)
                    OutlinedTextField(ref, { ref = it }, label = { Text("Nama Pemberi Referensi") }, singleLine = true)
                    OutlinedTextField(total, { total = it.filter(Char::isDigit) }, label = { Text("Total Penawaran (Rp)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                    OutlinedTextField(rank, { rank = it.filter(Char::isDigit) }, label = { Text("Peringkat (1/2/3)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = total.toLongOrNull() ?: 0L
                    if (nama.isNotBlank() && t > 0L) {
                        onSaveSurvei(
                            SpjSurveiHargaEntity(
                                idSurvei = "SRV-${UUID.randomUUID().toString().take(6).uppercase()}",
                                idSpj = header.idSpj,
                                namaToko = nama.trim(),
                                alamatToko = alamat.trim(),
                                namaPemberiRef = ref.trim(),
                                totalHarga = t,
                                peringkat = rank.toIntOrNull() ?: 1
                            )
                        )
                        showAddStore = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddStore = false }) { Text("Batal") } }
        )
    }

    if (showAddItem || editingItem != null) {
        val current = editingItem
        SpjItemEditorDialog(
            existing = current,
            idSpj = header.idSpj,
            onDismiss = {
                showAddItem = false
                editingItem = null
            },
            onSave = { saved ->
                onSaveItem(saved)
                showAddItem = false
                editingItem = null
            }
        )
    }

    if (showAddTpk) {
        var nama by remember { mutableStateOf("") }
        var jabatan by remember { mutableStateOf("Anggota") }
        AlertDialog(
            onDismissRequest = { showAddTpk = false },
            title = { Text("Tambah Anggota TPK") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(nama, { nama = it }, label = { Text("Nama Lengkap") }, singleLine = true)
                    OutlinedTextField(jabatan, { jabatan = it }, label = { Text("Jabatan (Ketua/Sekretaris/Anggota)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (nama.isNotBlank()) {
                        onSaveEvaluasi(
                            SpjEvaluasiTpkEntity(
                                idEval = "TPK-${UUID.randomUUID().toString().take(6).uppercase()}",
                                idSpj = header.idSpj,
                                namaTpk = nama.trim(),
                                jabatanTpk = jabatan.trim()
                            )
                        )
                        showAddTpk = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showAddTpk = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun DatePickerField(
    label: String,
    isoDate: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = Formatters.formatTanggalIndo(isoDate),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StageDateRow(
    label: String,
    isoDate: String,
    tag: String,
    onClick: () -> Unit
) {
    val isWeekend = remember(isoDate) { Formatters.isWeekendIso(isoDate) }
    val borderColor = if (isWeekend) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant
    val bgColor = if (isWeekend) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceContainerLowest
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(10.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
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
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = Formatters.formatTanggalPendekDenganHari(isoDate) + if (isWeekend) " • Akhir Pekan" else "",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isWeekend) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                Icons.Default.CalendarMonth,
                contentDescription = "Ubah tanggal $label",
                tint = if (isWeekend) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SpjDatePickerModal(
    fieldKey: String,
    initialIso: String,
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val initialMillis = remember(fieldKey, initialIso) { Formatters.parseIsoToMillis(initialIso) }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        initialDisplayedMonthMillis = initialMillis
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) onDateSelected(Formatters.millisToIso(millis))
                    else onDismiss()
                }
            ) { Text("Pilih") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    ) {
        DatePicker(state = state)
    }
}

@Composable
private fun TaxSummaryRow(
    label: String,
    amount: Long,
    bold: Boolean = false,
    accent: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall,
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = Formatters.formatRupiah(amount),
            style = (if (bold) MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall)
                .copy(fontFeatureSettings = "tnum"),
            color = if (accent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SpjItemEditorDialog(
    existing: SpjItemEntity?,
    idSpj: String,
    onDismiss: () -> Unit,
    onSave: (SpjItemEntity) -> Unit
) {
    val isEdit = existing != null
    var nama by remember(existing) { mutableStateOf(existing?.namaBarang ?: "") }
    var spec by remember(existing) { mutableStateOf(existing?.spesifikasi ?: "SNI") }
    var vol by remember(existing) {
        mutableStateOf(
            existing?.vol?.let { v -> if (v % 1.0 == 0.0) v.toLong().toString() else v.toString() } ?: "1"
        )
    }
    var satuan by remember(existing) { mutableStateOf(existing?.satuan ?: "Bh") }
    var hargaHps by remember(existing) { mutableStateOf(existing?.hargaSatuanHps?.toString() ?: "") }
    var hargaNego by remember(existing) { mutableStateOf(existing?.hargaSatuanNego?.toString() ?: "") }
    var jadwal by remember(existing) { mutableStateOf(existing?.jadwalPengadaan ?: "Tahap Pelaksanaan") }
    var errorMsg by remember(existing) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Edit Item Pengadaan" else "Tambah Item Pengadaan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; errorMsg = null },
                    label = { Text("Nama Barang / Pekerjaan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("spj_item_name_input")
                )
                OutlinedTextField(
                    value = spec,
                    onValueChange = { spec = it },
                    label = { Text("Spesifikasi Teknis") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("spj_item_spec_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = vol,
                        onValueChange = { vol = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' } },
                        label = { Text("Vol") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f).testTag("spj_item_vol_input")
                    )
                    OutlinedTextField(
                        value = satuan,
                        onValueChange = { satuan = it },
                        label = { Text("Satuan") },
                        singleLine = true,
                        modifier = Modifier.weight(1f).testTag("spj_item_satuan_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = hargaHps,
                        onValueChange = { hargaHps = it.filter(Char::isDigit) },
                        label = { Text("Harga HPS (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("spj_item_hps_input")
                    )
                    OutlinedTextField(
                        value = hargaNego,
                        onValueChange = { hargaNego = it.filter(Char::isDigit); errorMsg = null },
                        label = { Text("Harga Nego (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("spj_item_nego_input")
                    )
                }
                OutlinedTextField(
                    value = jadwal,
                    onValueChange = { jadwal = it },
                    label = { Text("Jadwal Pengadaan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("spj_item_jadwal_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val negoVal = hargaNego.toLongOrNull() ?: 0L
                    val hpsVal = hargaHps.toLongOrNull()?.takeIf { it > 0L } ?: negoVal
                    val volVal = vol.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 } ?: 1.0
                    if (nama.isBlank()) {
                        errorMsg = "Nama barang/pekerjaan wajib diisi."
                        return@Button
                    }
                    if (negoVal <= 0L) {
                        errorMsg = "Harga satuan nego harus lebih dari Rp 0."
                        return@Button
                    }
                    onSave(
                        SpjItemEntity(
                            idItem = existing?.idItem ?: "ITM-${UUID.randomUUID().toString().take(6).uppercase()}",
                            idSpj = idSpj,
                            namaBarang = nama.trim(),
                            spesifikasi = spec.trim().ifBlank { "-" },
                            vol = volVal,
                            satuan = satuan.trim().ifBlank { "Bh" },
                            hargaSatuanHps = hpsVal,
                            hargaSatuanNego = negoVal,
                            jadwalPengadaan = jadwal.trim().ifBlank { "Tahap Pelaksanaan" }
                        )
                    )
                },
                modifier = Modifier.testTag("spj_item_save_button")
            ) {
                Text(if (isEdit) "Simpan Perubahan" else "Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}


