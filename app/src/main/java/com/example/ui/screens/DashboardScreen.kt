package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.PencairanRpdEntity
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.SumberDanaChipBadge
import com.example.ui.theme.ChartPalette
import com.example.ui.theme.CivicEmerald
import com.example.ui.theme.CivicEmeraldBright
import com.example.ui.theme.CivicEmeraldDark
import com.example.ui.theme.HeritageGoldSoft
import com.example.ui.theme.RiverBlue
import com.example.util.Formatters
import com.example.viewmodel.AppTab
import com.example.viewmodel.DashboardSummary
import com.example.viewmodel.RekapItem

@Composable
fun DashboardScreen(
    config: Map<String, String>,
    tahun: Int,
    summary: DashboardSummary,
    onNavigate: (AppTab) -> Unit,
    onApprove: (PencairanRpdEntity) -> Unit,
    onMarkCair: (PencairanRpdEntity) -> Unit,
    onOpenRpdPreview: (String) -> Unit,
    onSyncCloud: () -> Unit
) {
    val totalCair = summary.totalCairTunai + summary.totalCairNonTunai
    val serapanPct = if (summary.totalPagu > 0) (totalCair.toDouble() / summary.totalPagu.toDouble()) * 100.0 else 0.0
    val hasCloudUrl = config["apps_script_url"].orEmpty().startsWith("https://")

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Official Kop Banner + Sync Status
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Image(
                        painter = painterResource(R.drawable.logo_bojonegoro),
                        contentDescription = "Logo Bojonegoro",
                        modifier = Modifier.padding(6.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = config["desa"] ?: "DESA DOLOKGEDE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${config["kecamatan"] ?: "KECAMATAN TAMBAKREJO"} • TA $tahun",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (hasCloudUrl) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                    onClick = onSyncCloud,
                    modifier = Modifier.testTag("dashboard_sync_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Sync,
                            contentDescription = "Sinkronisasi Sheets",
                            modifier = Modifier.size(14.dp),
                            tint = if (hasCloudUrl) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasCloudUrl) "Sinkron" else "Offline",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasCloudUrl) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Hero Absorption Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CivicEmeraldDark, CivicEmerald, CivicEmeraldBright)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TOTAL PAGU APBDes TA $tahun",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = Formatters.formatRupiah(summary.totalPagu),
                                style = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum"),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Sisa: ${Formatters.formatRupiah(summary.sisaAnggaran)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = HeritageGoldSoft,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        // Circular absorption gauge
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(86.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val stroke = Stroke(width = 9.dp.toPx(), cap = StrokeCap.Round)
                                drawArc(
                                    color = Color.White.copy(alpha = 0.2f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = stroke
                                )
                                drawArc(
                                    color = HeritageGoldSoft,
                                    startAngle = -90f,
                                    sweepAngle = (serapanPct.coerceIn(0.0, 100.0) / 100.0 * 360.0).toFloat(),
                                    useCenter = false,
                                    style = stroke
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = Formatters.formatPercent(serapanPct),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Terserap",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // KPI Grid: Tunai vs Non-Tunai + Diajukan / Disetujui
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMiniCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Payments,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    label = "Cair Tunai",
                    value = Formatters.formatCompactRupiah(summary.totalCairTunai),
                    sub = "Kas Bendahara"
                )
                KpiMiniCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CreditCard,
                    iconTint = RiverBlue,
                    label = "Non-Tunai (CMS)",
                    value = Formatters.formatCompactRupiah(summary.totalCairNonTunai),
                    sub = "Transfer Bank"
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMiniCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.ReceiptLong,
                    iconTint = MaterialTheme.colorScheme.primary,
                    label = "Menunggu Setuju",
                    value = Formatters.formatCompactRupiah(summary.totalDiajukan),
                    sub = "Diajukan PKA"
                )
                KpiMiniCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.AccountBalanceWallet,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    label = "Siap Dicairkan",
                    value = Formatters.formatCompactRupiah(summary.totalDisetujui),
                    sub = "Disetujui Kades"
                )
            }
        }

        // Quick Actions
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionButton(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qa_import_rab"),
                    icon = Icons.Default.UploadFile,
                    label = "Import A1",
                    onClick = { onNavigate(AppTab.RAB) }
                )
                QuickActionButton(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qa_print_rpd"),
                    icon = Icons.Default.PictureAsPdf,
                    label = "Cetak RPD",
                    onClick = { onOpenRpdPreview("DDS") }
                )
                QuickActionButton(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("qa_open_spj"),
                    icon = Icons.Default.CheckCircle,
                    label = "Buat SPJ",
                    onClick = { onNavigate(AppTab.SPJ) }
                )
            }
        }

        // Pending Approvals for Kades / Admin / Bendahara
        if (summary.pendingApprovals.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Antrian Verifikasi & Pencairan",
                    subtitle = "${summary.pendingApprovals.size} pengajuan menunggu tindak lanjut"
                )
            }
            items(summary.pendingApprovals, key = { it.idPencairan }) { p ->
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
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SumberDanaChipBadge(p.sumberDana)
                                Spacer(modifier = Modifier.width(6.dp))
                                StatusPill(p.statusVerifikasi)
                            }
                            Text(
                                text = Formatters.formatRupiah(p.permintaanSekarang),
                                style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(p.uraian, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = "${p.pka} • ${p.noRpd} • ${p.metodeCair}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (p.statusVerifikasi == "Diajukan") {
                                Button(
                                    onClick = { onApprove(p) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("approve_rpd_${p.idPencairan}")
                                ) {
                                    Text("Setujui", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            if (p.statusVerifikasi == "Disetujui") {
                                Button(
                                    onClick = { onMarkCair(p) },
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("disburse_rpd_${p.idPencairan}")
                                ) {
                                    Text("Tandai Cair", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            OutlinedButton(
                                onClick = { onNavigate(AppTab.TERMIN_RPD) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Detail", style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // Donut Chart: Pagu per Sumber Dana
        item {
            SectionHeader(
                title = "Komposisi per Sumber Dana",
                subtitle = "Distribusi anggaran ADD, DDS, PBK, PAD, PBH"
            )
            SumberDanaDonutCard(items = summary.rekapSumberDana)
        }

        // Bar Breakdown: Serapan per PKA
        item {
            SectionHeader(
                title = "Rekap & Serapan per PKA",
                subtitle = "Jumlah kegiatan dan realisasi pencairan"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (summary.rekapPka.isEmpty()) {
                        Text(
                            "Belum ada data RAB untuk ditampilkan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        val maxPagu = summary.rekapPka.maxOfOrNull { it.pagu }?.coerceAtLeast(1L) ?: 1L
                        summary.rekapPka.forEachIndexed { idx, r ->
                            val share = (r.pagu.toFloat() / maxPagu.toFloat()).coerceIn(0.03f, 1f)
                            val cairPct = if (r.pagu > 0) (r.cair.toDouble() / r.pagu.toDouble()) * 100.0 else 0.0
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${r.label} (${r.jumlahKegiatan} keg)",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = Formatters.formatCompactRupiah(r.pagu),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                LinearProgressIndicator(
                                    progress = { share },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = ChartPalette[idx % ChartPalette.size],
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                                Text(
                                    text = "Tercair: ${Formatters.formatCompactRupiah(r.cair)} (${Formatters.formatPercent(cairPct)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun KpiMiniCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    sub: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = iconTint.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun SumberDanaDonutCard(items: List<RekapItem>) {
    val total = items.sumOf { it.pagu }.coerceAtLeast(1L)
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Belum ada data sumber dana.", style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(116.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 20.dp.toPx()
                        var startAngle = -90f
                        items.forEachIndexed { idx, item ->
                            val sweep = (item.pagu.toFloat() / total.toFloat()) * 360f
                            drawArc(
                                color = ChartPalette[idx % ChartPalette.size],
                                startAngle = startAngle,
                                sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                useCenter = false,
                                topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                                size = Size(size.width - strokeWidth, size.height - strokeWidth),
                                style = Stroke(width = strokeWidth)
                            )
                            startAngle += sweep
                        }
                    }
                    Text(
                        text = "${items.size}\nSumber",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items.forEachIndexed { idx, item ->
                        val pct = (item.pagu.toDouble() / total.toDouble()) * 100.0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(ChartPalette[idx % ChartPalette.size], CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(40.dp)
                            )
                            Text(
                                text = Formatters.formatPercent(pct),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(44.dp)
                            )
                            Text(
                                text = Formatters.formatCompactRupiah(item.pagu),
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
