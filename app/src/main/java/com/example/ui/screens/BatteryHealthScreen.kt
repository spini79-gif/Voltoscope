package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.TelemetryUiState
import com.example.ui.components.ChargerSpeedTesterCard
import com.example.ui.components.FormatUtils
import com.example.ui.components.ScallopedBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SoftAccentPill
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TelemetryCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalTelemetryColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun BatteryHealthScreen(
    uiState: TelemetryUiState,
    onRefreshDiagnostics: () -> Unit,
    onResetChargerPeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sem = LocalTelemetryColors.current
    val snap = uiState.liveSnapshot
    val kernel = uiState.kernelSnapshot

    val designMah = snap.designCapacityMah
    val fullMah = snap.fullChargeCapacityMah
    val healthPct = snap.healthPercent
    val wearMah = if (designMah != null && fullMah != null) (designMah - fullMah).coerceAtLeast(0) else null
    val wearPct = healthPct?.let { (100 - it).coerceAtLeast(0) }

    val (ratingLabel, ratingColor, ratingDesc) = when {
        healthPct == null -> Triple(
            "Szacowanie",
            sem.cyan,
            "Oczekiwanie na wystarczającą liczbę danych o pojemności z kontrolera baterii."
        )
        healthPct >= 90 -> Triple(
            "Doskonała",
            sem.emerald,
            "Bateria zachowuje niemal pełną oryginalną pojemność fabryczną przy minimalnym zużyciu chemicznym."
        )
        healthPct >= 80 -> Triple(
            "Dobra",
            sem.cyan,
            "Normalne zużycie dla ogniwa litowo-jonowego. Napięcie szczytowe i czas pracy pozostają w normie."
        )
        healthPct >= 70 -> Triple(
            "Przeciętna",
            sem.amber,
            "Zauważalny spadek pojemności względem specyfikacji fabrycznej. Czas pracy na ekranie może być krótszy."
        )
        else -> Triple(
            "Zdegradowana",
            sem.crimson,
            "Wykryto znaczne zużycie ogniwa. Zalecana wymiana baterii w celu przywrócenia pełnego czasu pracy."
        )
    }

    val storedWh = remember(snap.chargeCounterMah, snap.volts) {
        if (snap.chargeCounterMah > 0.0 && snap.volts > 2.5) {
            (snap.chargeCounterMah / 1000.0) * snap.volts
        } else null
    }

    val batterySysfsNodes = remember(kernel.sysfsNodes) {
        kernel.sysfsNodes.filter {
            it.category.equals("battery", ignoreCase = true) ||
                it.category.equals("bms", ignoreCase = true) ||
                it.category.equals("BAT0", ignoreCase = true)
        }
    }

    val dataSourceLabel = if (snap.fromRootSysfs) {
        "Root Fuel-Gauge Sysfs"
    } else {
        "Android BatteryManager"
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("battery_health_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Battery Health Summary Card
        item(key = "health_hero_card") {
            TelemetryCard(accentGlow = ratingColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        title = "Kondycja baterii",
                        subtitle = dataSourceLabel,
                        icon = Icons.Filled.Favorite,
                        accentColor = ratingColor,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRefreshDiagnostics,
                        modifier = Modifier.testTag("health_refresh_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Odśwież statystyki kondycji baterii",
                            tint = sem.cyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    ScallopedBadge(sizeDp = 92.dp) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = JetBrainsMonoFamily
                                    )
                                ) {
                                    append(healthPct?.toString() ?: "--")
                                }
                                withStyle(SpanStyle(fontSize = 13.sp)) {
                                    append("%")
                                }
                            },
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = ratingLabel,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = ratingColor
                            )
                            StatusPillBadge(
                                label = snap.cycleCount?.let { "$it cykli" } ?: "Odczyt na żywo",
                                color = ratingColor
                            )
                        }
                        Text(
                            text = ratingDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Capacity retention bar
                val retentionFrac = ((healthPct ?: 0) / 100f).coerceIn(0.05f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Zmierzona pełna: ${fullMah?.let { "$it mAh" } ?: "Brak"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Fabryczna: ${designMah?.let { "$it mAh" } ?: "Brak"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(sem.surfaceHighest)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(retentionFrac)
                                .height(10.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(ratingColor)
                        )
                    }
                    if (wearMah != null && wearPct != null) {
                        Text(
                            text = "Szacowane zużycie: -$wearMah mAh (-$wearPct% względem pojemności fabrycznej)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 1b. Charger & Cable Speed Tester
        item(key = "charger_speed_tester") {
            ChargerSpeedTesterCard(
                snapshot = snap,
                protocol = kernel.chargerProtocol,
                peakWatts = uiState.chargerTestPeakWatts,
                peakAmps = uiState.chargerTestPeakAmps,
                onResetPeak = onResetChargerPeak
            )
        }

        // 2. Detailed Hardware Battery Stats Acquired From Phone
        item(key = "health_detailed_specs") {
            TelemetryCard {
                SectionHeader(
                    title = "Szczegółowa telemetria baterii",
                    subtitle = "Parametry sprzętowe odczytane na żywo z urządzenia",
                    icon = Icons.Filled.BatteryChargingFull,
                    accentColor = sem.cyan
                )
                Spacer(modifier = Modifier.height(12.dp))

                HealthSpecRow("Status kondycji Androida", snap.healthLabel, ratingColor)
                HealthSpecDivider(sem.border)
                HealthSpecRow("Technologia ogniwa", snap.technology, MaterialTheme.colorScheme.onSurface)
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Pojemność fabryczna",
                    designMah?.let { "$it mAh" } ?: "Niedostępna",
                    MaterialTheme.colorScheme.onSurface
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Zmierzona pełna pojemność",
                    fullMah?.let { "$it mAh" } ?: "Niedostępna",
                    sem.emerald
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Aktualnie zgromadzony ładunek",
                    if (snap.chargeCounterMah > 0.0) {
                        val whStr = storedWh?.let { String.format(Locale.US, " (%.2f Wh)", it) }.orEmpty()
                        "${snap.chargeCounterMah.roundToInt()} mAh$whStr"
                    } else "Niedostępny",
                    sem.cyan
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Liczba cykli ładowania",
                    snap.cycleCount?.let { "$it cykli" } ?: "Nieudostępniana przez jądro",
                    MaterialTheme.colorScheme.onSurface
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Napięcie na żywo",
                    String.format(Locale.US, "%.3f V (%d mV)", snap.volts, snap.voltageMv),
                    MaterialTheme.colorScheme.onSurface
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Natężenie i moc na żywo",
                    String.format(
                        Locale.US,
                        "%s%.0f mA · %.2f W",
                        if (snap.currentMa > 0) "+" else "",
                        snap.currentMa,
                        abs(snap.powerWatts)
                    ),
                    if (snap.isCharging) sem.emerald else MaterialTheme.colorScheme.onSurface
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Temperatura i stan termiczny",
                    String.format(Locale.US, "%.1f °C (%s)", snap.temperatureC, snap.thermalStatusLabel),
                    if (snap.temperatureC >= 40.0) sem.crimson else sem.amber
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Źródło zasilania i stan",
                    "${snap.pluggedSource} · ${snap.statusLabel} (${snap.levelPercent}%)",
                    MaterialTheme.colorScheme.onSurface
                )
                HealthSpecDivider(sem.border)
                HealthSpecRow(
                    "Źródło telemetrii",
                    dataSourceLabel,
                    if (snap.fromRootSysfs) sem.emerald else sem.cyan
                )
            }
        }

        // 3. What Battery Health Means & How It's Calculated
        item(key = "health_explainer_card") {
            TelemetryCard {
                SectionHeader(
                    title = "Co oznacza kondycja baterii",
                    subtitle = "Jak mierzone jest zużycie ogniwa litowo-jonowego w Androidzie",
                    icon = Icons.Filled.Info,
                    accentColor = sem.pillAccent
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Kondycja baterii porównuje ilość energii, jaką akumulator może zgromadzić przy pełnym naładowaniu do 100%, z jego oryginalną pojemnością fabryczną:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                SoftAccentPill(
                    text = "Kondycja % = (Zmierzona pełna mAh ÷ Fabryczna mAh) × 100",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (snap.fromRootSysfs) {
                        "Root aktywny: VoltScope odczytuje wartości charge_full oraz charge_full_design bezpośrednio z kontrolera baterii w jądrze systemu (/sys/class/power_supply/battery), zapewniając najdokładniejszy pomiar zużycia."
                    } else {
                        "Tryb standardowy: VoltScope oblicza pełną pojemność na podstawie licznika ładunku Android BatteryManager (CHARGE_COUNTER ÷ poziom %) względem pojemności z profilu PowerProfile. Przyznaj dostęp root w Ustawieniach, aby odczytywać dane bezpośrednio z kontrolera."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = sem.border.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Skala oceny kondycji",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HealthTierRow("90% – 100%", "Doskonała — bliska pojemności fabrycznej", sem.emerald)
                    HealthTierRow("80% – 89%", "Dobra — normalne codzienne starzenie ogniwa", sem.cyan)
                    HealthTierRow("70% – 79%", "Przeciętna — zauważalnie krótszy czas pracy", sem.amber)
                    HealthTierRow("Poniżej 70%", "Zdegradowana — zalecana wymiana baterii", sem.crimson)
                }
            }
        }

        // 4. Battery Longevity Tips
        item(key = "health_care_tips") {
            TelemetryCard {
                SectionHeader(
                    title = "Ochrona żywotności baterii",
                    subtitle = "Praktyczne nawyki spowalniające degradację chemiczną",
                    icon = Icons.Filled.Shield,
                    accentColor = sem.emerald
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HealthTipItem("Unikaj długotrwałego przegrzewania powyżej 40 °C podczas ładowania lub grania — wysoka temperatura najszybciej zużywa katodę ogniwa.")
                    HealthTipItem("Utrzymywanie codziennego poziomu naładowania głównie w zakresie 20%–80% znacząco zmniejsza obciążenie cykli ładowania.")
                    HealthTipItem("Korzystaj z alertów celu ładowania i temperatury VoltScope (dzwonek w prawym górnym rogu), aby otrzymywać ostrzeżenia przed przegrzaniem lub przeładowaniem do 100%.")
                }
            }
        }

        // 5. Direct Fuel-Gauge Sysfs Readings (when available via Root)
        if (batterySysfsNodes.isNotEmpty()) {
            item(key = "health_fuel_gauge_sysfs") {
                TelemetryCard {
                    SectionHeader(
                        title = "Rejestry sprzętowe kontrolera baterii",
                        subtitle = "Surowe węzły kontrolera baterii: ${batterySysfsNodes.size}",
                        icon = Icons.Filled.DeveloperBoard,
                        accentColor = sem.violet
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column {
                        batterySysfsNodes.forEachIndexed { idx, node ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = node.key,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = sem.cyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = node.formattedValue,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (idx < batterySysfsNodes.lastIndex) {
                                HorizontalDivider(color = sem.border.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthSpecRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HealthSpecDivider(borderColor: Color) {
    HorizontalDivider(color = borderColor.copy(alpha = 0.4f))
}

@Composable
private fun HealthTierRow(
    range: String,
    desc: String,
    accent: Color
) {
    val sem = LocalTelemetryColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = range,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                modifier = Modifier.width(86.dp)
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HealthTipItem(text: String) {
    val sem = LocalTelemetryColors.current
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(sem.emerald)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
    }
}
