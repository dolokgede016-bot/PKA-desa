package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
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

/**
 * Generates publication-ready, exact A4 printable HTML for:
 * 1) RPD Document (matching uploaded a2.pdf layout verbatim)
 * 2) Complete 14-Document SPJ Procurement Bundle (matching uploaded a3.pdf layout verbatim)
 * 3) Excel/CSV Spreadsheet exports
 */
object DocumentGenerators {

    fun loadBojonegoroLogoBase64(context: Context): String {
        return try {
            val bmp = BitmapFactory.decodeResource(context.resources, R.drawable.logo_bojonegoro)
            val scaled = Bitmap.createScaledBitmap(bmp, 160, 195, true)
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            ""
        }
    }

    private fun imageFileToBase64(path: String): String {
        return try {
            val file = File(path)
            if (!file.exists()) return ""
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            val bmp = BitmapFactory.decodeFile(path, opts) ?: return ""
            val out = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 78, out)
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: Exception) {
            ""
        }
    }

    fun generateRpdHtml(
        context: Context,
        config: Map<String, String>,
        sumberDana: String,
        tahun: Int,
        rabList: List<MasterRabEntity>,
        pencairanList: List<PencairanRpdEntity>,
        tanggalSurat: String = Formatters.todayIso()
    ): String {
        val logoB64 = loadBojonegoroLogoBase64(context)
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

        // Build hierarchical grouping: Bidang -> Sub Bidang -> Item
        data class RpdRow(val kodeRek: String, val uraian: String, val pagu: Long, val cairLalu: Long, val permintaan: Long)
        val groupedByBidang = filteredRab.groupBy { Formatters.bidangLabelFromKodeKeg(it.kodeKeg) }
            .toSortedMap(compareBy { it.first })

        var grandPagu = 0L
        var grandLalu = 0L
        var grandReq = 0L
        val tableBody = StringBuilder()

        groupedByBidang.forEach { (bidangPair, itemsInBidang) ->
            val subGroups = itemsInBidang.groupBy { Formatters.subBidangLabelFromKodeKeg(it.kodeKeg) }
                .toSortedMap(compareBy { it.first })

            var bPagu = 0L; var bLalu = 0L; var bReq = 0L
            val subBuilder = StringBuilder()

            subGroups.forEach { (subPair, subItems) ->
                val rows = subItems.map { rab ->
                    val matching = filteredPencairan.filter {
                        it.kodeKeg.trim().equals(rab.kodeKeg.trim(), true) &&
                            it.kodeRek.trim().equals(rab.kodeRek.trim(), true) &&
                            it.uraian.trim().equals(rab.uraianItem.trim(), true)
                    }
                    val lalu = matching.filter { it.statusVerifikasi == "Cair" }.sumOf { it.permintaanSekarang }
                    val req = matching.filter { it.statusVerifikasi in listOf("Draft", "Diajukan", "Disetujui") }.sumOf { it.permintaanSekarang }
                    RpdRow(rab.kodeRek, rab.uraianItem, rab.jumlahPagu, lalu, req)
                }
                val sPagu = rows.sumOf { it.pagu }
                val sLalu = rows.sumOf { it.cairLalu }
                val sReq = rows.sumOf { it.permintaan }
                bPagu += sPagu; bLalu += sLalu; bReq += sReq

                subBuilder.append(
                    """<tr class="sub-row">
                        <td class="bold">${esc(subPair.first)}</td>
                        <td class="bold">${esc(subPair.second)}</td>
                        <td class="num bold">${num(sPagu)}</td>
                        <td class="num bold">${num(sLalu)}</td>
                        <td class="num bold">${num(sReq)}</td>
                        <td class="num bold">${num(sLalu + sReq)}</td>
                        <td class="num bold">${num(sPagu - sLalu - sReq)}</td>
                    </tr>"""
                )
                rows.forEach { r ->
                    val sd = r.cairLalu + r.permintaan
                    val sisa = r.pagu - sd
                    subBuilder.append(
                        """<tr>
                            <td>${esc(r.kodeRek)}</td>
                            <td>${esc(r.uraian)}</td>
                            <td class="num">${num(r.pagu)}</td>
                            <td class="num">${num(r.cairLalu)}</td>
                            <td class="num">${num(r.permintaan)}</td>
                            <td class="num">${num(sd)}</td>
                            <td class="num">${num(sisa)}</td>
                        </tr>"""
                    )
                }
            }
            grandPagu += bPagu; grandLalu += bLalu; grandReq += bReq
            tableBody.append(
                """<tr class="bidang-row">
                    <td class="bold">${esc(bidangPair.first)}</td>
                    <td class="bold">${esc(bidangPair.second)}</td>
                    <td class="num bold">${num(bPagu)}</td>
                    <td class="num bold">${num(bLalu)}</td>
                    <td class="num bold">${num(bReq)}</td>
                    <td class="num bold">${num(bLalu + bReq)}</td>
                    <td class="num bold">${num(bPagu - bLalu - bReq)}</td>
                </tr>"""
            )
            tableBody.append(subBuilder)
        }

        val grandSd = grandLalu + grandReq
        val grandSisa = grandPagu - grandSd

        return """
        <!DOCTYPE html>
        <html lang="id">
        <head>
        <meta charset="utf-8"/>
        <style>
          @page { size: A4 portrait; margin: 12mm; }
          body { font-family: 'Times New Roman', Georgia, serif; font-size: 9.5pt; color: #111; margin: 0; padding: 12px; }
          .kop-tbl { width: 100%; border-collapse: collapse; border-bottom: 3px double #111; margin-bottom: 10px; }
          .kop-tbl td { border: none; padding: 2px 4px 8px; vertical-align: middle; }
          .kop-logo { width: 58px; height: auto; display: block; margin: 0 auto; }
          .kop-title { font-weight: bold; font-size: 11pt; line-height: 1.3; margin: 0; text-align: center; }
          .doc-title { text-align: center; font-weight: bold; font-size: 10.5pt; margin: 8px 0 4px; text-transform: uppercase; }
          .pagu-tbl { width: 100%; border-collapse: collapse; margin: 6px 0; font-weight: bold; font-size: 9.5pt; }
          .pagu-tbl td { border: none; padding: 2px 0; }
          table.data { width: 100%; border-collapse: collapse; font-size: 8.5pt; }
          table.data th, table.data td { border: 1px solid #222; padding: 4px 5px; vertical-align: top; }
          table.data th { background: #e8efe9; text-align: center; font-weight: bold; }
          .bidang-row td { background: #eef3ef; }
          .sub-row td { background: #f8faf8; }
          .num { text-align: right; white-space: nowrap; font-variant-numeric: tabular-nums; }
          .bold { font-weight: bold; }
          .total-row td { background: #dfe8e1; font-weight: bold; font-size: 9pt; }
          .sign-grid { width: 100%; border: none; margin-top: 24px; border-collapse: collapse; }
          .sign-grid td { border: none; text-align: center; width: 50%; vertical-align: top; padding: 4px; font-size: 9.5pt; }
          .sign-space { height: 56px; }
          .camat-box { text-align: center; margin-top: 18px; font-size: 9.5pt; }
        </style>
        </head>
        <body>
          <table class="kop-tbl">
            <tr>
              <td style="width:70px;">${if (logoB64.isNotEmpty()) """<img class="kop-logo" src="data:image/png;base64,$logoB64"/>""" else ""}</td>
              <td>
                <div class="kop-title">$pemkab</div>
                <div class="kop-title">$kecamatan</div>
                <div class="kop-title" style="font-size:12.5pt;">$desa</div>
              </td>
            </tr>
          </table>
          <div class="doc-title">
            RENCANA PENGGUNAAN DANA ${esc(Formatters.sumberDanaFullName(sumberDana))}<br/>
            PEMERINTAH $desa $kecamatan<br/>
            KABUPATEN BOJONEGORO<br/>
            TAHUN ANGGARAN $tahun
          </div>
          <table class="pagu-tbl">
            <tr>
              <td style="text-align:left;">Pagu &nbsp;&nbsp; Rp ${Formatters.formatRupiah(grandPagu, false)},00</td>
              <td style="text-align:right;">Sumber Dana: ${esc(sumberDana)}</td>
            </tr>
          </table>
          <table class="data">
            <thead>
              <tr>
                <th style="width:12%;">KODE REKENING</th>
                <th style="width:32%;">URAIAN</th>
                <th style="width:11%;">PAGU</th>
                <th style="width:11%;">Pencairan s/d yang lalu</th>
                <th style="width:11%;">Permintaan Sekarang</th>
                <th style="width:11%;">Jumlah Sampai Saat Ini</th>
                <th style="width:12%;">SISA DANA</th>
              </tr>
            </thead>
            <tbody>
              $tableBody
              <tr class="total-row">
                <td colspan="2" style="text-align:center;">JUMLAH BELANJA</td>
                <td class="num">${num(grandPagu)}</td>
                <td class="num">${num(grandLalu)}</td>
                <td class="num">${num(grandReq)}</td>
                <td class="num">${num(grandSd)}</td>
                <td class="num">${num(grandSisa)}</td>
              </tr>
            </tbody>
          </table>

          <table class="sign-grid">
            <tr>
              <td>
                Kepala $desa
                <div class="sign-space"></div>
                <div style="font-weight:bold;text-decoration:underline;">${esc(kades.uppercase())}</div>
              </td>
              <td>
                ${esc(tempat)}, ${esc(Formatters.formatTanggalIndo(tanggalSurat))}<br/>
                Bendahara $desa
                <div class="sign-space"></div>
                <div style="font-weight:bold;text-decoration:underline;">${esc(bendahara.uppercase())}</div>
              </td>
            </tr>
          </table>

          <div class="camat-box">
            Mengetahui<br/>
            <strong>CAMAT TAMBAKREJO</strong>
            <div class="sign-space"></div>
            <div style="font-weight:bold;text-decoration:underline;">${esc(camat.uppercase())}</div>
            <div>${esc(camatPangkat)}</div>
            <div>NIP. ${esc(camatNip)}</div>
          </div>
        </body>
        </html>
        """.trimIndent()
    }

    /**
     * Generates the COMPLETE 14-Document SPJ Procurement Bundle matching uploaded a3.pdf
     */
    fun generateSpj14DocsHtml(
        context: Context,
        config: Map<String, String>,
        header: SpjHeaderEntity,
        items: List<SpjItemEntity>,
        survei: List<SpjSurveiHargaEntity>,
        evaluasi: List<SpjEvaluasiTpkEntity>,
        fotos: List<SpjFotoProgresEntity>
    ): String {
        val logoB64 = loadBojonegoroLogoBase64(context)
        val pemkab = config["pemkab"] ?: "PEMERINTAH KABUPATEN BOJONEGORO"
        val kecamatan = config["kecamatan"] ?: "KECAMATAN TAMBAKREJO"
        val desa = config["desa"] ?: "DESA DOLOKGEDE"
        val alamatKantor = config["alamat_kantor"] ?: "Jl. Raya Desa Dolokgede, Tambakrejo, Bojonegoro"
        val kades = config["kades_nama"] ?: "Nunuk Sri Rahayu"

        val tax = TaxCalculator.calculate(header, items)
        val subtotalNego = tax.subtotalDpp
        val ppnNominal = tax.ppnNominal
        val grandTotal = tax.totalNilaiSpk
        val extraTaxHtmlRows = tax.activeExtraTaxLines.joinToString("\n") { line ->
            """<tr class="bold"><td colspan="6" class="r">${esc(line.label)}</td><td class="r">${num(line.amount)}</td></tr>"""
        }
        val extraTaxSummaryRows = if (tax.totalPotonganPajak > 0L) {
            """$extraTaxHtmlRows
               <tr class="bold"><td colspan="6" class="r">Total Seluruh Pajak Wajib Setor</td><td class="r">Rp ${num(tax.totalSemuaPajak)}</td></tr>
               <tr class="bold" style="background:#f4f7f4;"><td colspan="6" class="r">Bersih Diterima Penyedia</td><td class="r">Rp ${num(tax.bersihDiterimaPenyedia)}</td></tr>"""
        } else ""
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

        fun kopDesa(): String = """
          <table class="kop-tbl">
            <tr>
              <td style="width:74px;">${if (logoB64.isNotEmpty()) """<img class="logo" src="data:image/png;base64,$logoB64"/>""" else ""}</td>
              <td style="text-align:center;">
                <div class="k1">$pemkab</div>
                <div class="k1">$kecamatan</div>
                <div class="k2">$desa</div>
                <div class="k3">${esc(alamatKantor)}</div>
              </td>
            </tr>
          </table>
        """

        fun kopTpk(): String = """
          <div class="kop-tpk">
            <div class="k1" style="font-size:10.5pt;">TIM PELAKSANA KEGIATAN (TPK) PENGADAAN BARANG/JASA</div>
            <div class="k1">$desa $kecamatan</div>
            <div class="k1">$pemkab</div>
          </div>
        """

        fun itemRows(useNego: Boolean, showJadwal: Boolean = false, showPrice: Boolean = true): String {
            return items.mapIndexed { idx, it ->
                val harga = if (useNego) it.hargaSatuanNego else it.hargaSatuanHps
                val tot = (it.vol * harga).toLong()
                buildString {
                    append("<tr><td class='c'>${idx + 1}</td>")
                    append("<td>${esc(it.namaBarang)}</td>")
                    append("<td class='c'>${esc(it.spesifikasi)}</td>")
                    append("<td class='c'>${formatVol(it.vol)}</td>")
                    append("<td class='c'>${esc(it.satuan)}</td>")
                    if (showPrice) {
                        append("<td class='r'>${num(harga)}</td>")
                        append("<td class='r'>${num(tot)}</td>")
                    }
                    if (showJadwal) {
                        val jadwalText = it.jadwalPengadaan.ifBlank { jadwalAutoLabel }
                            .let { raw -> if (raw.startsWith("Tahap Pelaksanaan", ignoreCase = true)) jadwalAutoLabel else raw }
                        append("<td class='c'>${esc(jadwalText)}</td>")
                    }
                    append("</tr>")
                }
            }.joinToString("\n")
        }

        val tpkSignTable = """
          <table class="tbl" style="margin-top:14px;">
            <thead><tr><th style="width:6%;">No</th><th>Nama</th><th>Jabatan dalam Tim</th><th style="width:28%;">Tanda Tangan</th></tr></thead>
            <tbody>
              ${evaluasi.mapIndexed { idx, e ->
                "<tr><td class='c'>${idx + 1}</td><td>${esc(e.namaTpk)}</td><td class='c'>${esc(e.jabatanTpk)}</td><td style='height:28px;'></td></tr>"
              }.joinToString("\n")}
            </tbody>
          </table>
        """

        val surveiSections = sortedSurvei.mapIndexed { idx, toko ->
            val faktor = if (header.nilaiNegosiasi > 0) toko.totalHarga.toDouble() / header.nilaiNegosiasi.toDouble() else 1.0
            """
            <div class="page-break">
              ${kopTpk()}
              <div class="judul">BERITA ACARA SURVEI HARGA (${idx + 1}/3)</div>
              <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
              <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglSurvei))}, kami yang bertanda tangan di bawah ini:</p>
              <table class="meta">
                <tr><td style="width:28%;">Nama</td><td>: ${esc(header.ketuaTpk)}</td></tr>
                <tr><td>Jabatan</td><td>: Ketua TPK $desa</td></tr>
              </table>
              <p>Telah melaksanakan survei harga untuk pekerjaan <strong>${esc(header.namaKegiatan)}</strong> (${esc(header.lokasi)}) pada:</p>
              <table class="meta">
                <tr><td style="width:28%;">Nama Toko / Penyedia</td><td>: <strong>${esc(toko.namaToko)}</strong></td></tr>
                <tr><td>Alamat</td><td>: ${esc(toko.alamatToko)}</td></tr>
                <tr><td>Pemberi Referensi</td><td>: ${esc(toko.namaPemberiRef)}</td></tr>
              </table>
              <table class="tbl" style="margin-top:10px;">
                <thead><tr><th>No</th><th>Nama Barang</th><th>Spesifikasi Teknis</th><th>Vol</th><th>Satuan</th><th>Referensi Harga (Rp)</th><th>Jumlah (Rp)</th></tr></thead>
                <tbody>
                  ${items.mapIndexed { i, it ->
                    val refSat = Math.round(it.hargaSatuanNego * faktor)
                    "<tr><td class='c'>${i + 1}</td><td>${esc(it.namaBarang)}</td><td class='c'>${esc(it.spesifikasi)}</td><td class='c'>${formatVol(it.vol)}</td><td class='c'>${esc(it.satuan)}</td><td class='r'>${num(refSat)}</td><td class='r'>${num((refSat * it.vol).toLong())}</td></tr>"
                  }.joinToString("\n")}
                  <tr class="bold"><td colspan="6" class="r">Total Referensi Harga Toko</td><td class="r">${num(toko.totalHarga)}</td></tr>
                </tbody>
              </table>
              <table class="sig"><tr>
                <td>Pemberi Referensi Harga,<div class="sp"></div><u><strong>${esc(toko.namaPemberiRef)}</strong></u><br/>${esc(toko.namaToko)}</td>
                <td>Pelaksana Survei Harga,<div class="sp"></div><u><strong>${esc(header.ketuaTpk)}</strong></u><br/>Ketua TPK</td>
              </tr></table>
            </div>
            """
        }.joinToString("\n")

        val fotoSections = listOf("Material" to "FOTO MATERIAL", "Progres_0" to "FOTO PROGRES 0%", "Progres_50" to "FOTO PROGRES 50%", "Progres_100" to "FOTO PROGRES 100%")
            .joinToString("\n") { (kat, label) ->
                val list = fotos.filter { it.kategori.equals(kat, true) }
                if (list.isEmpty()) """<div class="foto-card"><div class="foto-label">$label</div><div class="foto-empty">Belum ada foto diunggah</div></div>"""
                else list.joinToString("\n") { f ->
                    val b64 = imageFileToBase64(f.localPath)
                    """<div class="foto-card"><div class="foto-label">$label</div>
                    ${if (b64.isNotEmpty()) """<img src="data:image/jpeg;base64,$b64" style="max-width:100%;max-height:220px;border:1px solid #999;"/>""" else """<div class="foto-empty">${esc(f.driveFileUrl.ifBlank { f.localPath })}</div>"""}
                    <div style="font-size:8.5pt;margin-top:4px;">${esc(f.keterangan)}</div></div>"""
                }
            }

        return """
        <!DOCTYPE html>
        <html lang="id">
        <head>
        <meta charset="utf-8"/>
        <style>
          @page { size: A4 portrait; margin: 15mm; }
          body { font-family: 'Times New Roman', Georgia, serif; font-size: 10.5pt; line-height: 1.45; color: #111; margin: 0; padding: 10px; }
          .page-break { page-break-before: always; padding-top: 6px; }
          .kop-tbl { width: 100%; border-collapse: collapse; border-bottom: 3px double #111; margin-bottom: 14px; }
          .kop-tbl td { border: none; padding: 2px 4px 8px; vertical-align: middle; }
          .kop-tbl .logo { width: 62px; display: block; margin: 0 auto; }
          .kop-tpk { text-align: center; border-bottom: 2px solid #111; padding-bottom: 6px; margin-bottom: 12px; }
          .k1 { font-weight: bold; font-size: 11.5pt; }
          .k2 { font-weight: bold; font-size: 14pt; }
          .k3 { font-size: 9pt; font-style: italic; }
          .judul { text-align: center; font-weight: bold; font-size: 12pt; text-decoration: underline; margin: 8px 0 2px; }
          .subjudul { text-align: center; font-size: 10pt; margin-bottom: 12px; }
          .meta { width: 100%; border-collapse: collapse; margin: 6px 0; }
          .meta td { border: none; padding: 2px 4px; vertical-align: top; }
          .tbl { width: 100%; border-collapse: collapse; font-size: 9.2pt; margin-top: 8px; }
          .tbl th, .tbl td { border: 1px solid #222; padding: 4px 5px; }
          .tbl th { background: #e8efe9; text-align: center; }
          .c { text-align: center; } .r { text-align: right; white-space: nowrap; }
          .bold { font-weight: bold; }
          .sig { width: 100%; border-collapse: collapse; margin-top: 22px; }
          .sig td { border: none; width: 50%; text-align: center; vertical-align: top; padding: 6px; }
          .sp { height: 58px; }
          .box-instruksi { border: 1px solid #222; padding: 8px; font-size: 9.5pt; margin-top: 10px; background: #fafbfa; }
          .foto-card { border: 1px solid #aaa; padding: 8px; margin-bottom: 10px; text-align: center; }
          .foto-label { font-weight: bold; margin-bottom: 6px; font-size: 10pt; }
          .foto-empty { color: #666; font-style: italic; padding: 22px 0; }
        </style>
        </head>
        <body>

        <!-- 1. SURAT PERMINTAAN PELAKSANAAN PAKET PEKERJAAN -->
        <div>
          ${kopDesa()}
          <table class="meta"><tr>
            <td style="width:55%;">
              Nomor &nbsp;&nbsp;&nbsp;&nbsp;: ${esc(header.noSuratDasar)}<br/>
              Lampiran : 1 (satu) berkas<br/>
              Perihal &nbsp;&nbsp;&nbsp;: <u>Pelaksanaan Paket Pekerjaan/Pengadaan</u>
            </td>
            <td>
              Dolokgede, ${esc(Formatters.formatTanggalIndo(header.tglSurat))}<br/>
              Kepada Yth.<br/>
              <strong>Tim Pelaksana Kegiatan (TPK) $desa</strong><br/>
              di <u>Dolokgede</u>
            </td>
          </tr></table>
          <p style="text-align:justify;">Dalam rangka pelaksanaan kegiatan Desa berdasarkan Peraturan $desa ${esc(header.noPerdesApbdes)} tentang APBDes Tahun Anggaran ${header.tahunAnggaran}, mengacu RAB/DPA pada Bidang <strong>${esc(header.bidang)}</strong>, Kegiatan <strong>${esc(header.namaKegiatan)}</strong> (Kode Rek. ${esc(header.kodeRek)}, Sumber Dana ${esc(header.sumberDana)}), dimohon Saudara melaksanakan proses pengadaan barang/jasa senilai HPS <strong>Rp ${num(header.nilaiHps)},00</strong> (<em>${esc(terbilangHps)}</em>) di lokasi ${esc(header.lokasi)}.</p>
          <p>Demikian atas kerjasamanya disampaikan terima kasih.</p>
          <table class="sig"><tr><td></td><td>a.n. Pemerintah $desa<br/>${esc(header.pkaJabatan)} selaku PKA,<div class="sp"></div><u><strong>${esc(header.pka)}</strong></u></td></tr></table>
        </div>

        <!-- 2. SURAT TUGAS SURVEI HARGA -->
        <div class="page-break">
          ${kopTpk()}
          <div class="judul">SURAT TUGAS</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Yang bertanda tangan di bawah ini Ketua Tim Pelaksana Kegiatan (TPK) Pengadaan Barang/Jasa $desa menugaskan kepada:</p>
          <table class="meta">
            <tr><td style="width:30%;">Nama</td><td>: <strong>${esc(header.ketuaTpk)}</strong></td></tr>
            <tr><td>Jabatan dalam Tim</td><td>: Ketua TPK $desa</td></tr>
          </table>
          <p>Untuk melaksanakan:</p>
          <ol>
            <li>Survei harga kebutuhan barang/jasa untuk kegiatan <strong>${esc(header.namaKegiatan)}</strong> di minimal 3 (tiga) toko/penyedia pembanding.</li>
            <li>Membuat Berita Acara Survei Harga lengkap dengan lampiran referensi harga.</li>
          </ol>
          <table class="sig"><tr><td></td><td>Dolokgede, ${esc(Formatters.formatTanggalIndo(header.tglSurvei))}<br/>Ketua TPK $desa,<div class="sp"></div><u><strong>${esc(header.ketuaTpk)}</strong></u></td></tr></table>
        </div>

        <!-- 3. BERITA ACARA SURVEI HARGA & LAMPIRAN (3 TOKO) -->
        $surveiSections

        <!-- 4. SURAT PERMINTAAN PENAWARAN & RENCANA JADWAL -->
        <div class="page-break">
          ${kopDesa()}
          <table class="meta"><tr>
            <td style="width:55%;">
              Nomor &nbsp;&nbsp;: ${esc(header.noSuratDasar)}<br/>
              Lamp. &nbsp;&nbsp;: 1 (satu) Berkas<br/>
              Perihal : <u>Permintaan Penawaran</u>
            </td>
            <td>
              Dolokgede, ${esc(Formatters.formatTanggalIndo(tglMintaPenawaran))}<br/>
              Kepada Yth.<br/>
              <strong>Direktur ${esc(header.penyediaTerpilih)}</strong><br/>
              ${esc(header.alamatPenyedia)}
            </td>
          </tr></table>
          <p>Dengan ini perusahaan Saudara kami undang mengikuti proses pengadaan material untuk:</p>
          <table class="meta">
            <tr><td style="width:32%;">a. Nama Paket Pekerjaan</td><td>: ${esc(header.namaKegiatan)}</td></tr>
            <tr><td>b. Nilai Total HPS</td><td>: Rp ${num(header.nilaiHps)},00 (<em>${esc(terbilangHps)}</em>)</td></tr>
            <tr><td>c. Waktu Pelaksanaan</td><td>: $durasi (${esc(Formatters.terbilang(durasi.toLong()).trim())}) hari kalender (${esc(Formatters.formatTanggalIndo(header.tglMulai))} s.d. ${esc(Formatters.formatTanggalIndo(tglSelesaiEfektif))})</td></tr>
            <tr><td>d. Sumber Pendanaan</td><td>: APBDes (${esc(header.sumberDana)}) TA ${header.tahunAnggaran}</td></tr>
            <tr><td>e. Batas Akhir Penawaran</td><td>: ${esc(Formatters.formatTanggalIndo(header.tglPenawaran))}</td></tr>
          </table>
          <div style="font-weight:bold;text-align:center;margin-top:12px;">LAMPIRAN: RENCANA DAN JADWAL PENGADAAN</div>
          <table class="tbl">
            <thead><tr><th>No</th><th>Uraian</th><th>Spesifikasi Teknis</th><th>Vol</th><th>Satuan</th><th>Jadwal Pengadaan</th></tr></thead>
            <tbody>${itemRows(false, showJadwal = true, showPrice = false)}</tbody>
          </table>
          <table class="sig"><tr>
            <td>Mengetahui,<br/>${esc(header.pkaJabatan)} selaku PKA,<div class="sp"></div><u><strong>${esc(header.pka)}</strong></u></td>
            <td>Ketua TPK $desa,<div class="sp"></div><u><strong>${esc(header.ketuaTpk)}</strong></u></td>
          </tr></table>
        </div>

        <!-- 5. SURAT PENAWARAN HARGA & DAFTAR KUANTITAS/HARGA -->
        <div class="page-break">
          <div class="kop-tpk">
            <div class="k2">${esc(header.penyediaTerpilih.uppercase())}</div>
            <div class="k3">${esc(header.alamatPenyedia)} | NPWP: ${esc(header.npwpPenyedia)}</div>
          </div>
          <div class="judul">SURAT PENAWARAN HARGA</div>
          <div class="subjudul">Nomor : ${esc(winner?.noPenawaran?.ifBlank { "11/PH/${header.tahunAnggaran}" } ?: "11/PH/${header.tahunAnggaran}")}</div>
          <p>Menindaklanjuti Surat Permintaan Penawaran Nomor ${esc(header.noSuratDasar)} tanggal ${esc(Formatters.formatTanggalIndo(tglMintaPenawaran))}, dengan ini kami mengajukan penawaran harga untuk pekerjaan <strong>${esc(header.namaKegiatan)}</strong> sebesar <strong>Rp ${num(grandTotal)},00</strong> (<em>${esc(terbilangTotal)}</em>) termasuk pajak.</p>
          <table class="tbl">
            <thead><tr><th>No</th><th>Uraian Barang/Pekerjaan</th><th>Spesifikasi</th><th>Vol</th><th>Satuan</th><th>Harga Satuan (Rp)</th><th>Total Harga (Rp)</th></tr></thead>
            <tbody>
              ${itemRows(useNego = true)}
              <tr class="bold"><td colspan="6" class="r">Jumlah Sebelum Pajak (DPP)</td><td class="r">${num(subtotalNego)}</td></tr>
              ${if (ppnNominal > 0L) """<tr class="bold"><td colspan="6" class="r">PPN (${esc(TaxCalculator.formatRate(header.ppnPersen))})</td><td class="r">${num(ppnNominal)}</td></tr>""" else ""}
              <tr class="bold" style="background:#e8efe9;"><td colspan="6" class="r">Jumlah Harga Penawaran</td><td class="r">Rp ${num(grandTotal)}</td></tr>
              $extraTaxSummaryRows
              <tr><td colspan="7"><em>Terbilang : ${esc(terbilangTotal)}</em></td></tr>
            </tbody>
          </table>
          <table class="sig"><tr><td></td><td>Dolokgede, ${esc(Formatters.formatTanggalIndo(header.tglPenawaran))}<br/>Direktur/Pimpinan/Pemilik<br/>${esc(header.penyediaTerpilih)},<div class="sp"></div><u><strong>${esc(header.direkturPenyedia)}</strong></u></td></tr></table>
        </div>

        <!-- 6. BERITA ACARA EVALUASI DOKUMEN PENAWARAN -->
        <div class="page-break">
          ${kopDesa()}
          <div class="judul">BERITA ACARA EVALUASI DOKUMEN PENAWARAN</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglEvaluasi))}, TPK $desa telah melakukan evaluasi administrasi, teknis, dan harga untuk kegiatan <strong>${esc(header.namaKegiatan)}</strong> dengan hasil checklist sebagai berikut:</p>
          <table class="tbl">
            <thead><tr><th>No</th><th>Nama Penyedia</th><th>Admin</th><th>Teknis</th><th>Harga</th><th>Total Penawaran (Rp)</th><th>Peringkat</th><th>Keterangan</th></tr></thead>
            <tbody>
              ${sortedSurvei.mapIndexed { idx, s ->
                "<tr><td class='c'>${idx + 1}</td><td>${esc(s.namaToko)}</td><td class='c'>${esc(s.statusAdmin)}</td><td class='c'>${esc(s.statusTeknis)}</td><td class='c'>${esc(s.statusHarga)}</td><td class='r'>${num(s.totalHarga)}</td><td class='c'>${s.peringkat}</td><td>${esc(s.keterangan)}</td></tr>"
              }.joinToString("\n")}
            </tbody>
          </table>
          <p style="font-size:8.5pt;"><em>Keterangan: V = Memenuhi Syarat, X = Tidak Memenuhi Syarat.</em></p>
          $tpkSignTable
        </div>

        <!-- 7. BERITA ACARA HASIL NEGOSIASI TEKNIS DAN HARGA -->
        <div class="page-break">
          ${kopTpk()}
          <div class="judul">BERITA ACARA HASIL NEGOSIASI TEKNIS DAN HARGA</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglNegosiasi))}, telah dilaksanakan negosiasi teknis dan biaya antara TPK $desa dengan <strong>${esc(header.penyediaTerpilih)}</strong> untuk pekerjaan <strong>${esc(header.namaKegiatan)}</strong>. Disepakati nilai akhir sebesar <strong>Rp ${num(grandTotal)},00</strong> (<em>${esc(terbilangTotal)}</em>) termasuk PPN.</p>
          <table class="tbl">
            <thead><tr><th>No</th><th>Uraian</th><th>Spesifikasi</th><th>Vol</th><th>Satuan</th><th>Harga Nego (Rp)</th><th>Jumlah (Rp)</th></tr></thead>
            <tbody>
              ${itemRows(useNego = true)}
              <tr class="bold"><td colspan="6" class="r">Total Kesepakatan (Termasuk PPN)</td><td class="r">Rp ${num(grandTotal)}</td></tr>
              $extraTaxSummaryRows
            </tbody>
          </table>
          <table class="sig"><tr>
            <td>Penyedia Barang/Jasa<br/>${esc(header.penyediaTerpilih)},<div class="sp"></div><u><strong>${esc(header.direkturPenyedia)}</strong></u></td>
            <td>Ketua TPK $desa,<div class="sp"></div><u><strong>${esc(header.ketuaTpk)}</strong></u></td>
          </tr></table>
        </div>

        <!-- 8. BERITA ACARA PENETAPAN CALON PENYEDIA -->
        <div class="page-break">
          ${kopDesa()}
          <div class="judul">BERITA ACARA PENETAPAN CALON PENYEDIA</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglNegosiasi))}, berdasarkan Berita Acara Hasil Negosiasi Teknis dan Harga Nomor ${esc(header.noSuratDasar)} tanggal ${esc(Formatters.formatTanggalIndo(header.tglNegosiasi))}, TPK $desa menetapkan calon penyedia untuk pekerjaan <strong>${esc(header.namaKegiatan)}</strong>:</p>
          <table class="meta">
            <tr><td style="width:32%;">1. Nama Perusahaan</td><td>: <strong>${esc(header.penyediaTerpilih)}</strong></td></tr>
            <tr><td>2. Alamat</td><td>: ${esc(header.alamatPenyedia)}</td></tr>
            <tr><td>3. NPWP</td><td>: ${esc(header.npwpPenyedia)}</td></tr>
            <tr><td>4. Harga Perkiraan Sendiri</td><td>: Rp ${num(header.nilaiHps)},00</td></tr>
            <tr><td>5. Harga Negosiasi Final</td><td>: <strong>Rp ${num(grandTotal)},00</strong> (<em>${esc(terbilangTotal)}</em>)</td></tr>
          </table>
          $tpkSignTable
        </div>

        <!-- 9. SURAT PERINTAH KERJA (SPK) -->
        <div class="page-break">
          ${kopDesa()}
          <table class="tbl">
            <tr>
              <td style="width:55%;text-align:center;font-weight:bold;font-size:12pt;vertical-align:middle;">SURAT PERINTAH KERJA (SPK)</td>
              <td>
                <strong>$desa $kecamatan</strong><br/>
                Nomor SPK : ${esc(header.noSuratDasar)}<br/>
                Tanggal : ${esc(Formatters.formatTanggalIndo(header.tglSpk))}
              </td>
            </tr>
            <tr><td colspan="2">
              <strong>Paket Pekerjaan:</strong> ${esc(header.namaKegiatan)} — ${esc(header.lokasi)}<br/>
              <strong>Sumber Dana:</strong> APBDes (${esc(header.sumberDana)}) TA ${header.tahunAnggaran} | Kode Rekening: ${esc(header.kodeRek)}<br/>
              <strong>Waktu Pelaksanaan:</strong> $durasi (${esc(Formatters.terbilang(durasi.toLong()).trim())}) hari kalender (${esc(Formatters.formatTanggalIndo(header.tglMulai))} s.d. ${esc(Formatters.formatTanggalIndo(tglSelesaiEfektif))})<br/>
              <strong>Nilai Pekerjaan:</strong> <strong>Rp ${num(grandTotal)},00</strong> (<em>${esc(terbilangTotal)}</em>)
            </td></tr>
          </table>
          <table class="tbl">
            <thead><tr><th>No</th><th>Uraian</th><th>Spesifikasi</th><th>Vol</th><th>Satuan</th><th>Harga Satuan (Rp)</th><th>Jumlah (Rp)</th></tr></thead>
            <tbody>
              ${itemRows(useNego = true)}
              <tr class="bold"><td colspan="6" class="r">Jumlah Sebelum Pajak (DPP)</td><td class="r">${num(subtotalNego)}</td></tr>
              ${if (ppnNominal > 0L) """<tr class="bold"><td colspan="6" class="r">PPN ${esc(TaxCalculator.formatRate(header.ppnPersen))}</td><td class="r">${num(ppnNominal)}</td></tr>""" else ""}
              <tr class="bold" style="background:#e8efe9;"><td colspan="6" class="r">TOTAL NILAI SPK (+PPN)</td><td class="r">Rp ${num(grandTotal)}</td></tr>
              $extraTaxSummaryRows
            </tbody>
          </table>
          <div class="box-instruksi">
            <strong>INSTRUKSI KEPADA PENYEDIA:</strong> Penagihan hanya dapat dilakukan setelah penyelesaian pekerjaan yang diperintahkan dalam SPK ini dan dibuktikan dengan Berita Acara Serah Terima. Jika pekerjaan tidak dapat diselesaikan dalam jangka waktu pelaksanaan karena kesalahan atau kelalaian Penyedia, maka Penyedia berkewajiban membayar <strong>denda keterlambatan sebesar 1/1000 (satu per seribu)</strong> dari nilai SPK sebelum PPN setiap hari kalender keterlambatan.
          </div>
          <table class="sig">
            <tr>
              <td>Untuk dan atas nama Penyedia<br/>${esc(header.penyediaTerpilih)},<div class="sp"></div><u><strong>${esc(header.direkturPenyedia)}</strong></u></td>
              <td>Untuk dan atas nama Pemerintah $desa<br/>${esc(header.pkaJabatan)} selaku PKA,<div class="sp"></div><u><strong>${esc(header.pka)}</strong></u></td>
            </tr>
            <tr><td colspan="2" style="padding-top:16px;">Mengetahui,<br/>Kepala $desa selaku PKPKD,<div class="sp"></div><u><strong>${esc(kades.uppercase())}</strong></u></td></tr>
          </table>
        </div>

        <!-- 10. SURAT PENYERAHAN HASIL PEKERJAAN (PENYEDIA KE TPK) -->
        <div class="page-break">
          <div class="kop-tpk">
            <div class="k2">${esc(header.penyediaTerpilih.uppercase())}</div>
            <div class="k3">${esc(header.alamatPenyedia)}</div>
          </div>
          <table class="meta"><tr>
            <td style="width:55%;">Nomor : ${esc(header.noSuratDasar.replace("DD", "SRH"))}<br/>Perihal : <u>Penyerahan Hasil Pekerjaan 100%</u></td>
            <td>Dolokgede, ${esc(Formatters.formatTanggalIndo(header.tglSerahTerima))}<br/>Kepada Yth. Ketua TPK $desa</td>
          </tr></table>
          <p>Berdasarkan SPK Nomor ${esc(header.noSuratDasar)} tanggal ${esc(Formatters.formatTanggalIndo(header.tglSpk))}, kami sampaikan bahwa pekerjaan/pengadaan untuk kegiatan <strong>${esc(header.namaKegiatan)}</strong> telah selesai <strong>100%</strong> dan bersama ini kami serahkan hasilnya dalam kondisi baik/sesuai spesifikasi.</p>
          <table class="tbl">
            <thead><tr><th>No</th><th>Uraian</th><th>Spesifikasi</th><th>Vol</th><th>Satuan</th><th>Harga Satuan (Rp)</th><th>Jumlah (Rp)</th></tr></thead>
            <tbody>${itemRows(useNego = true)}<tr class="bold"><td colspan="6" class="r">Total (Termasuk PPN)</td><td class="r">Rp ${num(grandTotal)}</td></tr></tbody>
          </table>
          <table class="sig"><tr><td></td><td>${esc(header.penyediaTerpilih)},<div class="sp"></div><u><strong>${esc(header.direkturPenyedia)}</strong></u></td></tr></table>
        </div>

        <!-- 11. BERITA ACARA PENERIMAAN BARANG (PENYEDIA KE PKA) -->
        <div class="page-break">
          ${kopDesa()}
          <div class="judul">BERITA ACARA PENERIMAAN BARANG</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglSerahTerima))}, ${esc(header.pka)} selaku PKA telah menerima barang hasil pengadaan kegiatan <strong>${esc(header.namaKegiatan)}</strong> dari <strong>${esc(header.penyediaTerpilih)}</strong> dalam keadaan baik dan lengkap sesuai SPK.</p>
          <table class="tbl">
            <thead><tr><th>No</th><th>Nama Barang</th><th>Spesifikasi</th><th>Jumlah / Vol</th><th>Satuan</th><th>Keterangan</th></tr></thead>
            <tbody>${items.mapIndexed { i, it ->
              "<tr><td class='c'>${i + 1}</td><td>${esc(it.namaBarang)}</td><td class='c'>${esc(it.spesifikasi)}</td><td class='c'>${formatVol(it.vol)}</td><td class='c'>${esc(it.satuan)}</td><td class='c'>Sesuai</td></tr>"
            }.joinToString("\n")}</tbody>
          </table>
          <table class="sig"><tr>
            <td>Yang Menyerahkan,<br/>${esc(header.penyediaTerpilih)},<div class="sp"></div><u><strong>${esc(header.direkturPenyedia)}</strong></u></td>
            <td>Yang Menerima,<br/>PKA $desa,<div class="sp"></div><u><strong>${esc(header.pka)}</strong></u></td>
          </tr></table>
        </div>

        <!-- 12. BAST HASIL PEKERJAAN (TPK KE PKA) -->
        <div class="page-break">
          ${kopDesa()}
          <div class="judul">BERITA ACARA SERAH TERIMA HASIL PEKERJAAN (TPK KE PKA)</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglSerahTerima))}, kami:</p>
          <p><strong>PIHAK PERTAMA:</strong> ${esc(header.ketuaTpk)} (Ketua TPK $desa)<br/><strong>PIHAK KEDUA:</strong> ${esc(header.pka)} (${esc(header.pkaJabatan)} selaku PKA $desa)</p>
          <p><strong>Berdasarkan:</strong> (1) Surat Penawaran tanggal ${esc(Formatters.formatTanggalIndo(header.tglPenawaran))}; (2) SPK Nomor ${esc(header.noSuratDasar)} tanggal ${esc(Formatters.formatTanggalIndo(header.tglSpk))}; (3) BA Penerimaan Barang tanggal ${esc(Formatters.formatTanggalIndo(header.tglSerahTerima))}.</p>
          <p><strong>Pasal 1:</strong> PIHAK PERTAMA menyerahkan hasil pekerjaan <strong>${esc(header.namaKegiatan)}</strong> dalam keadaan baik dan telah selesai 100% senilai <strong>Rp ${num(grandTotal)},00</strong> (<em>${esc(terbilangTotal)}</em>).<br/>
          <strong>Pasal 2:</strong> Sejak tanggal penyerahan, tanggung jawab penggunaan menjadi tanggung jawab PIHAK KEDUA.</p>
          <table class="sig"><tr>
            <td>PIHAK KEDUA,<br/>PKA $desa,<div class="sp"></div><u><strong>${esc(header.pka)}</strong></u></td>
            <td>PIHAK PERTAMA,<br/>Ketua TPK $desa,<div class="sp"></div><u><strong>${esc(header.ketuaTpk)}</strong></u></td>
          </tr></table>
        </div>

        <!-- 13. BAST HASIL PEKERJAAN (PKA KE KEPALA DESA / PKPKD) -->
        <div class="page-break">
          ${kopDesa()}
          <div class="judul">BERITA ACARA SERAH TERIMA HASIL PEKERJAAN (PKA KE PKPKD)</div>
          <div class="subjudul">Nomor : ${esc(header.noSuratDasar)}</div>
          <p>Pada hari ini ${esc(Formatters.formatHariTanggalTerbilang(header.tglSerahTerima))}, kami:</p>
          <p><strong>PIHAK PERTAMA:</strong> ${esc(header.pka)} (${esc(header.pkaJabatan)} selaku PKA)<br/><strong>PIHAK KEDUA:</strong> ${esc(kades.uppercase())} (Kepala $desa selaku PKPKD)</p>
          <p>Dengan ini sepakat melaksanakan serah terima hasil pekerjaan <strong>${esc(header.namaKegiatan)}</strong> (${esc(header.lokasi)}) Tahun Anggaran ${header.tahunAnggaran} senilai <strong>Rp ${num(grandTotal)},00</strong> (<em>${esc(terbilangTotal)}</em>) dalam keadaan baik dan lengkap 100%.</p>
          <table class="sig"><tr>
            <td>PIHAK KEDUA,<br/>Kepala $desa selaku PKPKD,<div class="sp"></div><u><strong>${esc(kades.uppercase())}</strong></u></td>
            <td>PIHAK PERTAMA,<br/>PKA $desa,<div class="sp"></div><u><strong>${esc(header.pka)}</strong></u></td>
          </tr></table>
        </div>

        <!-- 14. LAMPIRAN DOKUMENTASI FOTO MATERIAL & PROGRES 0%, 50%, 100% -->
        <div class="page-break">
          ${kopDesa()}
          <div class="judul">LAMPIRAN DOKUMENTASI FOTO KEGIATAN</div>
          <div class="subjudul">${esc(header.namaKegiatan)} — ${esc(header.lokasi)}</div>
          $fotoSections
        </div>

        </body>
        </html>
        """.trimIndent()
    }

    fun generateRpdCsv(sumberDana: String, tahun: Int, rabList: List<MasterRabEntity>, pencairanList: List<PencairanRpdEntity>): String {
        val filteredRab = rabList.filter { it.sumberDana.equals(sumberDana, true) && it.tahunAnggaran == tahun }
        val filteredPencairan = pencairanList.filter { it.sumberDana.equals(sumberDana, true) && it.tahunAnggaran == tahun && it.statusVerifikasi != "Ditolak" }
        val sb = StringBuilder()
        sb.appendLine("KODE REKENING,URAIAN,PAGU,PENCAIRAN S/D YANG LALU,PERMINTAAN SEKARANG,JUMLAH SAMPAI SAAT INI,SISA DANA")
        filteredRab.forEach { rab ->
            val match = filteredPencairan.filter {
                it.kodeKeg.trim().equals(rab.kodeKeg.trim(), true) &&
                    it.kodeRek.trim().equals(rab.kodeRek.trim(), true) &&
                    it.uraian.trim().equals(rab.uraianItem.trim(), true)
            }
            val lalu = match.filter { it.statusVerifikasi == "Cair" }.sumOf { it.permintaanSekarang }
            val req = match.filter { it.statusVerifikasi in listOf("Draft", "Diajukan", "Disetujui") }.sumOf { it.permintaanSekarang }
            val sd = lalu + req
            val sisa = rab.jumlahPagu - sd
            sb.appendLine("\"${rab.kodeRek}\",\"${rab.uraianItem.replace("\"", "\"\"")}\",${rab.jumlahPagu},$lalu,$req,$sd,$sisa")
        }
        return sb.toString()
    }

    fun shareFile(context: Context, fileName: String, content: String, mimeType: String) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan / Simpan $fileName"))
    }

    private fun num(v: Long): String = Formatters.formatRupiah(v, false)
    private fun formatVol(v: Double): String = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
    private fun esc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
