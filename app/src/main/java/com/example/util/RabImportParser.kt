package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.local.MasterRabEntity
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.BufferedReader
import java.io.ByteArrayInputStream
import java.io.InputStreamReader
import java.util.UUID
import java.util.zip.ZipInputStream

data class RabImportResult(
    val sheetName: String,
    val items: List<MasterRabEntity>,
    val duplicateCount: Int,
    val warnings: List<String> = emptyList()
)

/**
 * Lightweight on-device parser for both real `.xlsx` (OOXML Zip + XmlPullParser)
 * and `.csv`/`.tsv` files formatted like A1.xlsx (Semua RAB or PKA - <Nama>).
 */
object RabImportParser {

    fun parseUri(context: Context, uri: Uri, displayName: String, defaultTahun: Int): RabImportResult {
        val lower = displayName.lowercase()
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return RabImportResult("-", emptyList(), 0, listOf("File tidak dapat dibaca"))

        return if (lower.endsWith(".xlsx") || isZipHeader(bytes)) {
            parseXlsx(bytes, defaultTahun)
        } else {
            parseDelimited(bytes, displayName.substringBeforeLast('.'), defaultTahun)
        }
    }

    private fun isZipHeader(bytes: ByteArray): Boolean =
        bytes.size >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte()

    private fun parseXlsx(bytes: ByteArray, defaultTahun: Int): RabImportResult {
        val entries = mutableMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (!entry.isDirectory) {
                    entries[entry.name] = zis.readBytes()
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val sharedStrings = entries["xl/sharedStrings.xml"]?.let { parseSharedStrings(it) } ?: emptyList()
        val sheetInfos = entries["xl/workbook.xml"]?.let { parseWorkbookSheets(it) } ?: emptyList()
        val relsMap = entries["xl/_rels/workbook.xml.rels"]?.let { parseWorkbookRels(it) } ?: emptyMap()

        // Prefer "Semua RAB" sheet; otherwise parse PKA sheets or first sheet
        val targetSheets = sheetInfos.filter {
            it.first.contains("semua rab", ignoreCase = true)
        }.ifEmpty {
            sheetInfos.filter { it.first.contains("pka", ignoreCase = true) }
        }.ifEmpty {
            sheetInfos.take(1)
        }

        val allItems = mutableListOf<MasterRabEntity>()
        val seenKeys = mutableSetOf<String>()
        var dupCount = 0
        val usedSheetNames = mutableListOf<String>()

        targetSheets.forEach { (sheetName, rId) ->
            val targetPath = relsMap[rId]?.let { raw ->
                if (raw.startsWith("/")) raw.drop(1) else "xl/$raw"
            } ?: return@forEach
            val sheetBytes = entries[targetPath] ?: return@forEach
            usedSheetNames += sheetName
            val rows = parseWorksheetRows(sheetBytes, sharedStrings)
            val fallbackPka = if (sheetName.startsWith("PKA", ignoreCase = true)) {
                sheetName.substringAfter("-", "").trim().uppercase()
            } else ""
            val parsed = mapRowsToRab(rows, defaultTahun, fallbackPka, seenKeys)
            allItems += parsed.first
            dupCount += parsed.second
        }

        return RabImportResult(
            sheetName = usedSheetNames.joinToString(", ").ifBlank { "Worksheet" },
            items = allItems,
            duplicateCount = dupCount,
            warnings = if (allItems.isEmpty()) listOf("Tidak ditemukan baris kolom RAB yang cocok (PKA, Kode Keg, Nama Kegiatan, Kode Rek, Uraian Item, Sumber Dana, Vol, Satuan, Harga Satuan, Jumlah).") else emptyList()
        )
    }

    private fun parseDelimited(bytes: ByteArray, sheetName: String, defaultTahun: Int): RabImportResult {
        val text = BufferedReader(InputStreamReader(ByteArrayInputStream(bytes), Charsets.UTF_8)).readText()
        val lines = text.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return RabImportResult(sheetName, emptyList(), 0, listOf("File kosong"))
        val delim = when {
            lines.first().count { it == ';' } > lines.first().count { it == ',' } -> ';'
            lines.first().count { it == '\t' } > lines.first().count { it == ',' } -> '\t'
            else -> ','
        }
        val rows = lines.map { splitCsvLine(it, delim) }
        val seenKeys = mutableSetOf<String>()
        val (items, dupCount) = mapRowsToRab(rows, defaultTahun, "", seenKeys)
        return RabImportResult(sheetName, items, dupCount)
    }

    private fun splitCsvLine(line: String, delim: Char): List<String> {
        val result = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == delim && !inQuotes -> {
                    result += cur.toString().trim()
                    cur.clear()
                }
                else -> cur.append(ch)
            }
        }
        result += cur.toString().trim()
        return result
    }

    private fun mapRowsToRab(
        rows: List<List<String>>,
        tahun: Int,
        fallbackPka: String,
        seenKeys: MutableSet<String>
    ): Pair<List<MasterRabEntity>, Int> {
        if (rows.isEmpty()) return emptyList<MasterRabEntity>() to 0
        // Locate header row within first 15 rows
        var headerIdx = -1
        for (i in 0 until minOf(15, rows.size)) {
            val joined = rows[i].joinToString(" ").lowercase()
            if (joined.contains("kode rek") || (joined.contains("uraian") && joined.contains("sumber dana"))) {
                headerIdx = i
                break
            }
        }
        if (headerIdx < 0) return emptyList<MasterRabEntity>() to 0
        val headers = rows[headerIdx].map { it.lowercase().trim() }
        fun colOf(vararg needles: String): Int = headers.indexOfFirst { h -> needles.any { h.contains(it) } }

        val idxPka = colOf("pka")
        val idxKodeKeg = colOf("kode keg", "kd keg", "kegiatan kode")
        val idxNamaKeg = colOf("nama kegiatan", "kegiatan")
        val idxKodeRek = colOf("kode rek", "rekening")
        val idxUraian = colOf("uraian")
        val idxSumber = colOf("sumber dana", "sumber")
        val idxVol = colOf("vol")
        val idxSatuan = colOf("satuan")
        val idxHarga = colOf("harga satuan", "harga")
        val idxJumlah = colOf("jumlah", "pagu", "total")

        val out = mutableListOf<MasterRabEntity>()
        var dupCount = 0
        for (r in (headerIdx + 1) until rows.size) {
            val row = rows[r]
            fun get(idx: Int): String = if (idx in row.indices) row[idx].trim() else ""
            val uraian = get(idxUraian)
            val kodeRek = get(idxKodeRek)
            if (uraian.isBlank() && kodeRek.isBlank()) continue
            if (uraian.equals("total", ignoreCase = true) || get(0).equals("total", ignoreCase = true)) continue
            val pka = get(idxPka).ifBlank { fallbackPka.ifBlank { "UMUM" } }.uppercase()
            val kodeKeg = get(idxKodeKeg)
            val namaKeg = get(idxNamaKeg).ifBlank { uraian }
            val sumber = get(idxSumber).uppercase().ifBlank { "DDS" }
            val vol = parseNumber(get(idxVol)).takeIf { it > 0 } ?: 1.0
            val satuan = get(idxSatuan).uppercase().ifBlank { "LS" }
            val harga = parseLong(get(idxHarga))
            val jumlah = parseLong(get(idxJumlah)).takeIf { it > 0 } ?: (vol * harga).toLong()
            if (jumlah <= 0L) continue

            val dupKey = "$tahun|$pka|$kodeKeg|$kodeRek|${uraian.uppercase()}|$sumber"
            if (!seenKeys.add(dupKey)) dupCount++

            val jenis = inferJenisBelanja(kodeRek, uraian)
            out += MasterRabEntity(
                idRab = "RAB-IMP-${UUID.randomUUID().toString().take(8).uppercase()}",
                tahunAnggaran = tahun,
                pka = pka,
                kodeKeg = kodeKeg,
                namaKegiatan = namaKeg,
                kodeRek = kodeRek,
                uraianItem = uraian,
                sumberDana = sumber,
                vol = vol,
                satuan = satuan,
                hargaSatuan = if (harga > 0) harga else jumlah,
                jumlahPagu = jumlah,
                jenisBelanja = jenis
            )
        }
        return out to dupCount
    }

    private fun inferJenisBelanja(kodeRek: String, uraian: String): String {
        val u = uraian.lowercase()
        return when {
            u.contains("honor") || u.contains("tunjangan") || u.contains("penghasilan tetap") ||
                u.contains("insentif") || u.contains("thr") || u.contains("gaji") -> "Honor"
            kodeRek.startsWith("5.3") || u.contains("material") || u.contains("jembatan") || u.contains("jalan") -> "Modal"
            kodeRek.startsWith("5.2.2") || u.contains("jasa") || u.contains("wifi") || u.contains("bpjs") -> "Jasa"
            else -> "Barang"
        }
    }

    private fun parseNumber(raw: String): Double {
        val cleaned = raw.replace("Rp", "", ignoreCase = true)
            .replace(" ", "")
            .replace(",", ".")
        return cleaned.toDoubleOrNull() ?: 0.0
    }

    private fun parseLong(raw: String): Long {
        val cleaned = raw.replace("Rp", "", ignoreCase = true).replace(" ", "").trim()
        if (cleaned.isEmpty()) return 0L
        // Handle Indonesian format 54.000.000,00 vs Excel 54000000.0
        val normalized = if (cleaned.contains(",") && cleaned.contains(".")) {
            cleaned.replace(".", "").substringBefore(",")
        } else if (cleaned.count { it == '.' } > 1) {
            cleaned.replace(".", "")
        } else {
            cleaned.substringBefore(",").substringBefore(".")
        }
        return normalized.filter { it.isDigit() || it == '-' }.toLongOrNull() ?: 0L
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val list = mutableListOf<String>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var inSi = false
        var inT = false
        val sb = StringBuilder()
        var evt = parser.eventType
        while (evt != XmlPullParser.END_DOCUMENT) {
            when (evt) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "si" -> { inSi = true; sb.clear() }
                    "t" -> if (inSi) inT = true
                }
                XmlPullParser.TEXT -> if (inSi && inT) sb.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "t" -> inT = false
                    "si" -> { inSi = false; list += sb.toString() }
                }
            }
            evt = parser.next()
        }
        return list
    }

    private fun parseWorkbookSheets(bytes: ByteArray): List<Pair<String, String>> {
        val sheets = mutableListOf<Pair<String, String>>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var evt = parser.eventType
        while (evt != XmlPullParser.END_DOCUMENT) {
            if (evt == XmlPullParser.START_TAG && parser.name == "sheet") {
                val name = parser.getAttributeValue(null, "name") ?: ""
                val rId = parser.getAttributeValue(null, "r:id")
                    ?: (0 until parser.attributeCount).firstOrNull { parser.getAttributeName(it).endsWith("id") }
                        ?.let { parser.getAttributeValue(it) } ?: ""
                if (name.isNotBlank() && rId.isNotBlank()) sheets += name to rId
            }
            evt = parser.next()
        }
        return sheets
    }

    private fun parseWorkbookRels(bytes: ByteArray): Map<String, String> {
        val map = mutableMapOf<String, String>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var evt = parser.eventType
        while (evt != XmlPullParser.END_DOCUMENT) {
            if (evt == XmlPullParser.START_TAG && parser.name == "Relationship") {
                val id = parser.getAttributeValue(null, "Id") ?: ""
                val target = parser.getAttributeValue(null, "Target") ?: ""
                if (id.isNotBlank() && target.isNotBlank()) map[id] = target
            }
            evt = parser.next()
        }
        return map
    }

    private fun parseWorksheetRows(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        var curRow = mutableMapOf<Int, String>()
        var colIdx = 0
        var cellType = ""
        var inV = false
        var inT = false
        val valBuf = StringBuilder()
        var evt = parser.eventType
        while (evt != XmlPullParser.END_DOCUMENT) {
            when (evt) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> curRow = mutableMapOf()
                    "c" -> {
                        val ref = parser.getAttributeValue(null, "r") ?: ""
                        colIdx = excelColToIndex(ref)
                        cellType = parser.getAttributeValue(null, "t") ?: ""
                        valBuf.clear()
                    }
                    "v" -> inV = true
                    "t" -> inT = true
                }
                XmlPullParser.TEXT -> if (inV || inT) valBuf.append(parser.text)
                XmlPullParser.END_TAG -> when (parser.name) {
                    "v" -> inV = false
                    "t" -> inT = false
                    "c" -> {
                        val raw = valBuf.toString()
                        val resolved = if (cellType == "s") {
                            raw.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: raw
                        } else raw
                        curRow[colIdx] = resolved
                    }
                    "row" -> {
                        val maxCol = curRow.keys.maxOrNull() ?: -1
                        if (maxCol >= 0) {
                            rows += (0..maxCol).map { curRow[it].orEmpty() }
                        }
                    }
                }
            }
            evt = parser.next()
        }
        return rows
    }

    private fun excelColToIndex(cellRef: String): Int {
        var col = 0
        for (ch in cellRef) {
            if (ch.isLetter()) {
                col = col * 26 + (ch.uppercaseChar() - 'A' + 1)
            } else break
        }
        return (col - 1).coerceAtLeast(0)
    }
}
