package com.example.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.example.data.local.AppDatabase
import com.example.data.local.ConfigEntity
import com.example.data.local.LogAktivitasEntity
import com.example.data.local.MasterRabEntity
import com.example.data.local.PencairanRpdEntity
import com.example.data.local.SeedData
import com.example.data.local.SpjEvaluasiTpkEntity
import com.example.data.local.SpjFotoProgresEntity
import com.example.data.local.SpjHeaderEntity
import com.example.data.local.SpjItemEntity
import com.example.data.local.SpjSurveiHargaEntity
import com.example.data.local.SumberDanaTerminEntity
import com.example.data.local.UserEntity
import com.example.data.remote.AppsScriptClient
import com.example.data.remote.SyncResult
import com.example.util.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class SimPkaRepository(
    private val db: AppDatabase,
    private val remote: AppsScriptClient = AppsScriptClient()
) {
    val configFlow: Flow<Map<String, String>> = db.configDao().observeAll().map { list ->
        list.associate { it.key to it.value }
    }
    val usersFlow: Flow<List<UserEntity>> = db.userDao().observeAll()
    val rabFlow: Flow<List<MasterRabEntity>> = db.masterRabDao().observeAll()
    val terminFlow: Flow<List<SumberDanaTerminEntity>> = db.terminDao().observeAll()
    val pencairanFlow: Flow<List<PencairanRpdEntity>> = db.pencairanDao().observeAll()
    val spjHeadersFlow: Flow<List<SpjHeaderEntity>> = db.spjDao().observeHeaders()
    val spjItemsFlow: Flow<List<SpjItemEntity>> = db.spjDao().observeAllItems()
    val spjSurveiFlow: Flow<List<SpjSurveiHargaEntity>> = db.spjDao().observeAllSurvei()
    val spjEvaluasiFlow: Flow<List<SpjEvaluasiTpkEntity>> = db.spjDao().observeAllEvaluasi()
    val spjFotoFlow: Flow<List<SpjFotoProgresEntity>> = db.spjDao().observeAllFoto()
    val logsFlow: Flow<List<LogAktivitasEntity>> = db.logDao().observeRecent()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (db.configDao().getAll().isEmpty()) {
            db.configDao().upsertAll(SeedData.defaultConfig)
        }
        if (db.userDao().count() == 0) {
            db.userDao().upsertAll(SeedData.defaultUsers)
        }
        if (db.masterRabDao().count() == 0) {
            db.masterRabDao().upsertAll(SeedData.masterRab2027)
        }
        if (db.terminDao().count() == 0) {
            db.terminDao().upsertAll(SeedData.defaultTermin(SeedData.masterRab2027))
        }
        if (db.pencairanDao().count() == 0) {
            db.pencairanDao().upsertAll(SeedData.defaultPencairan)
        }
        if (db.spjDao().countHeaders() == 0) {
            db.spjDao().upsertHeaders(SeedData.defaultSpjHeader)
            db.spjDao().upsertItems(SeedData.defaultSpjItems)
            db.spjDao().upsertAllSurvei(SeedData.defaultSurvei)
            db.spjDao().upsertEvaluasi(SeedData.defaultEvaluasiTpk)
        }
    }

    suspend fun authenticate(username: String, pin: String): UserEntity? =
        db.userDao().authenticate(username.trim(), pin.trim())

    suspend fun saveConfig(updates: Map<String, String>, actor: String) {
        db.configDao().upsertAll(updates.map { ConfigEntity(it.key, it.value) })
        log(actor, "CONFIG_UPDATE", "Profil/pengaturan desa diperbarui")
    }

    suspend fun saveUser(user: UserEntity, actor: String) {
        db.userDao().upsert(user)
        log(actor, "SAVE_USER", "${user.namaLengkap} (${user.role})")
    }

    suspend fun deleteUser(id: String, actor: String) {
        db.userDao().deleteById(id)
        log(actor, "DELETE_USER", id)
    }

    suspend fun importRab(items: List<MasterRabEntity>, replaceTahun: Int?, actor: String) {
        if (replaceTahun != null) {
            db.masterRabDao().replaceTahun(replaceTahun, items)
            log(actor, "IMPORT_RAB_REPLACE", "TA $replaceTahun: ${items.size} baris")
        } else {
            db.masterRabDao().upsertAll(items)
            log(actor, "IMPORT_RAB_APPEND", "${items.size} baris ditambahkan")
        }
    }

    suspend fun saveRabItem(item: MasterRabEntity, actor: String) {
        db.masterRabDao().upsert(item)
        log(actor, "SAVE_RAB", "${item.kodeRek} - ${item.uraianItem}")
    }

    suspend fun deleteRabItem(idRab: String, actor: String) {
        db.masterRabDao().deleteById(idRab)
        log(actor, "DELETE_RAB", idRab)
    }

    suspend fun saveTermin(termin: SumberDanaTerminEntity, actor: String) {
        db.terminDao().upsert(termin)
        log(actor, "SAVE_TERMIN", "${termin.sumberDana} - ${termin.namaTermin} (${termin.persentase}%)")
    }

    suspend fun deleteTermin(idTermin: String, actor: String) {
        db.terminDao().deleteById(idTermin)
        log(actor, "DELETE_TERMIN", idTermin)
    }

    suspend fun savePencairan(entity: PencairanRpdEntity, actor: String) {
        db.pencairanDao().upsert(entity)
        log(actor, "SAVE_RPD", "${entity.noRpd} (${entity.metodeCair}) ${Formatters.formatRupiah(entity.permintaanSekarang)}")
    }

    suspend fun updatePencairanStatus(id: String, status: String, catatan: String, actor: String) {
        db.pencairanDao().updateStatus(id, status, catatan)
        log(actor, "STATUS_RPD", "$id -> $status")
    }

    suspend fun deletePencairan(id: String, actor: String) {
        db.pencairanDao().deleteById(id)
        log(actor, "DELETE_RPD", id)
    }

    suspend fun saveSpjHeader(header: SpjHeaderEntity, actor: String) {
        db.spjDao().upsertHeader(header)
        log(actor, "SAVE_SPJ", "${header.idSpj} - ${header.namaKegiatan}")
    }

    suspend fun createSpjFromPencairan(p: PencairanRpdEntity, config: Map<String, String>, actor: String): SpjHeaderEntity {
        val idSpj = "SPJ-${p.tahunAnggaran}-${UUID.randomUUID().toString().take(4).uppercase()}"
        val schedule = Formatters.generateSpjSchedule(p.tanggal, 14, skipWeekends = true)
        val jadwalLabel = Formatters.formatJadwalPengadaanFromRange(schedule.tglMulai, schedule.tglSelesai)
        val header = SpjHeaderEntity(
            idSpj = idSpj,
            idPencairan = p.idPencairan,
            pka = p.pka,
            pkaJabatan = "Pelaksana Kegiatan Anggaran",
            namaKegiatan = p.namaKegiatan,
            bidang = Formatters.bidangLabelFromKodeKeg(p.kodeKeg).second,
            lokasi = "Desa Dolokgede, Kec. Tambakrejo, Kab. Bojonegoro",
            kodeRek = p.kodeRek,
            sumberDana = p.sumberDana,
            tahunAnggaran = p.tahunAnggaran,
            noSuratDasar = "${config["prefix_nomor_surat"] ?: "020/"}${p.noRpd.substringAfter("/").substringBefore("/")}/DD/${p.tahunAnggaran}",
            tglSurat = schedule.tglSurat,
            tglSurvei = schedule.tglSurvei,
            tglPenawaran = schedule.tglPenawaran,
            tglEvaluasi = schedule.tglEvaluasi,
            tglNegosiasi = schedule.tglNegosiasi,
            tglSpk = schedule.tglSpk,
            tglSerahTerima = schedule.tglSerahTerima,
            nilaiHps = p.permintaanSekarang,
            nilaiPenawaran = p.permintaanSekarang,
            nilaiNegosiasi = p.permintaanSekarang,
            ppnPersen = config["ppn_persen"]?.toDoubleOrNull() ?: 11.0,
            penyediaTerpilih = p.namaPenerima.ifBlank { "CV Mitra Desa Dolokgede" },
            alamatPenyedia = "Kec. Tambakrejo, Kab. Bojonegoro",
            direkturPenyedia = "Pimpinan Penyedia",
            npwpPenyedia = "-",
            ketuaTpk = "Slamet Hariyanto",
            waktuPelaksanaanHari = schedule.durasiHari,
            tglMulai = schedule.tglMulai,
            tglSelesai = schedule.tglSelesai,
            noPerdesApbdes = config["perdes_apbdes"] ?: "Nomor 06 Tahun 2026",
            statusSpj = "Draft",
            isOfflineDraft = true
        )
        db.spjDao().upsertHeader(header)
        val ppnDiv = 1.0 + (header.ppnPersen / 100.0)
        val baseHarga = (p.permintaanSekarang / ppnDiv).toLong()
        db.spjDao().upsertItem(
            SpjItemEntity(
                idItem = "ITM-${UUID.randomUUID().toString().take(6).uppercase()}",
                idSpj = idSpj,
                namaBarang = p.uraian,
                spesifikasi = "Sesuai RAB / SNI",
                vol = 1.0,
                satuan = "LS",
                hargaSatuanHps = baseHarga,
                hargaSatuanNego = baseHarga,
                jadwalPengadaan = jadwalLabel
            )
        )
        // Seed default 3 comparison stores & 3 TPK members so SPJ can be edited right away
        db.spjDao().upsertAllSurvei(
            listOf(
                SpjSurveiHargaEntity("SRV-${UUID.randomUUID().toString().take(5)}", idSpj, header.penyediaTerpilih, "Tambakrejo, Bojonegoro", header.direkturPenyedia, totalHarga = p.permintaanSekarang, peringkat = 1),
                SpjSurveiHargaEntity("SRV-${UUID.randomUUID().toString().take(5)}", idSpj, "TB Pembanding 2", "Bojonegoro", "Pemilik Toko 2", totalHarga = (p.permintaanSekarang * 1.02).toLong(), peringkat = 2),
                SpjSurveiHargaEntity("SRV-${UUID.randomUUID().toString().take(5)}", idSpj, "UD Pembanding 3", "Bojonegoro", "Pemilik Toko 3", totalHarga = (p.permintaanSekarang * 1.05).toLong(), peringkat = 3)
            )
        )
        db.spjDao().upsertEvaluasi(
            listOf(
                SpjEvaluasiTpkEntity("TPK-${UUID.randomUUID().toString().take(5)}", idSpj, header.ketuaTpk, "Ketua"),
                SpjEvaluasiTpkEntity("TPK-${UUID.randomUUID().toString().take(5)}", idSpj, "Dwi Santoso", "Sekretaris"),
                SpjEvaluasiTpkEntity("TPK-${UUID.randomUUID().toString().take(5)}", idSpj, "Suyono", "Anggota")
            )
        )
        log(actor, "CREATE_SPJ", "Generate paket SPJ dari ${p.noRpd}")
        return header
    }

    suspend fun saveSpjItem(item: SpjItemEntity) = db.spjDao().upsertItem(item)
    suspend fun deleteSpjItem(id: String) = db.spjDao().deleteItem(id)
    suspend fun saveSurvei(item: SpjSurveiHargaEntity) = db.spjDao().upsertSurvei(item)
    suspend fun deleteSurvei(id: String) = db.spjDao().deleteSurvei(id)
    suspend fun saveEvaluasi(item: SpjEvaluasiTpkEntity) = db.spjDao().upsertOneEvaluasi(item)
    suspend fun deleteEvaluasi(id: String) = db.spjDao().deleteEvaluasi(id)
    suspend fun deleteFoto(id: String) = db.spjDao().deleteFoto(id)

    suspend fun compressAndSavePhoto(
        context: Context,
        sourceUri: Uri,
        idSpj: String,
        kategori: String,
        keterangan: String,
        actor: String
    ): SpjFotoProgresEntity = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "photos/$idSpj").apply { mkdirs() }
        val idFoto = "FT-${UUID.randomUUID().toString().take(8).uppercase()}"
        val destFile = File(dir, "${kategori}_${idFoto}.jpg")

        val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Gagal membaca gambar")
        val bmp = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            ?: throw IllegalStateException("Format gambar tidak valid")
        val maxSide = 1024
        val scale = minOf(1f, maxSide.toFloat() / maxOf(bmp.width, bmp.height).toFloat())
        val resized = if (scale < 1f) {
            Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true)
        } else bmp

        FileOutputStream(destFile).use { fos ->
            resized.compress(Bitmap.CompressFormat.JPEG, 80, fos)
        }

        val entity = SpjFotoProgresEntity(
            idFoto = idFoto,
            idSpj = idSpj,
            kategori = kategori,
            keterangan = keterangan.ifBlank { "Dokumentasi $kategori" },
            localPath = destFile.absolutePath,
            driveFileUrl = "",
            timestamp = System.currentTimeMillis()
        )
        db.spjDao().upsertFoto(entity)
        log(actor, "ADD_FOTO", "$idSpj [$kategori]")
        entity
    }

    suspend fun testConnection(url: String): SyncResult = remote.ping(url)

    suspend fun syncPencairanToCloud(url: String, p: PencairanRpdEntity, actor: String): SyncResult {
        val payload = JSONObject().apply {
            put("action", "savePencairan")
            put("user", actor)
            put("data", JSONObject().apply {
                put("ID_Pencairan", p.idPencairan)
                put("No_RPD", p.noRpd)
                put("Tanggal", p.tanggal)
                put("ID_Termin", p.idTermin)
                put("Sumber_Dana", p.sumberDana)
                put("PKA", p.pka)
                put("Kode_Keg", p.kodeKeg)
                put("Nama_Kegiatan", p.namaKegiatan)
                put("Kode_Rek", p.kodeRek)
                put("Uraian", p.uraian)
                put("Metode_Cair", p.metodeCair)
                put("Bank_Tujuan", p.bankTujuan)
                put("No_Rek_Tujuan", p.noRekTujuan)
                put("Nama_Penerima", p.namaPenerima)
                put("Pagu", p.pagu)
                put("Cair_Lalu", p.cairLalu)
                put("Permintaan_Sekarang", p.permintaanSekarang)
                put("Jumlah_SD_Saat_Ini", p.jumlahSdSaatIni)
                put("Sisa_Dana", p.sisaDana)
                put("Status_Verifikasi", p.statusVerifikasi)
                put("Catatan", p.catatan)
                put("Tahun_Anggaran", p.tahunAnggaran)
            })
        }
        val res = remote.postJson(url, payload)
        if (res.ok) db.pencairanDao().markSynced(p.idPencairan, true)
        return res
    }

    suspend fun syncFotoToDrive(url: String, foto: SpjFotoProgresEntity, header: SpjHeaderEntity, actor: String): SyncResult =
        withContext(Dispatchers.IO) {
            val file = File(foto.localPath)
            if (!file.exists()) return@withContext SyncResult(false, "File foto lokal tidak ditemukan")
            val b64 = Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
            val (ok, msgOrUrl) = remote.uploadFotoBase64(
                baseUrl = url,
                idFoto = foto.idFoto,
                idSpj = foto.idSpj,
                tahun = header.tahunAnggaran,
                pka = header.pka,
                kategori = foto.kategori,
                keterangan = foto.keterangan,
                fileName = file.name,
                base64Data = b64,
                user = actor
            )
            if (ok) {
                db.spjDao().upsertFoto(foto.copy(driveFileUrl = msgOrUrl))
                SyncResult(true, "Foto terunggah ke Drive: SPJ_DESA_DOLOKGEDE/${header.tahunAnggaran}/${header.pka}", msgOrUrl)
            } else {
                SyncResult(false, msgOrUrl)
            }
        }

    suspend fun pushAllRabToCloud(url: String, rab: List<MasterRabEntity>, tahun: Int, actor: String): SyncResult {
        val arr = JSONArray()
        rab.filter { it.tahunAnggaran == tahun }.forEach { r ->
            arr.put(JSONObject().apply {
                put("ID_RAB", r.idRab)
                put("Tahun_Anggaran", r.tahunAnggaran)
                put("PKA", r.pka)
                put("Kode_Keg", r.kodeKeg)
                put("Nama_Kegiatan", r.namaKegiatan)
                put("Kode_Rek", r.kodeRek)
                put("Uraian_Item", r.uraianItem)
                put("Sumber_Dana", r.sumberDana)
                put("Vol", r.vol)
                put("Satuan", r.satuan)
                put("Harga_Satuan", r.hargaSatuan)
                put("Jumlah_Pagu", r.jumlahPagu)
                put("Jenis_Belanja", r.jenisBelanja)
            })
        }
        return remote.pushRabBatch(url, arr, "replace", tahun, actor)
    }

    private suspend fun log(user: String, aksi: String, detail: String) {
        db.logDao().insert(
            LogAktivitasEntity(
                timestamp = Formatters.nowTimestamp(),
                user = user,
                aksi = aksi,
                detail = detail
            )
        )
    }
}
