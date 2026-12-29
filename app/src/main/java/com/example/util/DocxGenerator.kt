package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.local.MasterRabEntity
import com.example.data.local.PencairanRpdEntity
import com.example.data.local.SpjEvaluasiTpkEntity
import com.example.data.local.SpjFotoProgresEntity
import com.example.data.local.SpjHeaderEntity
import com.example.data.local.SpjItemEntity
import com.example.data.local.SpjSurveiHargaEntity
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Pure-Kotlin OOXML (.docx) generator producing genuine, warning-free Microsoft Word files
 * with exact A4 portrait layout, real embedded logo & progress photos, crisp table borders,
 * Times New Roman typography, and hard page breaks for all 14 SPJ documents and RPD (a2.pdf).
 */
object DocxGenerator {

    private const val PAGE_W = 11906 // A4 portrait width in twips (210mm)
    private const val PAGE_H = 16838 // A4 portrait height in twips (297mm)
    private const val MARGIN = 850   // 1.5 cm in twips
    private const val CONTENT_W = PAGE_W - (MARGIN * 2) // 10206 twips (~18 cm)

    private data class MediaAsset(
        val relId: String,
        val fileName: String,
        val contentType: String,
        val bytes: ByteArray,
        val widthEmu: Long,
        val heightEmu: Long
    )

    fun shareDocxFile(context: Context, fileName: String, bytes: ByteArray) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = if (fileName.endsWith(".docx", true)) fileName else "$fileName.docx"
        val file = File(dir, safeName)
        FileOutputStream(file).use { it.write(bytes) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Buka / Bagikan Word (.docx)"))
    }

