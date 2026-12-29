package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.LogAktivitasEntity
import com.example.data.local.MasterRabEntity
import com.example.data.local.PencairanRpdEntity
import com.example.data.local.SpjEvaluasiTpkEntity
import com.example.data.local.SpjFotoProgresEntity
import com.example.data.local.SpjHeaderEntity
import com.example.data.local.SpjItemEntity
import com.example.data.local.SpjSurveiHargaEntity
import com.example.data.local.SumberDanaTerminEntity
import com.example.data.local.UserEntity
import com.example.data.repository.SimPkaRepository
import com.example.util.Formatters
import com.example.util.RabImportParser
import com.example.util.RabImportResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class DashboardSummary(
    val totalPagu: Long = 0,
    val totalCairTunai: Long = 0,
    val totalCairNonTunai: Long = 0,
    val totalDiajukan: Long = 0,
    val totalDisetujui: Long = 0,
    val sisaAnggaran: Long = 0,
    val rekapPka: List<RekapItem> = emptyList(),
    val rekapSumberDana: List<RekapItem> = emptyList(),
    val pendingApprovals: List<PencairanRpdEntity> = emptyList()
)

data class RekapItem(
    val label: String,
    val pagu: Long,
    val cair: Long,
    val jumlahKegiatan: Int
)

enum class AppTab(val route: String, val label: String) {
    DASHBOARD("dashboard", "Dashboard"),
    RAB("rab", "RAB"),
    TERMIN_RPD("termin_rpd", "RPD"),
    SPJ("spj", "SPJ & Foto"),
    SETTINGS("settings", "Pengaturan")
}

