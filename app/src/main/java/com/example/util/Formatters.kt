package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val localeId = Locale.forLanguageTag("id-ID")
    private val currencyFormat = NumberFormat.getNumberInstance(localeId).apply {
        maximumFractionDigits = 0
        minimumFractionDigits = 0
    }

    fun formatRupiah(amount: Long, withSymbol: Boolean = true): String {
        val formatted = currencyFormat.format(abs(amount))
        val sign = if (amount < 0) "-" else ""
        return if (withSymbol) "${sign}Rp $formatted" else "${sign}$formatted"
    }

    fun formatCompactRupiah(amount: Long): String {
        val absVal = abs(amount).toDouble()
        val sign = if (amount < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000 -> String.format(localeId, "%sRp %.2f M", sign, absVal / 1_000_000_000.0)
            absVal >= 1_000_000 -> String.format(localeId, "%sRp %.1f Jt", sign, absVal / 1_000_000.0)
            absVal >= 1_000 -> String.format(localeId, "%sRp %.0f Rb", sign, absVal / 1_000.0)
            else -> formatRupiah(amount)
        }
    }

    fun formatPercent(value: Double): String =
        String.format(localeId, "%.1f%%", value)

    fun nowTimestamp(): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", localeId).format(Date())

    fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", localeId).format(Date())

    private val utcTz: java.util.TimeZone = java.util.TimeZone.getTimeZone("UTC")

    private fun parseIsoDateUtc(isoDate: String): Date? {
        val clean = isoDate.trim()
        if (clean.length < 10) return null
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
                timeZone = utcTz
            }
            parser.parse(clean.take(10))
        } catch (_: Exception) {
            null
        }
    }

    fun formatTanggalIndo(isoDate: String): String {
        val date = parseIsoDateUtc(isoDate) ?: return isoDate
        return SimpleDateFormat("d MMMM yyyy", localeId).apply {
            timeZone = utcTz
        }.format(date)
    }

    fun formatTanggalPendekDenganHari(isoDate: String): String {
        val date = parseIsoDateUtc(isoDate) ?: return isoDate
        val hari = SimpleDateFormat("EEEE", localeId).apply { timeZone = utcTz }.format(date)
        val tgl = SimpleDateFormat("d MMM yyyy", localeId).apply { timeZone = utcTz }.format(date)
        return "$hari, $tgl"
    }

    fun getHariIndo(isoDate: String): String {
        val date = parseIsoDateUtc(isoDate) ?: return ""
        return SimpleDateFormat("EEEE", localeId).apply { timeZone = utcTz }.format(date)
    }

    fun isWeekendIso(isoDate: String): Boolean {
        val millis = parseIsoToMillis(isoDate) ?: return false
        val cal = java.util.Calendar.getInstance(utcTz).apply { timeInMillis = millis }
        val dow = cal.get(java.util.Calendar.DAY_OF_WEEK)
        return dow == java.util.Calendar.SATURDAY || dow == java.util.Calendar.SUNDAY
    }

    fun shiftToPreviousWeekday(isoDate: String): String {
        var cur = isoDate.trim()
        var guard = 0
        while (isWeekendIso(cur) && guard < 7) {
            cur = addDaysIso(cur, -1)
            guard++
        }
        return cur
    }

    fun shiftToNextWeekday(isoDate: String): String {
        var cur = isoDate.trim()
        var guard = 0
        while (isWeekendIso(cur) && guard < 7) {
            cur = addDaysIso(cur, 1)
            guard++
        }
        return cur
    }

    fun subtractWorkingDays(isoDate: String, workDays: Int): String {
        var cur = isoDate.trim()
        var remaining = workDays.coerceAtLeast(0)
        var guard = 0
        while (remaining > 0 && guard < 60) {
            cur = addDaysIso(cur, -1)
            if (!isWeekendIso(cur)) remaining--
            guard++
        }
        return cur
    }

    fun parseIsoToMillis(isoDate: String): Long? = parseIsoDateUtc(isoDate)?.time

    fun millisToIso(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = utcTz
        }
        return fmt.format(Date(millis))
    }

    /**
     * Adds offset days to an ISO yyyy-MM-dd date string using UTC calendar arithmetic.
     */
    fun addDaysIso(isoDate: String, days: Int): String {
        val millis = parseIsoToMillis(isoDate) ?: return isoDate
        val cal = java.util.Calendar.getInstance(utcTz)
        cal.timeInMillis = millis
        cal.add(java.util.Calendar.DAY_OF_MONTH, days)
        return millisToIso(cal.timeInMillis)
    }

    /**
     * Inclusive end date from start date and calendar-day duration.
     * Example: start 2027-02-08, duration 30 days -> end 2027-03-09 (30 calendar days total).
     */
    fun calculateEndDateIso(startIso: String, durationDays: Int): String {
        val safeDays = durationDays.coerceAtLeast(1)
        return addDaysIso(startIso, safeDays - 1)
    }

    /**
     * Inclusive calendar day count between start and end ISO dates.
     */
    fun calculateDurationDaysInclusive(startIso: String, endIso: String): Int {
        val s = parseIsoToMillis(startIso) ?: return 1
        val e = parseIsoToMillis(endIso) ?: return 1
        val diffDays = ((e - s) / 86_400_000L).toInt() + 1
        return diffDays.coerceAtLeast(1)
    }

    /**
     * Full chronological schedule for the 14 SPJ procurement documents.
     */
    data class SpjScheduleDates(
        val tglSurat: String,
        val tglSurvei: String,
        val tglPenawaran: String,
        val tglEvaluasi: String,
        val tglNegosiasi: String,
        val tglSpk: String,
        val tglMulai: String,
        val tglSelesai: String,
        val tglSerahTerima: String,
        val durasiHari: Int
    )

    /**
     * Generates a clean, chronologically ordered SPJ procurement schedule.
     * - Execution window [tglMulai..tglSelesai] is EXACTLY [durationDays] inclusive calendar days.
     * - When [skipWeekends] is true, all administrative letter dates (Surat, Survei, Penawaran,
     *   Evaluasi, Negosiasi, SPK, Serah Terima) avoid Saturday & Sunday.
     */
    fun generateSpjSchedule(
        startIso: String,
        durationDays: Int,
        skipWeekends: Boolean = true
    ): SpjScheduleDates {
        val safeStart = if (parseIsoToMillis(startIso) != null) startIso.trim().take(10) else todayIso()
        val safeDays = durationDays.coerceAtLeast(1)
        val endIso = calculateEndDateIso(safeStart, safeDays)

        val spk = if (skipWeekends) shiftToPreviousWeekday(safeStart) else safeStart
        val nego = if (skipWeekends) subtractWorkingDays(spk, 1) else addDaysIso(spk, -2)
        val eval = if (skipWeekends) subtractWorkingDays(nego, 1) else addDaysIso(nego, -2)
        val penawaran = if (skipWeekends) subtractWorkingDays(eval, 2) else addDaysIso(eval, -2)
        val survei = if (skipWeekends) subtractWorkingDays(penawaran, 2) else addDaysIso(penawaran, -2)
        val surat = if (skipWeekends) subtractWorkingDays(survei, 2) else addDaysIso(survei, -2)
        val serahTerima = if (skipWeekends) shiftToNextWeekday(endIso) else endIso

        return SpjScheduleDates(
            tglSurat = surat,
            tglSurvei = survei,
            tglPenawaran = penawaran,
            tglEvaluasi = eval,
            tglNegosiasi = nego,
            tglSpk = spk,
            tglMulai = safeStart,
            tglSelesai = endIso,
            tglSerahTerima = serahTerima,
            durasiHari = safeDays
        )
    }

    /**
     * Derives the invitation letter date (Doc #4) so it logically precedes the vendor offer (Doc #5)
     * matching a3.pdf without altering the database schema.
     */
    fun deriveTglPermintaanPenawaran(tglSurvei: String, tglPenawaran: String): String {
        val prevWork = subtractWorkingDays(tglPenawaran, 1)
        val sMillis = parseIsoToMillis(tglSurvei)
        val pMillis = parseIsoToMillis(prevWork)
        return if (sMillis != null && pMillis != null && pMillis > sMillis) prevWork else tglPenawaran
    }

    /**
     * Formats an Indonesian procurement schedule label (e.g. "Minggu II Feb s.d. Minggu II Mar 2027").
     */
    fun formatJadwalPengadaanFromRange(startIso: String, endIso: String): String {
        val sDate = parseIsoDateUtc(startIso) ?: return "Tahap Pelaksanaan"
        val eDate = parseIsoDateUtc(endIso) ?: return "Tahap Pelaksanaan"
        val sCal = java.util.Calendar.getInstance(utcTz).apply { time = sDate }
        val eCal = java.util.Calendar.getInstance(utcTz).apply { time = eDate }
        val roman = arrayOf("", "I", "II", "III", "IV", "V")
        val sWeek = roman.getOrElse(((sCal.get(java.util.Calendar.DAY_OF_MONTH) - 1) / 7 + 1).coerceIn(1, 5)) { "I" }
        val eWeek = roman.getOrElse(((eCal.get(java.util.Calendar.DAY_OF_MONTH) - 1) / 7 + 1).coerceIn(1, 5)) { "I" }
        val sMonthFull = SimpleDateFormat("MMMM", localeId).apply { timeZone = utcTz }.format(sDate)
        val eMonthFull = SimpleDateFormat("MMMM", localeId).apply { timeZone = utcTz }.format(eDate)
        val sMonthShort = SimpleDateFormat("MMM", localeId).apply { timeZone = utcTz }.format(sDate)
        val eMonthShort = SimpleDateFormat("MMM", localeId).apply { timeZone = utcTz }.format(eDate)
        val sYear = sCal.get(java.util.Calendar.YEAR)
        val eYear = eCal.get(java.util.Calendar.YEAR)
        return when {
            sYear == eYear && sMonthFull == eMonthFull && sWeek == eWeek ->
                "Minggu $sWeek $sMonthFull $sYear"
            sYear == eYear && sMonthFull == eMonthFull ->
                "Minggu $sWeek–$eWeek $sMonthFull $sYear"
            sYear == eYear ->
                "Minggu $sWeek $sMonthShort s.d. Minggu $eWeek $eMonthShort $sYear"
            else ->
                "Minggu $sWeek $sMonthShort $sYear s.d. Minggu $eWeek $eMonthShort $eYear"
        }
    }

    /**
     * Validates chronological order and weekend conflicts for all SPJ stage dates.
     */
    fun validateSpjSchedule(
        tglSurat: String,
        tglSurvei: String,
        tglPenawaran: String,
        tglEvaluasi: String,
        tglNegosiasi: String,
        tglSpk: String,
        tglMulai: String,
        tglSelesai: String,
        tglSerahTerima: String
    ): List<String> {
        val warnings = mutableListOf<String>()
        val pairs = listOf(
            Triple("Permintaan PKA→TPK", tglSurat, "Survei Harga" to tglSurvei),
            Triple("Survei Harga", tglSurvei, "Penawaran Harga" to tglPenawaran),
            Triple("Penawaran Harga", tglPenawaran, "Evaluasi Penawaran" to tglEvaluasi),
            Triple("Evaluasi Penawaran", tglEvaluasi, "Negosiasi Harga" to tglNegosiasi),
            Triple("Negosiasi Harga", tglNegosiasi, "Tanggal SPK" to tglSpk),
            Triple("Tanggal SPK", tglSpk, "Mulai Pekerjaan" to tglMulai),
            Triple("Mulai Pekerjaan", tglMulai, "Selesai Pekerjaan" to tglSelesai),
            Triple("Selesai Pekerjaan", tglSelesai, "BAST / Serah Terima" to tglSerahTerima)
        )
        pairs.forEach { (aName, aIso, b) ->
            val aM = parseIsoToMillis(aIso)
            val bM = parseIsoToMillis(b.second)
            if (aM != null && bM != null && aM > bM) {
                warnings += "$aName (${formatTanggalIndo(aIso)}) tidak boleh setelah ${b.first} (${formatTanggalIndo(b.second)})."
            }
        }
        val letterStages = listOf(
            "Permintaan PKA→TPK" to tglSurat,
            "Survei Harga" to tglSurvei,
            "Penawaran Harga" to tglPenawaran,
            "Evaluasi Penawaran" to tglEvaluasi,
            "Negosiasi Harga" to tglNegosiasi,
            "SPK" to tglSpk,
            "BAST / Serah Terima" to tglSerahTerima
        )
        val weekendNames = letterStages.filter { isWeekendIso(it.second) }.map { "${it.first} (${getHariIndo(it.second)})" }
        if (weekendNames.isNotEmpty()) {
            warnings += "Jatuh di akhir pekan: ${weekendNames.joinToString(", ")}."
        }
        return warnings
    }

    fun formatHariTanggalTerbilang(isoDate: String): String {
        val date = parseIsoDateUtc(isoDate) ?: return isoDate
        val hari = SimpleDateFormat("EEEE", localeId).apply { timeZone = utcTz }.format(date)
        val tgl = SimpleDateFormat("d", Locale.US).apply { timeZone = utcTz }.format(date).toLong()
        val bln = SimpleDateFormat("MMMM", localeId).apply { timeZone = utcTz }.format(date)
        val thn = SimpleDateFormat("yyyy", Locale.US).apply { timeZone = utcTz }.format(date).toLong()
        return "$hari tanggal ${terbilang(tgl).trim()} bulan $bln tahun ${terbilang(thn).trim()}"
    }

    fun terbilangRupiah(amount: Long): String {
        if (amount == 0L) return "Nol rupiah"
        val words = terbilang(abs(amount)).trim().replace(Regex("\\s+"), " ")
        val cap = words.replaceFirstChar { it.uppercaseChar() }
        val prefix = if (amount < 0) "Minus " else ""
        return "$prefix$cap rupiah"
    }

    private val satuan = arrayOf(
        "", "satu", "dua", "tiga", "empat", "lima",
        "enam", "tujuh", "delapan", "sembilan", "sepuluh", "sebelas"
    )

    fun terbilang(n: Long): String {
        if (n < 0) return "minus ${terbilang(-n)}"
        return when {
            n < 12 -> satuan[n.toInt()]
            n < 20 -> "${terbilang(n - 10)} belas"
            n < 100 -> "${terbilang(n / 10)} puluh ${terbilang(n % 10)}".trim()
            n < 200 -> "seratus ${terbilang(n - 100)}".trim()
            n < 1_000 -> "${terbilang(n / 100)} ratus ${terbilang(n % 100)}".trim()
            n < 2_000 -> "seribu ${terbilang(n - 1_000)}".trim()
            n < 1_000_000 -> "${terbilang(n / 1_000)} ribu ${terbilang(n % 1_000)}".trim()
            n < 1_000_000_000 -> "${terbilang(n / 1_000_000)} juta ${terbilang(n % 1_000_000)}".trim()
            n < 1_000_000_000_000L -> "${terbilang(n / 1_000_000_000)} miliar ${terbilang(n % 1_000_000_000)}".trim()
            else -> "${terbilang(n / 1_000_000_000_000L)} triliun ${terbilang(n % 1_000_000_000_000L)}".trim()
        }
    }

    fun bidangLabelFromKodeKeg(kodeKeg: String): Pair<String, String> {
        val major = kodeKeg.trim().substringBefore(".")
        return when (major) {
            "1" -> "5.1" to "BIDANG PENYELENGGARAAN PEMERINTAHAN DESA"
            "2" -> "5.2" to "BIDANG PELAKSANAAN PEMBANGUNAN DESA"
            "3" -> "5.3" to "BIDANG PEMBINAAN MASYARAKAT"
            "4" -> "5.4" to "BIDANG PEMBERDAYAAN MASYARAKAT"
            "5" -> "5.5" to "BIDANG PENANGGULANGAN BENCANA, DARURAT DAN MENDESAK DESA"
            else -> "5.2" to "BIDANG PELAKSANAAN PEMBANGUNAN DESA"
        }
    }

    fun subBidangLabelFromKodeKeg(kodeKeg: String): Pair<String, String> {
        val parts = kodeKeg.trim().split(".")
        val prefix = if (parts.size >= 2) "${parts[0]}.${parts[1]}" else kodeKeg
        val label = when (prefix) {
            "1.1" -> "Penyelenggaraan Belanja Siltap, Tunjangan & Operasional"
            "1.2" -> "Sarana dan Prasarana Pemerintahan Desa"
            "1.3" -> "Administrasi Kependudukan, Statistik dan Kearsipan"
            "1.4" -> "Tata Praja Pemerintahan, Perencanaan, Keuangan & Pilkades"
            "2.1" -> "Sub Bidang Pendidikan"
            "2.2" -> "Sub Bidang Kesehatan"
            "2.3" -> "Sub Bidang Pekerjaan Umum dan Penataan Ruang"
            "2.4" -> "Sub Bidang Kawasan Pemukiman"
            "2.6" -> "Sub Bidang Perhubungan, Komunikasi dan Informatika"
            "3.1" -> "Sub Bidang Ketentraman, Ketertiban Umum dan Perlindungan Masyarakat"
            "3.2" -> "Sub Bidang Kebudayaan dan Keagamaan"
            "3.3" -> "Sub Bidang Kepemudaan dan Olahraga"
            "3.4" -> "Sub Bidang Kelembagaan Masyarakat"
            "4.2" -> "Sub Bidang Pertanian dan Peternakan"
            "4.5" -> "Sub Bidang Koperasi, Usaha Mikro Kecil dan Menengah (UMKM)"
            "5.3" -> "Sub Bidang Keadaan Mendesak"
            else -> "Sub Bidang Kegiatan $prefix"
        }
        return "5.$prefix" to label
    }

    fun sumberDanaFullName(code: String): String = when (code.uppercase()) {
        "DDS", "DD" -> "DANA DESA (DDS)"
        "ADD" -> "ALOKASI DANA DESA (ADD)"
        "PBK" -> "BANTUAN KEUANGAN KHUSUS (PBK/BKK)"
        "PAD" -> "PENDAPATAN ASLI DESA (PAD)"
        "PBH" -> "BAGI HASIL PAJAK & RETRIBUSI (PBH)"
        "DLL" -> "PENDAPATAN LAIN-LAIN (DLL)"
        else -> code.uppercase()
    }
}