    fun generateSpj14Docx(
        context: Context,
        config: Map<String, String>,
        header: SpjHeaderEntity,
        items: List<SpjItemEntity>,
        survei: List<SpjSurveiHargaEntity>,
        evaluasi: List<SpjEvaluasiTpkEntity>,
        fotos: List<SpjFotoProgresEntity>
    ): ByteArray {
        val media = mutableListOf<MediaAsset>()
        val logoAsset = loadLogoAsset(context, "rIdLogo")
        if (logoAsset != null) media += logoAsset

        // Pre-load photos into media list
        val fotoAssets = mutableMapOf<String, MediaAsset>()
        fotos.forEachIndexed { idx, f ->
            val asset = loadPhotoAsset(f.localPath, "rIdFoto$idx", "foto_$idx.jpg")
            if (asset != null) {
                media += asset
                fotoAssets[f.idFoto] = asset
            }
        }

        val pemkab = config["pemkab"] ?: "PEMERINTAH KABUPATEN BOJONEGORO"
        val kecamatan = config["kecamatan"] ?: "KECAMATAN TAMBAKREJO"
        val desa = config["desa"] ?: "DESA DOLOKGEDE"
        val alamatKantor = config["alamat_kantor"] ?: "Jl. Raya Desa Dolokgede, Tambakrejo, Bojonegoro"
        val kades = config["kades_nama"] ?: "Nunuk Sri Rahayu"

        val tax = TaxCalculator.calculate(header, items)
        val subtotalNego = tax.subtotalDpp
        val ppnNominal = tax.ppnNominal
        val grandTotal = tax.totalNilaiSpk
        val extraTaxFooter = tax.activeExtraTaxLines.map { it.label to num(it.amount) }
        val spkFullTaxFooter = buildList {
            add("Jumlah Sebelum Pajak (DPP)" to num(subtotalNego))
            if (ppnNominal > 0L) add("PPN ${TaxCalculator.formatRate(header.ppnPersen)}" to num(ppnNominal))
            add("TOTAL NILAI SPK (+PPN)" to "Rp ${num(grandTotal)}")
            if (tax.totalPotonganPajak > 0L) {
                addAll(extraTaxFooter)
                add("Total Seluruh Pajak Wajib Setor" to "Rp ${num(tax.totalSemuaPajak)}")
                add("Bersih Diterima Penyedia" to "Rp ${num(tax.bersihDiterimaPenyedia)}")
            }
        }
        val terbilangTotal = Formatters.terbilangRupiah(grandTotal)
        val terbilangHps = Formatters.terbilangRupiah(header.nilaiHps)
        val sortedSurvei = survei.sortedBy { it.peringkat }.take(3)
        val winner = sortedSurvei.firstOrNull()

        val durasi = header.waktuPelaksanaanHari.coerceAtLeast(1)
        val tglSelesaiEfektif = header.tglSelesai.ifBlank {
            Formatters.calculateEndDateIso(header.tglMulai, durasi)
        }
        val tglMintaPenawaran = Formatters.deriveTglPermintaanPenawaran(header.tglSurvei, header.tglPenawaran)
        val jadwalAutoLabel = Formatters.formatJadwalPengadaanFromRange(header.tglMulai, tglSelesaiEfektif)

        val body = StringBuilder()

        fun addKopDesa() {
            body.append(
                kopDesaXml(
                    logo = logoAsset,
                    pemkab = pemkab,
                    kecamatan = kecamatan,
                    desa = desa,
                    alamat = alamatKantor
                )
            )
        }

        fun addKopTpk() {
            body.append(
                kopCenteredXml(
                    line1 = "TIM PELAKSANA KEGIATAN (TPK) PENGADAAN BARANG/JASA",
                    line2 = "$desa $kecamatan",
                    line3 = pemkab
                )
            )
        }

        fun addKopVendor(nama: String, alamat: String, npwp: String = "") {
            body.append(
                kopCenteredXml(
                    line1 = nama.uppercase(),
                    line2 = alamat + if (npwp.isNotBlank() && npwp != "-") " | NPWP: $npwp" else "",
                    line3 = ""
                )
            )
        }

        fun addItemsTable(useNego: Boolean, showJadwal: Boolean = false, showPrice: Boolean = true, extraFooter: List<Pair<String, String>> = emptyList()) {
            val cols: List<Int>
            val headers: List<String>
            when {
                !showPrice && showJadwal -> {
                    cols = listOf(550, 3256, 2000, 850, 1000, 2550)
                    headers = listOf("No", "Uraian Barang/Jasa", "Spesifikasi Teknis", "Vol", "Satuan", "Jadwal Pengadaan")
                }
                else -> {
                    cols = listOf(500, 2956, 1750, 750, 850, 1650, 1750)
                    headers = listOf("No", "Uraian Barang/Jasa", "Spesifikasi", "Vol", "Satuan", "Harga Satuan (Rp)", "Jumlah (Rp)")
                }
            }
            val rows = mutableListOf<List<CellData>>()
            items.forEachIndexed { idx, it ->
                val harga = if (useNego) it.hargaSatuanNego else it.hargaSatuanHps
                val tot = (it.vol * harga).toLong()
                val cells = mutableListOf(
                    CellData("${idx + 1}", align = "center"),
                    CellData(it.namaBarang, align = "left"),
                    CellData(it.spesifikasi, align = "center"),
                    CellData(fmtVol(it.vol), align = "center"),
                    CellData(it.satuan, align = "center")
                )
                if (showPrice) {
                    cells += CellData(num(harga), align = "right")
                    cells += CellData(num(tot), align = "right")
                }
                if (showJadwal) {
                    val jadwalText = it.jadwalPengadaan.ifBlank { jadwalAutoLabel }
                        .let { raw -> if (raw.startsWith("Tahap Pelaksanaan", ignoreCase = true)) jadwalAutoLabel else raw }
                    cells += CellData(jadwalText, align = "center")
                }
                rows += cells
            }
            body.append(dataTableXml(cols, headers, rows, extraFooter))
        }

        fun addTpkSignTable() {
            val cols = listOf(600, 4206, 2600, 2800)
            val rows = evaluasi.mapIndexed { idx, e ->
                listOf(
                    CellData("${idx + 1}", align = "center"),
                    CellData(e.namaTpk, align = "left"),
                    CellData(e.jabatanTpk, align = "center"),
                    CellData(" ", align = "center", minHeight = 520)
                )
            }
            body.append(dataTableXml(cols, listOf("No", "Nama Anggota TPK", "Jabatan", "Tanda Tangan"), rows))
        }

        // ================= 1. SURAT PERMINTAAN PELAKSANAAN =================
        addKopDesa()
        body.append(
            twoColBorderlessXml(
                leftW = 5500, rightW = 4706,
                leftLines = listOf(
                    "Nomor      : ${header.noSuratDasar}",
                    "Lampiran  : 1 (satu) berkas",
                    "Perihal      : Pelaksanaan Paket Pekerjaan/Pengadaan"
                ),
                rightLines = listOf(
                    "Dolokgede, ${Formatters.formatTanggalIndo(header.tglSurat)}",
                    "Kepada Yth.",
                    "Tim Pelaksana Kegiatan (TPK) $desa",
                    "di Dolokgede"
                )
            )
        )
        body.append(p(" ", sizePt = 10, after = 80))
        body.append(
            p(
                "Dalam rangka pelaksanaan kegiatan Desa berdasarkan Peraturan $desa ${header.noPerdesApbdes} tentang Anggaran Pendapatan dan Belanja Desa Tahun Anggaran ${header.tahunAnggaran}, mengacu RAB/DPA pada Bidang ${header.bidang}, Kegiatan ${header.namaKegiatan} (Kode Rek. ${header.kodeRek}, Sumber Dana ${header.sumberDana}), dimohon Saudara dapat melaksanakan proses pengadaan barang/jasa senilai HPS Rp ${num(header.nilaiHps)},00 ($terbilangHps) di lokasi ${header.lokasi}, dengan rencana jangka waktu pelaksanaan selama $durasi (${Formatters.terbilang(durasi.toLong()).trim()}) hari kalender terhitung mulai tanggal ${Formatters.formatTanggalIndo(header.tglMulai)} s.d. ${Formatters.formatTanggalIndo(tglSelesaiEfektif)}.",
                align = "both", after = 120
            )
        )
        body.append(p("Demikian atas kerjasamanya disampaikan terima kasih.", align = "left", after = 180))
        body.append(
            signatureTwoColXml(
                leftTop = "", leftName = "", leftSub = "",
                rightTop = "a.n. Pemerintah $desa\n${header.pkaJabatan} selaku PKA,",
                rightName = header.pka,
                rightSub = ""
            )
        )

        // ================= 2. SURAT TUGAS SURVEI HARGA =================
        body.append(pageBreakXml())
        addKopTpk()
        body.append(p("SURAT TUGAS", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 180))
        body.append(p("Berdasarkan Surat Permintaan Pelaksanaan Paket Nomor ${header.noSuratDasar} tanggal ${Formatters.formatTanggalIndo(header.tglSurat)}, Ketua Tim Pelaksana Kegiatan (TPK) $desa menugaskan kepada:", align = "both", after = 100))
        body.append(metaTableXml(listOf("Nama" to header.ketuaTpk, "Jabatan dalam Tim" to "Ketua TPK $desa", "Kegiatan" to header.namaKegiatan)))
        body.append(p("Untuk melaksanakan:", before = 120, after = 60))
        body.append(p("1. Melakukan kegiatan survei harga kebutuhan barang/jasa untuk kegiatan ${header.namaKegiatan} di minimal 3 (tiga) toko/penyedia pembanding.", align = "both", after = 60))
        body.append(p("2. Membuat Berita Acara Survei Harga lengkap dengan lampiran referensi harga serta melaporkannya kepada TPK $desa.", align = "both", after = 160))
        body.append(p("Demikian Surat Tugas ini dibuat untuk dipergunakan sebagaimana mestinya.", after = 180))
        body.append(
            signatureTwoColXml(
                leftTop = "", leftName = "", leftSub = "",
                rightTop = "Dolokgede, ${Formatters.formatTanggalIndo(header.tglSurvei)}\nKetua TPK $desa,",
                rightName = header.ketuaTpk,
                rightSub = ""
            )
        )

        // ================= 3. BA SURVEI HARGA (3 TOKO) =================
        sortedSurvei.forEachIndexed { idx, toko ->
            body.append(pageBreakXml())
            addKopTpk()
            body.append(p("BERITA ACARA SURVEI HARGA (${idx + 1}/${sortedSurvei.size})", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
            body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 160))
            body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglSurvei)}, kami yang bertanda tangan di bawah ini:", align = "both", after = 80))
            body.append(metaTableXml(listOf(
                "Nama" to header.ketuaTpk,
                "Jabatan" to "Ketua TPK $desa",
                "Nama Toko / Penyedia" to toko.namaToko,
                "Alamat Toko" to toko.alamatToko,
                "Pemberi Referensi" to toko.namaPemberiRef
            )))
            body.append(p("Berdasarkan Surat Tugas Nomor ${header.noSuratDasar} tanggal ${Formatters.formatTanggalIndo(header.tglSurvei)} (tindak lanjut permintaan tanggal ${Formatters.formatTanggalIndo(header.tglSurat)}), telah dilaksanakan survei harga untuk pekerjaan ${header.namaKegiatan} (${header.lokasi}) dengan rincian referensi harga sebagai berikut:", before = 100, after = 80))
            val faktor = if (header.nilaiNegosiasi > 0) toko.totalHarga.toDouble() / header.nilaiNegosiasi.toDouble() else 1.0
            val sCols = listOf(500, 2956, 1750, 750, 850, 1650, 1750)
            val sRows = items.mapIndexed { i, it ->
                val refSat = Math.round(it.hargaSatuanNego * faktor)
                listOf(
                    CellData("${i + 1}", align = "center"),
                    CellData(it.namaBarang, align = "left"),
                    CellData(it.spesifikasi, align = "center"),
                    CellData(fmtVol(it.vol), align = "center"),
                    CellData(it.satuan, align = "center"),
                    CellData(num(refSat), align = "right"),
                    CellData(num((refSat * it.vol).toLong()), align = "right")
                )
            }
            body.append(dataTableXml(sCols, listOf("No", "Nama Barang", "Spesifikasi", "Vol", "Satuan", "Ref. Harga (Rp)", "Jumlah (Rp)"), sRows, listOf("Total Referensi Harga Toko" to "Rp ${num(toko.totalHarga)}")))
            body.append(p("Demikian Berita Acara Survei Harga ini dibuat dengan sesungguhnya.", before = 120, after = 160))
            body.append(
                signatureTwoColXml(
                    leftTop = "Pemberi Referensi Harga,\n${toko.namaToko},",
                    leftName = toko.namaPemberiRef,
                    leftSub = "",
                    rightTop = "Pelaksana Survei Harga,\nKetua TPK $desa,",
                    rightName = header.ketuaTpk,
                    rightSub = ""
                )
            )
        }

        // ================= 4. SURAT PERMINTAAN PENAWARAN =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(
            twoColBorderlessXml(
                leftW = 5500, rightW = 4706,
                leftLines = listOf(
                    "Nomor      : ${header.noSuratDasar}",
                    "Lampiran  : 1 (satu) berkas",
                    "Perihal      : Permintaan Penawaran Harga"
                ),
                rightLines = listOf(
                    "Dolokgede, ${Formatters.formatTanggalIndo(tglMintaPenawaran)}",
                    "Kepada Yth.",
                    "Direktur ${header.penyediaTerpilih}",
                    header.alamatPenyedia
                )
            )
        )
        body.append(p("Dengan ini perusahaan Saudara kami undang untuk mengikuti proses pengadaan material/pekerjaan sebagai berikut:", before = 120, after = 80))
        body.append(metaTableXml(listOf(
            "a. Nama Paket Pekerjaan" to header.namaKegiatan,
            "b. Lokasi" to header.lokasi,
            "c. Nilai Total HPS" to "Rp ${num(header.nilaiHps)},00 ($terbilangHps)",
            "d. Waktu Pelaksanaan" to "$durasi (${Formatters.terbilang(durasi.toLong()).trim()}) hari kalender (${Formatters.formatTanggalIndo(header.tglMulai)} s.d. ${Formatters.formatTanggalIndo(tglSelesaiEfektif)})",
            "e. Sumber Pendanaan" to "APBDes (${header.sumberDana}) TA ${header.tahunAnggaran}",
            "f. Batas Akhir Penawaran" to Formatters.formatTanggalIndo(header.tglPenawaran)
        )))
        body.append(p("LAMPIRAN: RENCANA DAN JADWAL PENGADAAN", bold = true, align = "center", before = 160, after = 80))
        addItemsTable(useNego = false, showJadwal = true, showPrice = false)
        body.append(p(" ", after = 140))
        body.append(
            signatureTwoColXml(
                leftTop = "Mengetahui,\n${header.pkaJabatan} selaku PKA,",
                leftName = header.pka,
                leftSub = "",
                rightTop = "Ketua TPK $desa,",
                rightName = header.ketuaTpk,
                rightSub = ""
            )
        )

        // ================= 5. SURAT PENAWARAN HARGA =================
        body.append(pageBreakXml())
        addKopVendor(header.penyediaTerpilih, header.alamatPenyedia, header.npwpPenyedia)
        body.append(p("SURAT PENAWARAN HARGA", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
        body.append(p("Nomor : ${winner?.noPenawaran?.ifBlank { "11/PH/${header.tahunAnggaran}" } ?: "11/PH/${header.tahunAnggaran}"}", align = "center", sizePt = 10, after = 160))
        body.append(p("Menindaklanjuti Surat Permintaan Penawaran Nomor ${header.noSuratDasar} tanggal ${Formatters.formatTanggalIndo(tglMintaPenawaran)}, bersama ini kami mengajukan penawaran harga untuk pekerjaan ${header.namaKegiatan} sebesar Rp ${num(grandTotal)},00 ($terbilangTotal) sudah termasuk pajak.", align = "both", after = 120))
        addItemsTable(
            useNego = true, showJadwal = false, showPrice = true,
            extraFooter = buildList {
                add("Jumlah Sebelum Pajak (DPP)" to num(subtotalNego))
                if (ppnNominal > 0L) add("PPN (${TaxCalculator.formatRate(header.ppnPersen)})" to num(ppnNominal))
                add("Jumlah Harga Penawaran" to "Rp ${num(grandTotal)}")
                if (tax.totalPotonganPajak > 0L) {
                    addAll(extraTaxFooter)
                    add("Total Seluruh Pajak Wajib Setor" to "Rp ${num(tax.totalSemuaPajak)}")
                    add("Bersih Diterima Penyedia" to "Rp ${num(tax.bersihDiterimaPenyedia)}")
                }
            }
        )
        body.append(p("Terbilang : $terbilangTotal", italic = true, bold = true, before = 80, after = 140))
        body.append(
            signatureTwoColXml(
                leftTop = "", leftName = "", leftSub = "",
                rightTop = "Dolokgede, ${Formatters.formatTanggalIndo(header.tglPenawaran)}\nDirektur/Pimpinan/Pemilik\n${header.penyediaTerpilih},",
                rightName = header.direkturPenyedia,
                rightSub = ""
            )
        )

        // ================= 6. BA EVALUASI DOKUMEN PENAWARAN =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(p("BERITA ACARA EVALUASI DOKUMEN PENAWARAN", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 140))
        body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglEvaluasi)}, TPK $desa telah melakukan evaluasi administrasi, teknis, dan harga untuk kegiatan ${header.namaKegiatan} dengan hasil sebagai berikut:", align = "both", after = 100))
        val eCols = listOf(500, 2606, 850, 850, 850, 1750, 900, 1900)
        val eRows = sortedSurvei.mapIndexed { i, s ->
            listOf(
                CellData("${i + 1}", align = "center"),
                CellData(s.namaToko, align = "left"),
                CellData(s.statusAdmin, align = "center"),
                CellData(s.statusTeknis, align = "center"),
                CellData(s.statusHarga, align = "center"),
                CellData(num(s.totalHarga), align = "right"),
                CellData("${s.peringkat}", align = "center"),
                CellData(s.keterangan, align = "left")
            )
        }
        body.append(dataTableXml(eCols, listOf("No", "Nama Penyedia", "Admin", "Teknis", "Harga", "Penawaran (Rp)", "Rank", "Keterangan"), eRows))
        body.append(p("Keterangan: V = Memenuhi Syarat, X = Tidak Memenuhi Syarat.", italic = true, sizePt = 9, before = 60, after = 140))
        body.append(p("TIM PELAKSANA KEGIATAN (TPK) $desa:", bold = true, after = 60))
        addTpkSignTable()

        // ================= 7. BA HASIL NEGOSIASI =================
        body.append(pageBreakXml())
        addKopTpk()
        body.append(p("BERITA ACARA HASIL NEGOSIASI TEKNIS DAN HARGA", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 140))
        body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglNegosiasi)}, telah dilaksanakan negosiasi teknis dan biaya antara TPK $desa dengan ${header.penyediaTerpilih} untuk pekerjaan ${header.namaKegiatan}. Disepakati nilai akhir sebesar Rp ${num(grandTotal)},00 ($terbilangTotal) termasuk PPN.", align = "both", after = 120))
        addItemsTable(
            useNego = true,
            extraFooter = buildList {
                add("Total Kesepakatan (+PPN)" to "Rp ${num(grandTotal)}")
                if (tax.totalPotonganPajak > 0L) {
                    addAll(extraTaxFooter)
                    add("Bersih Diterima Penyedia" to "Rp ${num(tax.bersihDiterimaPenyedia)}")
                }
            }
        )
        body.append(p(" ", after = 120))
        body.append(
            signatureTwoColXml(
                leftTop = "Penyedia Barang/Jasa\n${header.penyediaTerpilih},",
                leftName = header.direkturPenyedia,
                leftSub = "",
                rightTop = "Ketua TPK $desa,",
                rightName = header.ketuaTpk,
                rightSub = ""
            )
        )

        // ================= 8. BA PENETAPAN CALON PENYEDIA =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(p("BERITA ACARA PENETAPAN CALON PENYEDIA", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 140))
        body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglNegosiasi)}, berdasarkan Berita Acara Hasil Negosiasi Teknis dan Harga Nomor ${header.noSuratDasar} tanggal ${Formatters.formatTanggalIndo(header.tglNegosiasi)}, TPK $desa menetapkan calon penyedia barang/jasa untuk pekerjaan ${header.namaKegiatan}:", align = "both", after = 100))
        body.append(metaTableXml(listOf(
            "1. Nama Perusahaan" to header.penyediaTerpilih,
            "2. Alamat" to header.alamatPenyedia,
            "3. NPWP" to header.npwpPenyedia,
            "4. Harga Perkiraan Sendiri" to "Rp ${num(header.nilaiHps)},00",
            "5. Harga Negosiasi Final" to "Rp ${num(grandTotal)},00 ($terbilangTotal)",
            "6. Waktu Pelaksanaan" to "$durasi (${Formatters.terbilang(durasi.toLong()).trim()}) hari kalender (${Formatters.formatTanggalIndo(header.tglMulai)} s.d. ${Formatters.formatTanggalIndo(tglSelesaiEfektif)})"
        )))
        body.append(p("TIM PELAKSANA KEGIATAN (TPK) $desa:", bold = true, before = 160, after = 60))
        addTpkSignTable()

        // ================= 9. SURAT PERINTAH KERJA (SPK) =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(
            dataTableXml(
                colWidths = listOf(5600, 4606),
                headers = emptyList(),
                rows = listOf(
                    listOf(
                        CellData("SURAT PERINTAH KERJA (SPK)", align = "center", bold = true, shading = "E8EFE9"),
                        CellData("$desa $kecamatan\nNomor SPK : ${header.noSuratDasar}\nTanggal : ${Formatters.formatTanggalIndo(header.tglSpk)}", align = "left", bold = false, shading = "E8EFE9")
                    ),
                    listOf(
                        CellData("Paket Pekerjaan: ${header.namaKegiatan}\nLokasi: ${header.lokasi}\nSumber Dana: APBDes (${header.sumberDana}) TA ${header.tahunAnggaran}\nKode Rekening: ${header.kodeRek}", align = "left"),
                        CellData("Waktu Pelaksanaan: $durasi (${Formatters.terbilang(durasi.toLong()).trim()}) hari kalender\nMulai: ${Formatters.formatTanggalIndo(header.tglMulai)}\nSelesai: ${Formatters.formatTanggalIndo(tglSelesaiEfektif)}\nNilai SPK: Rp ${num(grandTotal)},00", align = "left", bold = true)
                    )
                )
            )
        )
        body.append(p(" ", sizePt = 6, after = 60))
        addItemsTable(
            useNego = true,
            extraFooter = spkFullTaxFooter
        )
        body.append(p("Terbilang : $terbilangTotal", italic = true, bold = true, before = 60, after = 80))
        body.append(
            boxedParagraphXml(
                "INSTRUKSI KEPADA PENYEDIA: Penagihan hanya dapat dilakukan setelah penyelesaian pekerjaan yang diperintahkan dalam SPK ini dan dibuktikan dengan Berita Acara Serah Terima. Jika pekerjaan tidak dapat diselesaikan dalam jangka waktu pelaksanaan ($durasi hari kalender, berakhir tanggal ${Formatters.formatTanggalIndo(tglSelesaiEfektif)}) karena kesalahan atau kelalaian Penyedia, maka Penyedia berkewajiban membayar denda keterlambatan sebesar 1/1000 (satu per seribu) dari nilai SPK sebelum PPN setiap hari kalender keterlambatan."
            )
        )
        body.append(p(" ", after = 80))
        body.append(
            signatureTwoColXml(
                leftTop = "Untuk dan atas nama Penyedia\n${header.penyediaTerpilih},",
                leftName = header.direkturPenyedia,
                leftSub = "",
                rightTop = "Untuk dan atas nama Pemerintah $desa\n${header.pkaJabatan} selaku PKA,",
                rightName = header.pka,
                rightSub = ""
            )
        )
        body.append(p("Mengetahui,\nKepala $desa selaku PKPKD,", align = "center", before = 140, after = 560))
        body.append(p(kades.uppercase(), bold = true, underline = true, align = "center", after = 40))

        // ================= 10. SURAT PENYERAHAN HASIL PEKERJAAN =================
        body.append(pageBreakXml())
        addKopVendor(header.penyediaTerpilih, header.alamatPenyedia)
        body.append(
            twoColBorderlessXml(
                leftW = 5500, rightW = 4706,
                leftLines = listOf(
                    "Nomor    : ${header.noSuratDasar.replace("DD", "SRH")}",
                    "Perihal    : Penyerahan Hasil Pekerjaan 100%"
                ),
                rightLines = listOf(
                    "Dolokgede, ${Formatters.formatTanggalIndo(header.tglSerahTerima)}",
                    "Kepada Yth.",
                    "Ketua TPK $desa",
                    "di Dolokgede"
                )
            )
        )
        body.append(p("Berdasarkan SPK Nomor ${header.noSuratDasar} tanggal ${Formatters.formatTanggalIndo(header.tglSpk)}, bersama ini kami sampaikan bahwa pekerjaan/pengadaan untuk kegiatan ${header.namaKegiatan} telah selesai 100% dan kami serahkan dalam kondisi baik/sesuai spesifikasi.", before = 120, after = 100))
        addItemsTable(useNego = true, extraFooter = listOf("Total (Termasuk PPN)" to "Rp ${num(grandTotal)}"))
        body.append(p(" ", after = 120))
        body.append(
            signatureTwoColXml(
                leftTop = "", leftName = "", leftSub = "",
                rightTop = "Direktur/Pimpinan/Pemilik\n${header.penyediaTerpilih},",
                rightName = header.direkturPenyedia,
                rightSub = ""
            )
        )

        // ================= 11. BA PENERIMAAN BARANG =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(p("BERITA ACARA PENERIMAAN BARANG", bold = true, underline = true, align = "center", sizePt = 12, after = 40))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 140))
        body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglSerahTerima)}, ${header.pka} selaku PKA telah menerima barang hasil pengadaan kegiatan ${header.namaKegiatan} dari ${header.penyediaTerpilih} dalam keadaan baik dan lengkap sesuai SPK.", align = "both", after = 100))
        val rCols = listOf(550, 3956, 2200, 1000, 1100, 1400)
        val rRows = items.mapIndexed { i, it ->
            listOf(
                CellData("${i + 1}", align = "center"),
                CellData(it.namaBarang, align = "left"),
                CellData(it.spesifikasi, align = "center"),
                CellData(fmtVol(it.vol), align = "center"),
                CellData(it.satuan, align = "center"),
                CellData("Sesuai", align = "center")
            )
        }
        body.append(dataTableXml(rCols, listOf("No", "Nama Barang", "Spesifikasi", "Vol", "Satuan", "Keterangan"), rRows))
        body.append(p(" ", after = 140))
        body.append(
            signatureTwoColXml(
                leftTop = "Yang Menyerahkan,\n${header.penyediaTerpilih},",
                leftName = header.direkturPenyedia,
                leftSub = "",
                rightTop = "Yang Menerima,\n${header.pkaJabatan} selaku PKA,",
                rightName = header.pka,
                rightSub = ""
            )
        )

        // ================= 12. BAST TPK KE PKA =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(p("BERITA ACARA SERAH TERIMA HASIL PEKERJAAN", bold = true, underline = true, align = "center", sizePt = 12, after = 20))
        body.append(p("(TIM PELAKSANA KEGIATAN KE PKA)", bold = true, align = "center", sizePt = 10, after = 20))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 140))
        body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglSerahTerima)}, kami yang bertanda tangan di bawah ini:", after = 80))
        body.append(metaTableXml(listOf(
            "PIHAK PERTAMA" to "${header.ketuaTpk} (Ketua TPK $desa)",
            "PIHAK KEDUA" to "${header.pka} (${header.pkaJabatan} selaku PKA $desa)"
        )))
        body.append(p("Berdasarkan: (1) Surat Penawaran tanggal ${Formatters.formatTanggalIndo(header.tglPenawaran)}; (2) SPK Nomor ${header.noSuratDasar} tanggal ${Formatters.formatTanggalIndo(header.tglSpk)}; (3) BA Penerimaan Barang tanggal ${Formatters.formatTanggalIndo(header.tglSerahTerima)}.", align = "both", before = 80, after = 60))
        body.append(p("Pasal 1: PIHAK PERTAMA menyerahkan kepada PIHAK KEDUA hasil pekerjaan ${header.namaKegiatan} yang telah selesai 100% dalam keadaan baik senilai Rp ${num(grandTotal)},00 ($terbilangTotal).", align = "both", before = 60, after = 80))
        body.append(p("Pasal 2: Sejak tanggal penyerahan ini, tanggung jawab penggunaan beralih kepada PIHAK KEDUA.", align = "both", after = 160))
        body.append(
            signatureTwoColXml(
                leftTop = "PIHAK KEDUA,\nPKA $desa,",
                leftName = header.pka,
                leftSub = "",
                rightTop = "PIHAK PERTAMA,\nKetua TPK $desa,",
                rightName = header.ketuaTpk,
                rightSub = ""
            )
        )

        // ================= 13. BAST PKA KE KEPALA DESA / PKPKD =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(p("BERITA ACARA SERAH TERIMA HASIL PEKERJAAN", bold = true, underline = true, align = "center", sizePt = 12, after = 20))
        body.append(p("(PKA KE KEPALA DESA / PKPKD)", bold = true, align = "center", sizePt = 10, after = 20))
        body.append(p("Nomor : ${header.noSuratDasar}", align = "center", sizePt = 10, after = 140))
        body.append(p("Pada hari ini ${Formatters.formatHariTanggalTerbilang(header.tglSerahTerima)}, kami yang bertanda tangan di bawah ini:", after = 80))
        body.append(metaTableXml(listOf(
            "PIHAK PERTAMA" to "${header.pka} (${header.pkaJabatan} selaku PKA)",
            "PIHAK KEDUA" to "${kades.uppercase()} (Kepala $desa selaku PKPKD)"
        )))
        body.append(p("Dengan ini kedua belah pihak sepakat melaksanakan serah terima hasil pekerjaan ${header.namaKegiatan} (${header.lokasi}) Tahun Anggaran ${header.tahunAnggaran} senilai Rp ${num(grandTotal)},00 ($terbilangTotal) dalam keadaan baik dan lengkap 100%.", align = "both", before = 100, after = 180))
        body.append(
            signatureTwoColXml(
                leftTop = "PIHAK KEDUA,\nKepala $desa selaku PKPKD,",
                leftName = kades.uppercase(),
                leftSub = "",
                rightTop = "PIHAK PERTAMA,\nPKA $desa,",
                rightName = header.pka,
                rightSub = ""
            )
        )

        // ================= 14. LAMPIRAN DOKUMENTASI FOTO =================
        body.append(pageBreakXml())
        addKopDesa()
        body.append(p("LAMPIRAN DOKUMENTASI FOTO KEGIATAN", bold = true, underline = true, align = "center", sizePt = 12, after = 20))
        body.append(p("${header.namaKegiatan} — ${header.lokasi}", align = "center", sizePt = 10, after = 160))
        val katOrder = listOf(
            "Material" to "FOTO MATERIAL",
            "Progres_0" to "FOTO PROGRES 0%",
            "Progres_50" to "FOTO PROGRES 50%",
            "Progres_100" to "FOTO PROGRES 100%"
        )
        katOrder.forEach { (kat, label) ->
            body.append(p(label, bold = true, align = "center", sizePt = 10, before = 120, after = 60))
            val list = fotos.filter { it.kategori.equals(kat, true) }
            if (list.isEmpty()) {
                body.append(boxedParagraphXml("(Belum ada foto $label yang diunggah)"))
            } else {
                list.forEach { f ->
                    val asset = fotoAssets[f.idFoto]
                    if (asset != null) {
                        body.append(imageParagraphXml(asset, "center"))
                    }
                    body.append(p(f.keterangan, italic = true, align = "center", sizePt = 9, after = 100))
                }
            }
        }

        return buildDocxZip(body.toString(), media)
    }

    fun generateRpdDocx(
        context: Context,
        config: Map<String, String>,
        sumberDana: String,
        tahun: Int,
        rabList: List<MasterRabEntity>,
        pencairanList: List<PencairanRpdEntity>,
        tanggalSurat: String = Formatters.todayIso()
    ): ByteArray {
        val media = mutableListOf<MediaAsset>()
        val logoAsset = loadLogoAsset(context, "rIdLogo")
        if (logoAsset != null) media += logoAsset

        val pemkab = config["pemkab"] ?: "PEMERINTAH KABUPATEN BOJONEGORO"
        val kecamatan = config["kecamatan"] ?: "KECAMATAN TAMBAKREJO"
        val desa = config["desa"] ?: "DESA DOLOKGEDE"
        val kades = config["kades_nama"] ?: "Nunuk Sri Rahayu"
        val bendahara = config["bendahara_nama"] ?: "Sugiyanto"
        val camat = config["camat_nama"] ?: "Kasmari, S.STP"
        val camatPangkat = config["camat_pangkat"] ?: "Pembina Tingkat I"
        val camatNip = config["camat_nip"] ?: "19781120 199912 1 001"
        val tempat = config["tempat_ttd"] ?: "Penari"

        val filteredRab = rabList.filter { it.sumberDana.equals(sumberDana, true) && it.tahunAnggaran == tahun }
        val filteredPencairan = pencairanList.filter {
            it.sumberDana.equals(sumberDana, true) && it.tahunAnggaran == tahun && it.statusVerifikasi != "Ditolak"
        }

        val cols = listOf(1150, 3206, 1150, 1150, 1150, 1200, 1200)
        val headers = listOf("KODE REK", "URAIAN", "PAGU", "Cair s/d Lalu", "Permintaan Skrg", "Jml s/d Saat Ini", "SISA DANA")
        val rows = mutableListOf<List<CellData>>()

        var grandPagu = 0L; var grandLalu = 0L; var grandReq = 0L
        val byBidang = filteredRab.groupBy { Formatters.bidangLabelFromKodeKeg(it.kodeKeg) }.toSortedMap(compareBy { it.first })

        byBidang.forEach { (bidang, bItems) ->
            val subGroups = bItems.groupBy { Formatters.subBidangLabelFromKodeKeg(it.kodeKeg) }.toSortedMap(compareBy { it.first })
            var bPagu = 0L; var bLalu = 0L; var bReq = 0L
            val subRows = mutableListOf<List<CellData>>()

            subGroups.forEach { (sub, sItems) ->
                var sPagu = 0L; var sLalu = 0L; var sReq = 0L
                val leafRows = mutableListOf<List<CellData>>()
                sItems.forEach { rab ->
                    val match = filteredPencairan.filter {
                        it.kodeKeg.trim().equals(rab.kodeKeg.trim(), true) &&
                            it.kodeRek.trim().equals(rab.kodeRek.trim(), true) &&
                            it.uraian.trim().equals(rab.uraianItem.trim(), true)
                    }
                    val lalu = match.filter { it.statusVerifikasi == "Cair" }.sumOf { it.permintaanSekarang }
                    val req = match.filter { it.statusVerifikasi in listOf("Draft", "Diajukan", "Disetujui") }.sumOf { it.permintaanSekarang }
                    sPagu += rab.jumlahPagu; sLalu += lalu; sReq += req
                    leafRows += listOf(
                        CellData(rab.kodeRek, align = "left"),
                        CellData(rab.uraianItem, align = "left"),
                        CellData(num(rab.jumlahPagu), align = "right"),
                        CellData(num(lalu), align = "right"),
                        CellData(num(req), align = "right"),
                        CellData(num(lalu + req), align = "right"),
                        CellData(num(rab.jumlahPagu - lalu - req), align = "right")
                    )
                }
                bPagu += sPagu; bLalu += sLalu; bReq += sReq
                subRows += listOf(
                    CellData(sub.first, align = "left", bold = true, shading = "F4F7F4"),
                    CellData(sub.second, align = "left", bold = true, shading = "F4F7F4"),
                    CellData(num(sPagu), align = "right", bold = true, shading = "F4F7F4"),
                    CellData(num(sLalu), align = "right", bold = true, shading = "F4F7F4"),
                    CellData(num(sReq), align = "right", bold = true, shading = "F4F7F4"),
                    CellData(num(sLalu + sReq), align = "right", bold = true, shading = "F4F7F4"),
                    CellData(num(sPagu - sLalu - sReq), align = "right", bold = true, shading = "F4F7F4")
                )
                subRows += leafRows
            }
            grandPagu += bPagu; grandLalu += bLalu; grandReq += bReq
            rows += listOf(
                CellData(bidang.first, align = "left", bold = true, shading = "E8EFE9"),
                CellData(bidang.second, align = "left", bold = true, shading = "E8EFE9"),
                CellData(num(bPagu), align = "right", bold = true, shading = "E8EFE9"),
                CellData(num(bLalu), align = "right", bold = true, shading = "E8EFE9"),
                CellData(num(bReq), align = "right", bold = true, shading = "E8EFE9"),
                CellData(num(bLalu + bReq), align = "right", bold = true, shading = "E8EFE9"),
                CellData(num(bPagu - bLalu - bReq), align = "right", bold = true, shading = "E8EFE9")
            )
            rows += subRows
        }

        rows += listOf(
            CellData("", align = "center", bold = true, shading = "DCE6DD"),
            CellData("JUMLAH BELANJA", align = "center", bold = true, shading = "DCE6DD"),
            CellData(num(grandPagu), align = "right", bold = true, shading = "DCE6DD"),
            CellData(num(grandLalu), align = "right", bold = true, shading = "DCE6DD"),
            CellData(num(grandReq), align = "right", bold = true, shading = "DCE6DD"),
            CellData(num(grandLalu + grandReq), align = "right", bold = true, shading = "DCE6DD"),
            CellData(num(grandPagu - grandLalu - grandReq), align = "right", bold = true, shading = "DCE6DD")
        )

        val body = StringBuilder()
        body.append(kopDesaXml(logoAsset, pemkab, kecamatan, desa, ""))
        body.append(p("RENCANA PENGGUNAAN DANA ${Formatters.sumberDanaFullName(sumberDana)}", bold = true, align = "center", sizePt = 11, after = 20))
        body.append(p("PEMERINTAH $desa $kecamatan KABUPATEN BOJONEGORO", bold = true, align = "center", sizePt = 10, after = 20))
        body.append(p("TAHUN ANGGARAN $tahun", bold = true, align = "center", sizePt = 10, after = 120))
        body.append(p("Pagu : Rp ${num(grandPagu)},00", bold = true, sizePt = 9.5, after = 80))
        body.append(dataTableXml(cols, headers, rows, fontSizePt = 7.5))
        body.append(p(" ", after = 160))
        body.append(
            signatureTwoColXml(
                leftTop = "Kepala $desa",
                leftName = kades.uppercase(),
                leftSub = "",
                rightTop = "$tempat, ${Formatters.formatTanggalIndo(tanggalSurat)}\nBendahara $desa",
                rightName = bendahara.uppercase(),
                rightSub = ""
            )
        )
        body.append(p("Mengetahui\nCAMAT TAMBAKREJO", bold = true, align = "center", before = 180, after = 560))
        body.append(p(camat.uppercase(), bold = true, underline = true, align = "center", after = 20))
        body.append(p(camatPangkat, align = "center", sizePt = 9.5, after = 10))
        body.append(p("NIP. $camatNip", align = "center", sizePt = 9.5, after = 40))

        return buildDocxZip(body.toString(), media)
    }

    // ==================== OOXML BUILDER HELPERS ====================

    private data class CellData(
        val text: String,
        val align: String = "left",
        val bold: Boolean = false,
        val shading: String? = null,
        val minHeight: Int = 0
    )

    private fun p(
        text: String,
        bold: Boolean = false,
        italic: Boolean = false,
        underline: Boolean = false,
        align: String = "left",
        sizePt: Number = 10.5,
        before: Int = 0,
        after: Int = 40
    ): String {
        val sz = (sizePt.toDouble() * 2).toInt()
        val lines = text.split("\n")
        val rXml = lines.joinToString("<w:br/>") { esc(it) }
        return """<w:p>
          <w:pPr><w:spacing w:before="$before" w:after="$after" w:line="260" w:lineRule="auto"/><w:jc w:val="$align"/></w:pPr>
          <w:r><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:cs="Times New Roman"/>
            ${if (bold) "<w:b/>" else ""}${if (italic) "<w:i/>" else ""}${if (underline) "<w:u w:val=\"single\"/>" else ""}
            <w:sz w:val="$sz"/><w:szCs w:val="$sz"/></w:rPr>
            <w:t xml:space="preserve">$rXml</w:t>
          </w:r>
        </w:p>"""
    }

    private fun pageBreakXml(): String =
        """<w:p><w:r><w:br w:type="page"/></w:r></w:p>"""

    private fun boxedParagraphXml(text: String): String = """
      <w:tbl>
        <w:tblPr>
          <w:tblW w:w="$CONTENT_W" w:type="dxa"/>
          <w:tblBorders>
            <w:top w:val="single" w:sz="6" w:space="0" w:color="000000"/>
            <w:left w:val="single" w:sz="6" w:space="0" w:color="000000"/>
            <w:bottom w:val="single" w:sz="6" w:space="0" w:color="000000"/>
            <w:right w:val="single" w:sz="6" w:space="0" w:color="000000"/>
          </w:tblBorders>
          <w:tblLayout w:type="fixed"/>
          <w:tblCellMar><w:top w:w="100" w:type="dxa"/><w:left w:w="120" w:type="dxa"/><w:bottom w:w="100" w:type="dxa"/><w:right w:w="120" w:type="dxa"/></w:tblCellMar>
        </w:tblPr>
        <w:tblGrid><w:gridCol w:w="$CONTENT_W"/></w:tblGrid>
        <w:tr><w:tc><w:tcPr><w:tcW w:w="$CONTENT_W" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="F9FBF9"/></w:tcPr>
          ${p(text, sizePt = 9.5, align = "both", after = 0)}
        </w:tc></w:tr>
      </w:tbl>
    """

    private fun kopDesaXml(logo: MediaAsset?, pemkab: String, kecamatan: String, desa: String, alamat: String): String {
        val logoCol = 1400
        val textCol = CONTENT_W - logoCol
        val imgXml = if (logo != null) imageParagraphXml(logo, "center") else p("", after = 0)
        return """
        <w:tbl>
          <w:tblPr>
            <w:tblW w:w="$CONTENT_W" w:type="dxa"/>
            <w:tblBorders>
              <w:top w:val="none"/><w:left w:val="none"/><w:right w:val="none"/>
              <w:bottom w:val="double" w:sz="12" w:space="0" w:color="000000"/>
              <w:insideH w:val="none"/><w:insideV w:val="none"/>
            </w:tblBorders>
            <w:tblLayout w:type="fixed"/>
            <w:tblCellMar><w:top w:w="20" w:type="dxa"/><w:left w:w="40" w:type="dxa"/><w:bottom w:w="100" w:type="dxa"/><w:right w:w="40" w:type="dxa"/></w:tblCellMar>
          </w:tblPr>
          <w:tblGrid><w:gridCol w:w="$logoCol"/><w:gridCol w:w="$textCol"/></w:tblGrid>
          <w:tr>
            <w:tc><w:tcPr><w:tcW w:w="$logoCol" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>$imgXml</w:tc>
            <w:tc><w:tcPr><w:tcW w:w="$textCol" w:type="dxa"/><w:vAlign w:val="center"/></w:tcPr>
              ${p(pemkab, bold = true, align = "center", sizePt = 11.5, after = 10)}
              ${p(kecamatan, bold = true, align = "center", sizePt = 11.5, after = 10)}
              ${p(desa, bold = true, align = "center", sizePt = 14.0, after = 10)}
              ${if (alamat.isNotBlank()) p(alamat, italic = true, align = "center", sizePt = 9.0, after = 0) else ""}
            </w:tc>
          </w:tr>
        </w:tbl>
        ${p(" ", sizePt = 6, after = 100)}
        """
    }

    private fun kopCenteredXml(line1: String, line2: String, line3: String): String = """
      <w:tbl>
        <w:tblPr>
          <w:tblW w:w="$CONTENT_W" w:type="dxa"/>
          <w:tblBorders>
            <w:top w:val="none"/><w:left w:val="none"/><w:right w:val="none"/>
            <w:bottom w:val="single" w:sz="12" w:space="0" w:color="000000"/>
            <w:insideH w:val="none"/><w:insideV w:val="none"/>
          </w:tblBorders>
          <w:tblLayout w:type="fixed"/>
          <w:tblCellMar><w:bottom w:w="90" w:type="dxa"/></w:tblCellMar>
        </w:tblPr>
        <w:tblGrid><w:gridCol w:w="$CONTENT_W"/></w:tblGrid>
        <w:tr><w:tc><w:tcPr><w:tcW w:w="$CONTENT_W" w:type="dxa"/></w:tcPr>
          ${p(line1, bold = true, align = "center", sizePt = 11.5, after = 15)}
          ${if (line2.isNotBlank()) p(line2, bold = line3.isNotBlank(), italic = line3.isBlank(), align = "center", sizePt = if (line3.isNotBlank()) 11.0 else 9.0, after = 15) else ""}
          ${if (line3.isNotBlank()) p(line3, bold = true, align = "center", sizePt = 11.0, after = 0) else ""}
        </w:tc></w:tr>
      </w:tbl>
      ${p(" ", sizePt = 6, after = 100)}
    """

    private fun metaTableXml(pairs: List<Pair<String, String>>): String {
        val labelW = 3100
        val valW = CONTENT_W - labelW
        val rows = pairs.joinToString("") { (k, v) ->
            """<w:tr>
              <w:tc><w:tcPr><w:tcW w:w="$labelW" w:type="dxa"/></w:tcPr>${p(k, sizePt = 10.0, after = 30)}</w:tc>
              <w:tc><w:tcPr><w:tcW w:w="$valW" w:type="dxa"/></w:tcPr>${p(": $v", sizePt = 10.0, after = 30)}</w:tc>
            </w:tr>"""
        }
        return """<w:tbl>
          <w:tblPr><w:tblW w:w="$CONTENT_W" w:type="dxa"/>
            <w:tblBorders><w:top w:val="none"/><w:left w:val="none"/><w:bottom w:val="none"/><w:right w:val="none"/><w:insideH w:val="none"/><w:insideV w:val="none"/></w:tblBorders>
            <w:tblLayout w:type="fixed"/>
          </w:tblPr>
          <w:tblGrid><w:gridCol w:w="$labelW"/><w:gridCol w:w="$valW"/></w:tblGrid>
          $rows
        </w:tbl>"""
    }

    private fun twoColBorderlessXml(leftW: Int, rightW: Int, leftLines: List<String>, rightLines: List<String>): String = """
      <w:tbl>
        <w:tblPr><w:tblW w:w="$CONTENT_W" w:type="dxa"/>
          <w:tblBorders><w:top w:val="none"/><w:left w:val="none"/><w:bottom w:val="none"/><w:right w:val="none"/><w:insideH w:val="none"/><w:insideV w:val="none"/></w:tblBorders>
          <w:tblLayout w:type="fixed"/>
        </w:tblPr>
        <w:tblGrid><w:gridCol w:w="$leftW"/><w:gridCol w:w="$rightW"/></w:tblGrid>
        <w:tr>
          <w:tc><w:tcPr><w:tcW w:w="$leftW" w:type="dxa"/></w:tcPr>${leftLines.joinToString("") { p(it, sizePt = 10.0, after = 20) }}</w:tc>
          <w:tc><w:tcPr><w:tcW w:w="$rightW" w:type="dxa"/></w:tcPr>${rightLines.joinToString("") { p(it, sizePt = 10.0, after = 20) }}</w:tc>
        </w:tr>
      </w:tbl>
    """

    private fun signatureTwoColXml(
        leftTop: String, leftName: String, leftSub: String,
        rightTop: String, rightName: String, rightSub: String
    ): String {
        val half = CONTENT_W / 2
        return """<w:tbl>
          <w:tblPr><w:tblW w:w="$CONTENT_W" w:type="dxa"/>
            <w:tblBorders><w:top w:val="none"/><w:left w:val="none"/><w:bottom w:val="none"/><w:right w:val="none"/><w:insideH w:val="none"/><w:insideV w:val="none"/></w:tblBorders>
            <w:tblLayout w:type="fixed"/>
          </w:tblPr>
          <w:tblGrid><w:gridCol w:w="$half"/><w:gridCol w:w="$half"/></w:tblGrid>
          <w:tr>
            <w:tc><w:tcPr><w:tcW w:w="$half" w:type="dxa"/></w:tcPr>
              ${if (leftTop.isNotBlank()) p(leftTop, align = "center", sizePt = 10.0, after = 680) else p(" ", after = 680)}
              ${if (leftName.isNotBlank()) p(leftName, bold = true, underline = true, align = "center", sizePt = 10.0, after = 10) else ""}
              ${if (leftSub.isNotBlank()) p(leftSub, align = "center", sizePt = 9.0, after = 0) else ""}
            </w:tc>
            <w:tc><w:tcPr><w:tcW w:w="$half" w:type="dxa"/></w:tcPr>
              ${if (rightTop.isNotBlank()) p(rightTop, align = "center", sizePt = 10.0, after = 680) else p(" ", after = 680)}
              ${if (rightName.isNotBlank()) p(rightName, bold = true, underline = true, align = "center", sizePt = 10.0, after = 10) else ""}
              ${if (rightSub.isNotBlank()) p(rightSub, align = "center", sizePt = 9.0, after = 0) else ""}
            </w:tc>
          </w:tr>
        </w:tbl>"""
    }

    private fun dataTableXml(
        colWidths: List<Int>,
        headers: List<String>,
        rows: List<List<CellData>>,
        extraFooter: List<Pair<String, String>> = emptyList(),
        fontSizePt: Double = 8.8
    ): String {
        val gridCols = colWidths.joinToString("") { """<w:gridCol w:w="$it"/>""" }
        val hdrRow = if (headers.isNotEmpty()) {
            """<w:tr><w:trPr><w:tblHeader/><w:cantSplit/></w:trPr>${
                headers.mapIndexed { i, h ->
                    val w = colWidths[i]
                    """<w:tc><w:tcPr><w:tcW w:w="$w" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="E8EFE9"/><w:vAlign w:val="center"/></w:tcPr>
                      ${p(h, bold = true, align = "center", sizePt = fontSizePt, after = 10)}
                    </w:tc>"""
                }.joinToString("")
            }</w:tr>"""
        } else ""

        val dataRows = rows.joinToString("") { cells ->
            val maxH = cells.maxOfOrNull { it.minHeight } ?: 0
            val trPr = if (maxH > 0) """<w:trPr><w:cantSplit/><w:trHeight w:val="$maxH" w:hRule="atLeast"/></w:trPr>""" else "<w:trPr><w:cantSplit/></w:trPr>"
            """<w:tr>$trPr${
                cells.mapIndexed { i, c ->
                    val w = colWidths.getOrElse(i) { 1000 }
                    val shd = if (c.shading != null) """<w:shd w:val="clear" w:color="auto" w:fill="${c.shading}"/>""" else ""
                    """<w:tc><w:tcPr><w:tcW w:w="$w" w:type="dxa"/>$shd<w:vAlign w:val="top"/></w:tcPr>
                      ${p(c.text, bold = c.bold, align = c.align, sizePt = fontSizePt, after = 10)}
                    </w:tc>"""
                }.joinToString("")
            }</w:tr>"""
        }

        val spanLeft = colWidths.dropLast(1).sum()
        val lastW = colWidths.last()
        val footRows = extraFooter.joinToString("") { (label, valText) ->
            """<w:tr><w:trPr><w:cantSplit/></w:trPr>
              <w:tc><w:tcPr><w:tcW w:w="$spanLeft" w:type="dxa"/><w:gridSpan w:val="${colWidths.size - 1}"/><w:shd w:val="clear" w:color="auto" w:fill="F1F5F2"/></w:tcPr>
                ${p(label, bold = true, align = "right", sizePt = fontSizePt, after = 10)}
              </w:tc>
              <w:tc><w:tcPr><w:tcW w:w="$lastW" w:type="dxa"/><w:shd w:val="clear" w:color="auto" w:fill="F1F5F2"/></w:tcPr>
                ${p(valText, bold = true, align = "right", sizePt = fontSizePt, after = 10)}
              </w:tc>
            </w:tr>"""
        }

        return """<w:tbl>
          <w:tblPr>
            <w:tblW w:w="$CONTENT_W" w:type="dxa"/>
            <w:tblBorders>
              <w:top w:val="single" w:sz="4" w:space="0" w:color="000000"/>
              <w:left w:val="single" w:sz="4" w:space="0" w:color="000000"/>
              <w:bottom w:val="single" w:sz="4" w:space="0" w:color="000000"/>
              <w:right w:val="single" w:sz="4" w:space="0" w:color="000000"/>
              <w:insideH w:val="single" w:sz="4" w:space="0" w:color="000000"/>
              <w:insideV w:val="single" w:sz="4" w:space="0" w:color="000000"/>
            </w:tblBorders>
            <w:tblLayout w:type="fixed"/>
            <w:tblCellMar><w:top w:w="50" w:type="dxa"/><w:left w:w="70" w:type="dxa"/><w:bottom w:w="50" w:type="dxa"/><w:right w:w="70" w:type="dxa"/></w:tblCellMar>
          </w:tblPr>
          <w:tblGrid>$gridCols</w:tblGrid>
          $hdrRow$dataRows$footRows
        </w:tbl>"""
    }

    private fun imageParagraphXml(asset: MediaAsset, align: String): String {
        val docPrId = (asset.relId.hashCode() and 0x7FFF) + 1
        return """<w:p>
          <w:pPr><w:spacing w:before="40" w:after="40"/><w:jc w:val="$align"/></w:pPr>
          <w:r><w:drawing>
            <wp:inline distT="0" distB="0" distL="0" distR="0"
              xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing">
              <wp:extent cx="${asset.widthEmu}" cy="${asset.heightEmu}"/>
              <wp:effectExtent l="0" t="0" r="0" b="0"/>
              <wp:docPr id="$docPrId" name="${asset.fileName}"/>
              <wp:cNvGraphicFramePr/>
              <a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">
                <a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">
                  <pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">
                    <pic:nvPicPr><pic:cNvPr id="$docPrId" name="${asset.fileName}"/><pic:cNvPicPr/></pic:nvPicPr>
                    <pic:blipFill>
                      <a:blip r:embed="${asset.relId}" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"/>
                      <a:stretch><a:fillRect/></a:stretch>
                    </pic:blipFill>
                    <pic:spPr>
                      <a:xfrm><a:off x="0" y="0"/><a:ext cx="${asset.widthEmu}" cy="${asset.heightEmu}"/></a:xfrm>
                      <a:prstGeom prst="rect"><a:avLst/></a:prstGeom>
                    </pic:spPr>
                  </pic:pic>
                </a:graphicData>
              </a:graphic>
            </wp:inline>
          </w:drawing></w:r>
        </w:p>"""
    }

    private fun buildDocxZip(bodyXml: String, media: List<MediaAsset>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zos ->
            fun putText(path: String, content: String) {
                zos.putNextEntry(ZipEntry(path))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            // [Content_Types].xml
            val hasPng = media.any { it.contentType == "image/png" }
            val hasJpg = media.any { it.contentType == "image/jpeg" }
            putText(
                "[Content_Types].xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
                  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
                  <Default Extension="xml" ContentType="application/xml"/>
                  ${if (hasPng) """<Default Extension="png" ContentType="image/png"/>""" else ""}
                  ${if (hasJpg) """<Default Extension="jpg" ContentType="image/jpeg"/>""" else ""}
                  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
                  <Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
                </Types>""".trimIndent()
            )

            // _rels/.rels
            putText(
                "_rels/.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
                </Relationships>""".trimIndent()
            )

            // word/_rels/document.xml.rels
            val mediaRels = media.joinToString("\n") { m ->
                """<Relationship Id="${m.relId}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/${m.fileName}"/>"""
            }
            putText(
                "word/_rels/document.xml.rels",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rIdStyles" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
                  $mediaRels
                </Relationships>""".trimIndent()
            )

            // word/styles.xml
            putText(
                "word/styles.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
                  <w:docDefaults>
                    <w:rPrDefault><w:rPr>
                      <w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman" w:cs="Times New Roman"/>
                      <w:sz w:val="21"/><w:szCs w:val="21"/>
                    </w:rPr></w:rPrDefault>
                  </w:docDefaults>
                </w:styles>""".trimIndent()
            )

            // word/document.xml
            putText(
                "word/document.xml",
                """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"
                            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <w:body>
                    $bodyXml
                    <w:sectPr>
                      <w:pgSz w:w="$PAGE_W" w:h="$PAGE_H"/>
                      <w:pgMar w:top="$MARGIN" w:right="$MARGIN" w:bottom="$MARGIN" w:left="$MARGIN" w:header="400" w:footer="400" w:gutter="0"/>
                    </w:sectPr>
                  </w:body>
                </w:document>""".trimIndent()
            )

            // word/media/*
            media.forEach { m ->
                zos.putNextEntry(ZipEntry("word/media/${m.fileName}"))
                zos.write(m.bytes)
                zos.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun loadLogoAsset(context: Context, relId: String): MediaAsset? {
        return try {
            val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.logo_bojonegoro) ?: return null
            val targetH = 190
            val targetW = ((bmp.width.toFloat() / bmp.height.toFloat()) * targetH).toInt().coerceAtLeast(100)
            val scaled = Bitmap.createScaledBitmap(bmp, targetW, targetH, true)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.PNG, 95, baos)
            val emuPerCm = 360_000L
            val hEmu = (2.15 * emuPerCm).toLong()
            val wEmu = ((scaled.width.toDouble() / scaled.height.toDouble()) * hEmu).toLong()
            MediaAsset(relId, "logo_bojonegoro.png", "image/png", baos.toByteArray(), wEmu, hEmu)
        } catch (_: Exception) {
            null
        }
    }

    private fun loadPhotoAsset(path: String, relId: String, fileName: String): MediaAsset? {
        return try {
            val file = File(path)
            if (!file.exists()) return null
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            val bmp = BitmapFactory.decodeFile(path, opts) ?: return null
            val maxW = 900
            val scale = minOf(1f, maxW.toFloat() / bmp.width.toFloat())
            val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true) else bmp
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, baos)
            val emuPerCm = 360_000L
            val wEmu = (11.5 * emuPerCm).toLong()
            val hEmu = ((scaled.height.toDouble() / scaled.width.toDouble()) * wEmu).toLong()
                .coerceAtMost((6.8 * emuPerCm).toLong())
            MediaAsset(relId, fileName, "image/jpeg", baos.toByteArray(), wEmu, hEmu)
        } catch (_: Exception) {
            null
        }
    }

    private fun num(v: Long): String = Formatters.formatRupiah(v, false)
    private fun fmtVol(v: Double): String = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")
}
