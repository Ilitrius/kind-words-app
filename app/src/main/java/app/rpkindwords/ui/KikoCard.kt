package app.rpkindwords.ui

import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.rpkindwords.R
import app.rpkindwords.data.KikoEntity
import app.rpkindwords.data.KikoRules

/** Kiko-Karte: Wachstumsanzeige und sanftes Atmen. Platzhalter-Vektor, später gegen die freigegebene Grafik tauschbar. */
@Composable
fun KikoCard(state: KikoEntity, modifier: Modifier = Modifier) {
    val progress = KikoRules.progress(state.level, state.xp)
    val levelText = stringResource(R.string.kiko_level, state.level + 1, KikoRules.maxLevel + 1)
    val description = stringResource(R.string.kiko_description, levelText)
    Card(modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(16.dp).semantics(mergeDescendants = true) { contentDescription = description },
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            KikoGecko(state.level)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.kiko_title), style = MaterialTheme.typography.titleMedium)
                Text(levelText, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                if (state.level < KikoRules.maxLevel) {
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    Text(stringResource(R.string.kiko_hint), style = MaterialTheme.typography.bodySmall)
                    if (state.streakDays > 0) {
                        Text(
                            stringResource(R.string.kiko_streak, state.streakDays, KikoRules.STREAK_DAYS),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    Text(stringResource(R.string.kiko_max), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun KikoGecko(level: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val animate = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f
    }
    val breathe = if (animate) {
        rememberInfiniteTransition(label = "kikoBreath").animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "kikoBreathValue",
        ).value
    } else 0f
    val body = MaterialTheme.colorScheme.primary
    val belly = MaterialTheme.colorScheme.primaryContainer
    // Größe wächst mit der Stufe: 55 % bis 100 %.
    val grow = 0.55f + 0.45f * level / KikoRules.maxLevel
    Canvas(modifier.size(88.dp)) { drawGecko(body, belly, grow * (1f + 0.03f * breathe)) }
}

private fun DrawScope.drawGecko(body: Color, belly: Color, scale: Float) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.62f)
    fun p(x: Float, y: Float) = Offset(c.x + x * w * scale, c.y + y * h * scale)
    // Schwanz
    drawLine(body, p(-0.15f, 0.05f), p(-0.42f, 0.2f), strokeWidth = 7f * scale * density / 2, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    // Beine
    for ((x, y) in listOf(-0.18f to 0.18f, 0.18f to 0.18f, -0.2f to -0.18f, 0.2f to -0.18f)) {
        drawLine(body, p(x * 0.6f, y * 0.4f), p(x, y), strokeWidth = 5f * scale * density / 2, cap = androidx.compose.ui.graphics.StrokeCap.Round)
    }
    // Körper, Bauch, Kopf
    drawOval(body, p(-0.22f, -0.2f), Size(0.44f * w * scale, 0.42f * h * scale))
    drawOval(belly, p(-0.12f, -0.1f), Size(0.24f * w * scale, 0.26f * h * scale))
    drawCircle(body, 0.16f * w * scale, p(0f, -0.3f))
    // Augen und Lächeln
    drawCircle(Color.White, 0.045f * w * scale, p(-0.07f, -0.34f))
    drawCircle(Color.White, 0.045f * w * scale, p(0.07f, -0.34f))
    drawCircle(Color.Black, 0.022f * w * scale, p(-0.07f, -0.34f))
    drawCircle(Color.Black, 0.022f * w * scale, p(0.07f, -0.34f))
    drawArc(
        Color.Black, 20f, 140f, false, p(-0.06f, -0.3f), Size(0.12f * w * scale, 0.07f * h * scale),
        style = Stroke(width = 2f * density / 2),
    )
}
