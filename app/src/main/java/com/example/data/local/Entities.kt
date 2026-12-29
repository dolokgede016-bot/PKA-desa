package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "config")
data class ConfigEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val pin: String,
    val namaLengkap: String,
    val jabatan: String,
    val role: String, // Admin, Bendahara, PKA, Kades
    val status: String = "Aktif"
)

@Entity(tableName = "master_rab")
data class MasterRabEntity(
    @PrimaryKey val idRab: String,
    val tahunAnggaran: Int,
    val pka: String,
    val kodeKeg: String,
    val namaKegiatan: String,
    val kodeRek: String,
    val uraianItem: String,
    val sumberDana: String, // ADD, DDS, PBK, PAD, PBH, DLL
    val vol: Double,
    val satuan: String,
    val hargaSatuan: Long,
    val jumlahPagu: Long,
    val jenisBelanja: String // Barang, Jasa, Modal, Honor
)

@Entity(tableName = "sumber_dana_termin")
data class SumberDanaTerminEntity(
    @PrimaryKey val idTermin: String,
    val tahunAnggaran: Int,
    val sumberDana: String,
    val namaTermin: String,
    val persentase: Double,
    val paguTermin: Long,
    val status: String, // Draft, Aktif, Selesai
    val tglMulai: String,
    val tglSelesai: String
)

@Entity(tableName = "pencairan_rpd")
data class PencairanRpdEntity(
    @PrimaryKey val idPencairan: String,
    val noRpd: String,
    val tanggal: String,
    val idTermin: String,
    val sumberDana: String,
    val pka: String,
    val kodeKeg: String,
    val namaKegiatan: String,
    val kodeRek: String,
    val uraian: String,
    val metodeCair: String, // Tunai, Non-Tunai
    val bankTujuan: String = "",
    val noRekTujuan: String = "",
    val namaPenerima: String = "",
    val pagu: Long,
    val cairLalu: Long,
    val permintaanSekarang: Long,
    val jumlahSdSaatIni: Long,
    val sisaDana: Long,
    val statusVerifikasi: String, // Draft, Diajukan, Disetujui, Cair, Ditolak
    val catatan: String = "",
    val tahunAnggaran: Int = 2027,
    val synced: Boolean = false
)

@Entity(tableName = "spj_header")
data class SpjHeaderEntity(
    @PrimaryKey val idSpj: String,
    val idPencairan: String,
    val pka: String,
    val pkaJabatan: String,
    val namaKegiatan: String,
    val bidang: String,
    val lokasi: String,
    val kodeRek: String,
    val sumberDana: String,
    val tahunAnggaran: Int,
    val noSuratDasar: String,
    val tglSurat: String,
    val tglSurvei: String,
    val tglPenawaran: String,
    val tglEvaluasi: String,
    val tglNegosiasi: String,
    val tglSpk: String,
    val tglSerahTerima: String,
    val nilaiHps: Long,
    val nilaiPenawaran: Long,
    val nilaiNegosiasi: Long,
    val ppnPersen: Double = 11.0,
    val pph23_15Enabled: Boolean = false,
    val pph23_2Enabled: Boolean = false,
    val pph21_5Enabled: Boolean = false,
    val pajakMaminPersen: Double = 0.0,
    val pajakMaminNominal: Long = 0L,
    val pajakGalianCPersen: Double = 0.0,
    val pajakGalianCNominal: Long = 0L,
    val penyediaTerpilih: String,
    val alamatPenyedia: String,
    val direkturPenyedia: String,
    val npwpPenyedia: String,
    val ketuaTpk: String,
    val waktuPelaksanaanHari: Int,
    val tglMulai: String,
    val tglSelesai: String,
    val noPerdesApbdes: String = "Nomor 06 Tahun 2026",
    val statusSpj: String, // Draft, Lengkap, Arsip
    val isOfflineDraft: Boolean = true
)

@Entity(tableName = "spj_item")
data class SpjItemEntity(
    @PrimaryKey val idItem: String,
    val idSpj: String,
    val namaBarang: String,
    val spesifikasi: String,
    val vol: Double,
    val satuan: String,
    val hargaSatuanHps: Long,
    val hargaSatuanNego: Long,
    val jadwalPengadaan: String
)

@Entity(tableName = "spj_survei_harga")
data class SpjSurveiHargaEntity(
    @PrimaryKey val idSurvei: String,
    val idSpj: String,
    val namaToko: String,
    val alamatToko: String,
    val namaPemberiRef: String,
    val npwpToko: String = "",
    val noPenawaran: String = "",
    val totalHarga: Long,
    val hargaPerItemJson: String = "", // simple pipe-separated summary or optional detail
    val peringkat: Int,
    val statusAdmin: String = "V",
    val statusTeknis: String = "V",
    val statusHarga: String = "V",
    val keterangan: String = "Memenuhi Syarat"
)

@Entity(tableName = "spj_evaluasi_tpk")
data class SpjEvaluasiTpkEntity(
    @PrimaryKey val idEval: String,
    val idSpj: String,
    val namaTpk: String,
    val jabatanTpk: String,
    val statusAdmin: String = "Memenuhi",
    val statusTeknis: String = "Memenuhi",
    val statusHarga: String = "Wajar",
    val keterangan: String = ""
)

@Entity(tableName = "spj_foto_progres")
data class SpjFotoProgresEntity(
    @PrimaryKey val idFoto: String,
    val idSpj: String,
    val kategori: String, // Material, Progres_0, Progres_50, Progres_100
    val keterangan: String,
    val localPath: String,
    val driveFileUrl: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "log_aktivitas")
data class LogAktivitasEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val user: String,
    val aksi: String,
    val detail: String
)
