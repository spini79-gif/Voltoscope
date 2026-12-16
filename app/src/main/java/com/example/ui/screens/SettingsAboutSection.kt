package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.telemetry.RootState
import com.example.ui.TelemetryUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TelemetryCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalTelemetryColors
import java.util.Calendar

/**
 * Dedicated About section inside Settings displaying VoltScope's identity,
 * app description, developer attribution (ef1x), build info, and copyright notice.
 */
@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.settingsAboutItems(
    uiState: TelemetryUiState
) {
    val currentYear = Calendar.getInstance().get(Calendar.YEAR).coerceAtLeast(2026)

    // 1. App Identity & Description Card
    item(key = "about_app_card") {
        val sem = LocalTelemetryColors.current
        TelemetryCard(
            accentGlow = sem.pillAccent,
            modifier = Modifier.testTag("about_app_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = sem.pillAccent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, sem.pillAccent.copy(alpha = 0.45f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ElectricBolt,
                            contentDescription = "Logo VoltScope",
                            tint = sem.pillAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "VoltScope",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        StatusPillBadge(
                            label = "v${BuildConfig.VERSION_NAME}",
                            color = sem.emerald
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Sprzętowa telemetria baterii i laboratorium zasilania",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = sem.border.copy(alpha = 0.45f))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "O aplikacji VoltScope",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "VoltScope to precyzyjne narzędzie do telemetrii baterii i diagnostyki zasilania dla systemu Android, stworzone dla entuzjastów oraz zrootowanych urządzeń. Rejestruje w czasie rzeczywistym napięcie, natężenie prądu, moc, temperaturę oraz pojemność ogniwa, śledzi zużycie energii przez aplikacje i wakelocki, archiwizuje interaktywne wykresy sesji ładowania i rozładowywania z automatycznym wznawianiem po restarcie, a także oferuje inteligentne alerty oraz opcjonalną kontrolę limitów ładowania z uprawnieniami root.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AboutFeatureTag("Pomiar mocy na żywo")
                AboutFeatureTag("Root Sysfs i jądro")
                AboutFeatureTag("Wykresy sesji")
                AboutFeatureTag("Inteligentne limity ładowania")
                AboutFeatureTag("Alerty baterii")
            }
        }
    }

    // 2. Developer & Build Information Card
    item(key = "about_developer_card") {
        val sem = LocalTelemetryColors.current
        val runtimeMode = when (uiState.rootInfo.state) {
            RootState.GRANTED -> "Root (${uiState.rootInfo.suVersion.ifBlank { "Superuser" }})"
            RootState.CHECKING -> "Sprawdzanie roota…"
            RootState.UNAVAILABLE -> "Standardowe API Androida"
        }

        TelemetryCard(modifier = Modifier.testTag("about_developer_card")) {
            SectionHeader(
                title = "Autor i informacje o kompilacji",
                subtitle = "Autorstwo i środowisko uruchomieniowe",
                icon = Icons.Filled.Code,
                accentColor = sem.cyan
            )

            Spacer(modifier = Modifier.height(14.dp))

            AboutInfoRow(label = "Autor", value = "ef1x", emphasize = true)
            HorizontalDivider(
                color = sem.border.copy(alpha = 0.35f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            AboutInfoRow(
                label = "Wersja",
                value = "${BuildConfig.VERSION_NAME} (Kompilacja ${BuildConfig.VERSION_CODE})"
            )
            HorizontalDivider(
                color = sem.border.copy(alpha = 0.35f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            AboutInfoRow(label = "Pakiet", value = BuildConfig.APPLICATION_ID)
            HorizontalDivider(
                color = sem.border.copy(alpha = 0.35f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            AboutInfoRow(
                label = "Platforma",
                value = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
            )
            HorizontalDivider(
                color = sem.border.copy(alpha = 0.35f),
                modifier = Modifier.padding(vertical = 8.dp)
            )
            AboutInfoRow(label = "Tryb telemetrii", value = runtimeMode)
        }
    }

    // 3. Copyrights & Legal Card
    item(key = "about_copyright_card") {
        val sem = LocalTelemetryColors.current
        TelemetryCard(modifier = Modifier.testTag("about_copyright_card")) {
            SectionHeader(
                title = "Prawa autorskie i informacje prawne",
                subtitle = "Własność i atrybucja oprogramowania",
                icon = Icons.Filled.Copyright,
                accentColor = sem.amber
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(sem.surfaceElevated.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = sem.amber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "© $currentYear ef1x. Wszelkie prawa zastrzeżone.",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Nazwa VoltScope, projekt interfejsu oraz architektura telemetrii zostały opracowane i są rozwijane przez ef1x.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Zbudowano przy użyciu Kotlin, Jetpack Compose, Material Design 3, AndroidX Room oraz DataStore. Odczyty sprzętowe odzwierciedlają wartości raportowane przez jądro urządzenia i układ kontrolera baterii; opcjonalne funkcje kontroli ładowania root działają wyłącznie na węzłach sysfs włączonych przez użytkownika.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AboutFeatureTag(label: String) {
    val sem = LocalTelemetryColors.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = sem.surfaceElevated,
        border = BorderStroke(1.dp, sem.border.copy(alpha = 0.65f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun AboutInfoRow(
    label: String,
    value: String,
    emphasize: Boolean = false
) {
    val sem = LocalTelemetryColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = if (emphasize) {
                MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                )
            } else {
                MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily)
            },
            color = if (emphasize) sem.cyan else MaterialTheme.colorScheme.onSurface
        )
    }
}
