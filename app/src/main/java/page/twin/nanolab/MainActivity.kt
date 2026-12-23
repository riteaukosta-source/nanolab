package page.twin.nanolab

import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Violet = Color(0xFF8B7CFF)
private val Cyan = Color(0xFF22D3EE)
private val Ink = Color(0xFF07070C)
private val CardColor = Color(0xFF12121B)
private val LineColor = Color(0xFF262634)
private val Muted = Color(0xFF9A9AB0)
private val Good = Color(0xFF34D399)
private val Bad = Color(0xFFF87171)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NanoLab(this) }
    }
}

private fun versionOf(ctx: Context, pkg: String): String? = try {
    val info = if (Build.VERSION.SDK_INT >= 33) {
        ctx.packageManager.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        ctx.packageManager.getPackageInfo(pkg, 0)
    }
    info.versionName
} catch (e: Exception) {
    null
}

private fun totalRamGb(ctx: Context): Double {
    val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    val mi = ActivityManager.MemoryInfo()
    am.getMemoryInfo(mi)
    return mi.totalMem / 1073741824.0
}

@Composable
private fun NanoLab(ctx: Context) {
    val aicore = remember { versionOf(ctx, "com.google.android.aicore") }
    val gms = remember { versionOf(ctx, "com.google.android.gms") }
    val ram = remember { totalRamGb(ctx) }
    val sdk = Build.VERSION.SDK_INT
    val tags = Build.TAGS ?: ""
    val locked = tags.contains("release-keys")

    val checks = listOf(
        Triple("AICore installé", aicore != null, aicore ?: "application absente"),
        Triple("Android 14 ou plus", sdk >= 34, "API " + sdk),
        Triple("Mémoire suffisante", ram >= 7.5, String.format("%.1f Go", ram)),
        Triple("Bootloader verrouillé", locked, if (locked) "build release" else "build " + tags),
        Triple("Google Play services", gms != null, gms ?: "absent")
    )
    val passed = checks.count { it.second }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                background = Ink,
                surface = CardColor,
                primary = Violet,
                onPrimary = Color.White,
                onSurface = Color(0xFFEDEDF5)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF161233), Color(0xFF0A0916), Ink)
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 34.dp, bottom = 30.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Nano Lab", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Diagnostic AICore et Gemini Nano sur appareil non certifié",
                    color = Muted,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF241B4D), Color(0xFF141226))
                            )
                        )
                        .border(1.dp, Color(0xFF3A2E6E), RoundedCornerShape(26.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (aicore != null) Good else Bad)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                if (aicore != null) "AICore détecté" else "AICore absent",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (aicore != null) {
                                "Le service est présent. Le modèle reste provisionné côté Google, selon le catalogue de l'appareil."
                            } else {
                                "Sans application AICore, aucun modèle Nano ne peut être chargé, même en sideload."
                            },
                            color = Color(0xFFCFC9F5),
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "" + passed + " / " + checks.size + " conditions remplies",
                            color = Cyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Block("Appareil") {
                    Spec("Modèle", Build.MANUFACTURER + " " + Build.MODEL)
                    Spec("Build", Build.DISPLAY ?: "-")
                    Spec("Noyau", System.getProperty("os.version") ?: "-")
                    Spec("Android", Build.VERSION.RELEASE + " / API " + sdk)
                }

                Block("AICore") {
                    Spec("Version", aicore ?: "non installée")
                    Spec("Play services", gms ?: "absent")
                    Spec("Mémoire", String.format("%.1f Go", ram))
                    Spec("Attestation", if (locked) "build signé" else "non conforme")
                }

                Block("Vérifications") {
                    checks.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (item.second) Good else Bad)
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(item.first, color = Color(0xFFEDEDF5), fontSize = 14.sp)
                            Spacer(Modifier.weight(1f))
                            Text(item.third, color = Muted, fontSize = 12.sp)
                        }
                    }
                }

                Block("Codes d'erreur") {
                    Code("601", "Modèle non disponible pour cet appareil.")
                    Code("606", "Fonction absente du catalogue AICore.")
                    Code("636", "Le canal demandé ne correspond pas au modèle provisionné.")
                    Code("-101", "Téléchargement du modèle interrompu.")
                }

                Text(
                    "Le canal Preview s'obtient en rejoignant la bêta d'AICore sur le Play Store, puis en sélectionnant ce canal dans l'app cliente.",
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun Block(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(CardColor)
            .border(1.dp, LineColor, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Text(
            title.uppercase(),
            color = Violet,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun Spec(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, color = Muted, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Text(value, color = Color(0xFFEDEDF5), fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Code(code: String, text: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(
            code,
            color = Cyan,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(58.dp)
        )
        Text(text, color = Color(0xFFCFCFDD), fontSize = 13.sp)
    }
}