data class DocumentPreviewData(
    val title: String,
    val fileBaseName: String,
    val html: String,
    val docxBytes: ByteArray? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repo = SimPkaRepository(db)

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _selectedSpjId = MutableStateFlow<String?>(null)
    val selectedSpjId: StateFlow<String?> = _selectedSpjId.asStateFlow()

    private val _importPreview = MutableStateFlow<RabImportResult?>(null)
    val importPreview: StateFlow<RabImportResult?> = _importPreview.asStateFlow()

    private val _previewDoc = MutableStateFlow<DocumentPreviewData?>(null)
    val previewDoc: StateFlow<DocumentPreviewData?> = _previewDoc.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbar = _snackbar.asSharedFlow()

    val config: StateFlow<Map<String, String>> = repo.configFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
    val users: StateFlow<List<UserEntity>> = repo.usersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val rabList: StateFlow<List<MasterRabEntity>> = repo.rabFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val terminList: StateFlow<List<SumberDanaTerminEntity>> = repo.terminFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val pencairanList: StateFlow<List<PencairanRpdEntity>> = repo.pencairanFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val spjHeaders: StateFlow<List<SpjHeaderEntity>> = repo.spjHeadersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val spjItems: StateFlow<List<SpjItemEntity>> = repo.spjItemsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val spjSurvei: StateFlow<List<SpjSurveiHargaEntity>> = repo.spjSurveiFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val spjEvaluasi: StateFlow<List<SpjEvaluasiTpkEntity>> = repo.spjEvaluasiFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val spjFoto: StateFlow<List<SpjFotoProgresEntity>> = repo.spjFotoFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val logs: StateFlow<List<LogAktivitasEntity>> = repo.logsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeTahun: StateFlow<Int> = config
        .combine(MutableStateFlow(2027)) { cfg, fallback ->
            cfg["tahun_anggaran"]?.toIntOrNull() ?: fallback
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 2027)

    // Direct full-access native mode (no login gate / no role restriction)
    val visibleRab: StateFlow<List<MasterRabEntity>> = combine(rabList, activeTahun) { list, thn ->
        list.filter { it.tahunAnggaran == thn }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visiblePencairan: StateFlow<List<PencairanRpdEntity>> = combine(pencairanList, activeTahun) { list, thn ->
        list.filter { it.tahunAnggaran == thn }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val visibleSpj: StateFlow<List<SpjHeaderEntity>> = combine(spjHeaders, activeTahun) { list, thn ->
        list.filter { it.tahunAnggaran == thn }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardSummary: StateFlow<DashboardSummary> = combine(visibleRab, visiblePencairan) { rab, pencairan ->
        val totalPagu = rab.sumOf { it.jumlahPagu }
        val cairItems = pencairan.filter { it.statusVerifikasi == "Cair" }
        val cairTunai = cairItems.filter { it.metodeCair.equals("Tunai", true) }.sumOf { it.permintaanSekarang }
        val cairNonTunai = cairItems.filter { !it.metodeCair.equals("Tunai", true) }.sumOf { it.permintaanSekarang }
        val diajukan = pencairan.filter { it.statusVerifikasi == "Diajukan" }.sumOf { it.permintaanSekarang }
        val disetujui = pencairan.filter { it.statusVerifikasi == "Disetujui" }.sumOf { it.permintaanSekarang }

        val rekapPka = rab.groupBy { it.pka }.map { (pka, items) ->
            RekapItem(
                label = pka,
                pagu = items.sumOf { it.jumlahPagu },
                cair = cairItems.filter { it.pka.equals(pka, true) }.sumOf { it.permintaanSekarang },
                jumlahKegiatan = items.map { it.kodeKeg }.distinct().size
            )
        }.sortedByDescending { it.pagu }

        val rekapSumber = rab.groupBy { it.sumberDana }.map { (sd, items) ->
            RekapItem(
                label = sd,
                pagu = items.sumOf { it.jumlahPagu },
                cair = cairItems.filter { it.sumberDana.equals(sd, true) }.sumOf { it.permintaanSekarang },
                jumlahKegiatan = items.size
            )
        }.sortedByDescending { it.pagu }

        DashboardSummary(
            totalPagu = totalPagu,
            totalCairTunai = cairTunai,
            totalCairNonTunai = cairNonTunai,
            totalDiajukan = diajukan,
            totalDisetujui = disetujui,
            sisaAnggaran = (totalPagu - cairTunai - cairNonTunai).coerceAtLeast(0L),
            rekapPka = rekapPka,
            rekapSumberDana = rekapSumber,
            pendingApprovals = pencairan.filter { it.statusVerifikasi == "Diajukan" || it.statusVerifikasi == "Disetujui" }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardSummary())

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
        }
    }

    private fun actorName(): String = config.value["sekdes_nama"]?.ifBlank { "Operator Desa" } ?: "Operator Desa"

    fun login(username: String, pin: String) {
        viewModelScope.launch {
            val user = repo.authenticate(username, pin)
            if (user != null) {
                _currentUser.value = user
                _loginError.value = null
                _selectedTab.value = AppTab.DASHBOARD
                toast("Selamat datang, ${user.namaLengkap} (${user.role})")
            } else {
                _loginError.value = "Username atau PIN salah / akun tidak aktif."
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _selectedSpjId.value = null
        _loginError.value = null
    }

    fun selectTab(tab: AppTab) {
        _selectedTab.value = tab
    }

    fun selectSpj(idSpj: String?) {
        _selectedSpjId.value = idSpj
    }

    fun openDocumentPreview(data: DocumentPreviewData) {
        _previewDoc.value = data
    }

    fun closeDocumentPreview() {
        _previewDoc.value = null
    }

    fun clearImportPreview() {
        _importPreview.value = null
    }

    fun parseRabImportFile(uri: Uri, displayName: String) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                val res = RabImportParser.parseUri(getApplication(), uri, displayName, activeTahun.value)
                _importPreview.value = res
                if (res.items.isEmpty()) {
                    toast(res.warnings.firstOrNull() ?: "File tidak berisi baris RAB valid.")
                } else {
                    toast("Pratinjau siap: ${res.items.size} item dari sheet '${res.sheetName}'")
                }
            } catch (e: Exception) {
                toast("Gagal membaca file: ${e.localizedMessage}")
            } finally {
                _isBusy.value = false
            }
        }
    }

    fun confirmImportRab(replaceTahun: Boolean) {
        val preview = _importPreview.value ?: return
        viewModelScope.launch {
            repo.importRab(preview.items, if (replaceTahun) activeTahun.value else null, actorName())
            val url = config.value["apps_script_url"].orEmpty()
            if (url.startsWith("https://")) {
                val res = repo.pushAllRabToCloud(url, rabList.value, activeTahun.value, actorName())
                toast(if (res.ok) "RAB tersimpan & disinkronkan ke Google Sheets!" else "Tersimpan lokal. ${res.message}")
            } else {
                toast("Berhasil impor ${preview.items.size} baris RAB (${if (replaceTahun) "Replace" else "Append"}).")
            }
            _importPreview.value = null
        }
    }

    fun saveRabItem(item: MasterRabEntity) = viewModelScope.launch {
        repo.saveRabItem(item, actorName())
        toast("Item RAB '${item.uraianItem}' disimpan.")
    }

    fun deleteRabItem(idRab: String) = viewModelScope.launch {
        repo.deleteRabItem(idRab, actorName())
        toast("Item RAB dihapus.")
    }

    fun saveTermin(
        idTermin: String?,
        sumberDana: String,
        namaTermin: String,
        persentase: Double,
        status: String,
        tglMulai: String,
        tglSelesai: String
    ): String? {
        val paguSumber = rabList.value
            .filter { it.tahunAnggaran == activeTahun.value && it.sumberDana.equals(sumberDana, true) }
            .sumOf { it.jumlahPagu }
        if (paguSumber <= 0L) return "Belum ada Pagu Master RAB untuk $sumberDana."
        val otherPct = terminList.value
            .filter { it.tahunAnggaran == activeTahun.value && it.sumberDana.equals(sumberDana, true) && it.idTermin != idTermin }
            .sumOf { it.persentase }
        if (otherPct + persentase > 100.01) {
            return "Total persentase $sumberDana melebihi 100% (sisa ${Formatters.formatPercent(100.0 - otherPct)})."
        }
        val entity = SumberDanaTerminEntity(
            idTermin = idTermin ?: "TRM-$sumberDana-${UUID.randomUUID().toString().take(4).uppercase()}",
            tahunAnggaran = activeTahun.value,
            sumberDana = sumberDana,
            namaTermin = namaTermin,
            persentase = persentase,
            paguTermin = Math.round(paguSumber * (persentase / 100.0)),
            status = status,
            tglMulai = tglMulai,
            tglSelesai = tglSelesai
        )
        viewModelScope.launch {
            repo.saveTermin(entity, actorName())
            toast("Termin $sumberDana '${entity.namaTermin}' disimpan.")
        }
        return null
    }

    fun deleteTermin(idTermin: String) = viewModelScope.launch {
        repo.deleteTermin(idTermin, actorName())
        toast("Termin dihapus.")
    }

    fun calculateCairLaluForRab(rab: MasterRabEntity): Long {
        return pencairanList.value
            .filter {
                it.tahunAnggaran == rab.tahunAnggaran &&
                    it.sumberDana.equals(rab.sumberDana, true) &&
                    it.kodeKeg.trim().equals(rab.kodeKeg.trim(), true) &&
                    it.kodeRek.trim().equals(rab.kodeRek.trim(), true) &&
                    it.uraian.trim().equals(rab.uraianItem.trim(), true) &&
                    it.statusVerifikasi in listOf("Cair", "Disetujui")
            }
            .sumOf { it.permintaanSekarang }
    }

    fun savePencairan(
        rab: MasterRabEntity,
        idTermin: String,
        tanggal: String,
        permintaanSekarang: Long,
        metodeCair: String,
        bankTujuan: String,
        noRekTujuan: String,
        namaPenerima: String,
        catatan: String
    ): String? {
        if (permintaanSekarang <= 0L) return "Nominal permintaan harus lebih dari Rp 0."
        val cairLalu = calculateCairLaluForRab(rab)
        val sisaSebelum = rab.jumlahPagu - cairLalu
        if (permintaanSekarang > sisaSebelum) {
            return "Melebihi sisa dana! Maksimal ${Formatters.formatRupiah(sisaSebelum)}."
        }
        val jumlahSd = cairLalu + permintaanSekarang
        val sisaAkhir = rab.jumlahPagu - jumlahSd
        val seq = (pencairanList.value.size + 1).toString().padStart(3, '0')
        val prefix = config.value["prefix_nomor_surat"] ?: "020/"
        val initialStatus = "Diajukan"
        val entity = PencairanRpdEntity(
            idPencairan = "PCR-${rab.tahunAnggaran}-${UUID.randomUUID().toString().take(5).uppercase()}",
            noRpd = "${prefix}${seq}/RPD-${rab.sumberDana}/${rab.tahunAnggaran}",
            tanggal = tanggal,
            idTermin = idTermin,
            sumberDana = rab.sumberDana,
            pka = rab.pka,
            kodeKeg = rab.kodeKeg,
            namaKegiatan = rab.namaKegiatan,
            kodeRek = rab.kodeRek,
            uraian = rab.uraianItem,
            metodeCair = metodeCair,
            bankTujuan = bankTujuan,
            noRekTujuan = noRekTujuan,
            namaPenerima = namaPenerima,
            pagu = rab.jumlahPagu,
            cairLalu = cairLalu,
            permintaanSekarang = permintaanSekarang,
            jumlahSdSaatIni = jumlahSd,
            sisaDana = sisaAkhir,
            statusVerifikasi = initialStatus,
            catatan = catatan,
            tahunAnggaran = rab.tahunAnggaran
        )
        viewModelScope.launch {
            repo.savePencairan(entity, actorName())
            val url = config.value["apps_script_url"].orEmpty()
            if (url.startsWith("https://")) {
                val res = repo.syncPencairanToCloud(url, entity, actorName())
                toast(if (res.ok) "RPD ${entity.noRpd} tersimpan & terkirim ke Sheets." else "RPD disimpan lokal (offline draft).")
            } else {
                toast("RPD ${entity.noRpd} berhasil dibuat ($initialStatus).")
            }
        }
        return null
    }

    fun updatePencairanStatus(id: String, status: String, catatan: String = "") = viewModelScope.launch {
        repo.updatePencairanStatus(id, status, catatan, actorName())
        toast("Status pencairan diperbarui: $status")
    }

    fun deletePencairan(id: String) = viewModelScope.launch {
        repo.deletePencairan(id, actorName())
        toast("Pengajuan pencairan dihapus.")
    }

    fun createSpjFromPencairan(p: PencairanRpdEntity) = viewModelScope.launch {
        val created = repo.createSpjFromPencairan(p, config.value, actorName())
        _selectedSpjId.value = created.idSpj
        _selectedTab.value = AppTab.SPJ
        toast("Paket 14 dokumen SPJ siap dilengkapi!")
    }

    fun saveSpjHeader(header: SpjHeaderEntity) = viewModelScope.launch {
        repo.saveSpjHeader(header, actorName())
        toast("Draft SPJ disimpan lokal.")
    }

    fun saveSpjHeaderSilent(header: SpjHeaderEntity) = viewModelScope.launch {
        repo.saveSpjHeader(header, actorName())
    }

    fun saveSpjItem(item: SpjItemEntity) = viewModelScope.launch {
        repo.saveSpjItem(item)
        toast("Rincian barang disimpan.")
    }

    fun deleteSpjItem(id: String) = viewModelScope.launch {
        repo.deleteSpjItem(id)
    }

    fun saveSurvei(survei: SpjSurveiHargaEntity) = viewModelScope.launch {
        repo.saveSurvei(survei)
        toast("Toko pembanding '${survei.namaToko}' disimpan.")
    }

    fun deleteSurvei(id: String) = viewModelScope.launch {
        repo.deleteSurvei(id)
    }

    fun saveEvaluasi(eval: SpjEvaluasiTpkEntity) = viewModelScope.launch {
        repo.saveEvaluasi(eval)
        toast("Anggota TPK '${eval.namaTpk}' disimpan.")
    }

    fun deleteEvaluasi(id: String) = viewModelScope.launch {
        repo.deleteEvaluasi(id)
    }

    fun addSpjFoto(uri: Uri, idSpj: String, kategori: String, keterangan: String) = viewModelScope.launch {
        _isBusy.value = true
        try {
            val saved = repo.compressAndSavePhoto(getApplication(), uri, idSpj, kategori, keterangan, actorName())
            val url = config.value["apps_script_url"].orEmpty()
            val header = spjHeaders.value.find { it.idSpj == idSpj }
            if (url.startsWith("https://") && header != null) {
                val res = repo.syncFotoToDrive(url, saved, header, actorName())
                toast(res.message)
            } else {
                toast("Foto $kategori dikompresi & disimpan offline.")
            }
        } catch (e: Exception) {
            toast("Gagal menyimpan foto: ${e.localizedMessage}")
        } finally {
            _isBusy.value = false
        }
    }

    fun deleteFoto(id: String) = viewModelScope.launch {
        repo.deleteFoto(id)
        toast("Foto dihapus.")
    }

    fun saveConfig(updates: Map<String, String>) = viewModelScope.launch {
        repo.saveConfig(updates, actorName())
        toast("Profil desa & pengaturan disimpan.")
    }

    fun saveUser(user: UserEntity) = viewModelScope.launch {
        repo.saveUser(user, actorName())
        toast("Pengguna '${user.namaLengkap}' disimpan.")
    }

    fun deleteUser(id: String) = viewModelScope.launch {
        repo.deleteUser(id, actorName())
        toast("Pengguna dihapus.")
    }

    fun testAppsScriptConnection(url: String) = viewModelScope.launch {
        _isBusy.value = true
        val res = repo.testConnection(url)
        _syncMessage.value = res.message
        toast(res.message)
        _isBusy.value = false
    }

    fun syncAllToCloud() = viewModelScope.launch {
        val url = config.value["apps_script_url"].orEmpty()
        if (!url.startsWith("https://")) {
            toast("Isi URL Web App Apps Script terlebih dahulu di Pengaturan.")
            return@launch
        }
        _isBusy.value = true
        val rabRes = repo.pushAllRabToCloud(url, rabList.value, activeTahun.value, actorName())
        var okCount = 0
        pencairanList.value.filter { !it.synced }.forEach { p ->
            if (repo.syncPencairanToCloud(url, p, actorName()).ok) okCount++
        }
        _syncMessage.value = if (rabRes.ok) "RAB tersinkron & $okCount RPD terunggah." else rabRes.message
        toast(_syncMessage.value ?: "Selesai.")
        _isBusy.value = false
    }

    fun toast(msg: String) {
        _snackbar.tryEmit(msg)
    }

    fun loadCodeGsFromAssets(): String {
        return try {
            getApplication<Application>().assets.open("code.gs").bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            "// File code.gs tidak ditemukan di assets."
        }
    }
}
