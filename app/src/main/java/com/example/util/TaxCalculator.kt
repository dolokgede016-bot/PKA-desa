package com.example.util

import com.example.data.local.SpjHeaderEntity
import com.example.data.local.SpjItemEntity
import java.util.Locale

data class TaxLine(
    val label: String,
    val amount: Long,
    val isAdditionToSpk: Boolean = false
)

data class TaxBreakdown(
    val subtotalDpp: Long,
    val ppnNominal: Long,
    val pph23_15Nominal: Long,
    val pph23_2Nominal: Long,
    val pph21_5Nominal: Long,
    val pajakMaminNominal: Long,
    val pajakGalianCNominal: Long,
    val totalNilaiSpk: Long,
    val totalPotonganPajak: Long,
    val totalSemuaPajak: Long,
    val bersihDiterimaPenyedia: Long,
    val activeExtraTaxLines: List<TaxLine>
)

object TaxCalculator {
    fun formatRate(rate: Double): String {
        val idLocale = Locale.forLanguageTag("id-ID")
        return if (rate % 1.0 == 0.0) "${rate.toLong()}%" else String.format(idLocale, "%.1f%%", rate)
    }

    fun calculateSubtotal(items: List<SpjItemEntity>, header: SpjHeaderEntity): Long {
        val fromItems = items.sumOf { (it.vol * it.hargaSatuanNego).toLong() }
        if (fromItems > 0L) return fromItems
        val divisor = 1.0 + (header.ppnPersen.coerceAtLeast(0.0) / 100.0)
        return (header.nilaiNegosiasi / divisor).toLong()
    }

    fun calculate(
        subtotalDpp: Long,
        ppnPersen: Double,
        pph23_15Enabled: Boolean,
        pph23_2Enabled: Boolean,
        pph21_5Enabled: Boolean,
        pajakMaminPersen: Double,
        pajakMaminManualNominal: Long,
        pajakGalianCPersen: Double,
        pajakGalianCManualNominal: Long
    ): TaxBreakdown {
        val safeDpp = subtotalDpp.coerceAtLeast(0L)
        val ppnNominal = if (ppnPersen > 0.0) Math.round(safeDpp * (ppnPersen / 100.0)) else 0L
        val pph23_15Nominal = if (pph23_15Enabled) Math.round(safeDpp * 0.015) else 0L
        val pph23_2Nominal = if (pph23_2Enabled) Math.round(safeDpp * 0.02) else 0L
        val pph21_5Nominal = if (pph21_5Enabled) Math.round(safeDpp * 0.05) else 0L

        val maminNominal = if (pajakMaminManualNominal > 0L) {
            pajakMaminManualNominal
        } else if (pajakMaminPersen > 0.0) {
            Math.round(safeDpp * (pajakMaminPersen / 100.0))
        } else {
            0L
        }

        val galianCNominal = if (pajakGalianCManualNominal > 0L) {
            pajakGalianCManualNominal
        } else if (pajakGalianCPersen > 0.0) {
            Math.round(safeDpp * (pajakGalianCPersen / 100.0))
        } else {
            0L
        }

        val extraLines = mutableListOf<TaxLine>()
        if (pph23_15Nominal > 0L) extraLines += TaxLine("PPh 23 (1,5%)", pph23_15Nominal)
        if (pph23_2Nominal > 0L) extraLines += TaxLine("PPh 23 (2%)", pph23_2Nominal)
        if (pph21_5Nominal > 0L) extraLines += TaxLine("PPh 21 (5%)", pph21_5Nominal)
        if (maminNominal > 0L) {
            val lbl = if (pajakMaminManualNominal > 0L) {
                "Pajak Mamin"
            } else {
                "Pajak Mamin (${formatRate(pajakMaminPersen)})"
            }
            extraLines += TaxLine(lbl, maminNominal)
        }
        if (galianCNominal > 0L) {
            val lbl = if (pajakGalianCManualNominal > 0L) {
                "Pajak Galian C (MBLB)"
            } else {
                "Pajak Galian C / MBLB (${formatRate(pajakGalianCPersen)})"
            }
            extraLines += TaxLine(lbl, galianCNominal)
        }

        val totalNilaiSpk = safeDpp + ppnNominal
        val totalPotongan = pph23_15Nominal + pph23_2Nominal + pph21_5Nominal + maminNominal + galianCNominal
        val totalSemuaPajak = ppnNominal + totalPotongan
        val bersih = (safeDpp - totalPotongan).coerceAtLeast(0L)

        return TaxBreakdown(
            subtotalDpp = safeDpp,
            ppnNominal = ppnNominal,
            pph23_15Nominal = pph23_15Nominal,
            pph23_2Nominal = pph23_2Nominal,
            pph21_5Nominal = pph21_5Nominal,
            pajakMaminNominal = maminNominal,
            pajakGalianCNominal = galianCNominal,
            totalNilaiSpk = totalNilaiSpk,
            totalPotonganPajak = totalPotongan,
            totalSemuaPajak = totalSemuaPajak,
            bersihDiterimaPenyedia = bersih,
            activeExtraTaxLines = extraLines
        )
    }

    fun calculate(header: SpjHeaderEntity, items: List<SpjItemEntity>): TaxBreakdown {
        val dpp = calculateSubtotal(items, header)
        return calculate(
            subtotalDpp = dpp,
            ppnPersen = header.ppnPersen,
            pph23_15Enabled = header.pph23_15Enabled,
            pph23_2Enabled = header.pph23_2Enabled,
            pph21_5Enabled = header.pph21_5Enabled,
            pajakMaminPersen = header.pajakMaminPersen,
            pajakMaminManualNominal = header.pajakMaminNominal,
            pajakGalianCPersen = header.pajakGalianCPersen,
            pajakGalianCManualNominal = header.pajakGalianCNominal
        )
    }
}
