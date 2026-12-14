package app.rpkindwords.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import android.app.Activity
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.pm.PackageInfoCompat
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.rpkindwords.MainViewModel
import app.rpkindwords.R
import app.rpkindwords.data.BackupCodec
import app.rpkindwords.reminder.NotificationHelper
import app.rpkindwords.reminder.ReminderMode
import app.rpkindwords.reminder.ReminderPlanner
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

private const val MAX_FIXED_TIMES = 6

private sealed interface PickTarget {
    data object WindowStart : PickTarget
    data object WindowEnd : PickTarget
    data class Fixed(val index: Int) : PickTarget
    data object NewFixed : PickTarget
}

/** Uhrzeit in der gewählten App-Sprache (nicht in der JVM-Standardsprache). */
private fun fmt(min: Int, locale: Locale): String =
    LocalTime.of(min / 60, min % 60).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale))

/** Play-Store-App bevorzugt, sonst Webseite; false, wenn beides nicht geht (z. B. Emulator ohne Play Store und ohne Browser). */
private fun openRate(context: Context, marketUrl: String, webUrl: String): Boolean {
    for (url in listOf(marketUrl, webUrl)) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        } catch (_: Exception) {
        }
    }
    return false
}

internal fun sendFeedback(context: Context, email: String, subject: String, body: String? = null): Boolean = try {
    context.startActivity(
        Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
            .putExtra(Intent.EXTRA_EMAIL, arrayOf(email))
            .putExtra(Intent.EXTRA_SUBJECT, subject)
            .also { if (body != null) it.putExtra(Intent.EXTRA_TEXT, body) }
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
    true
} catch (_: Exception) {
    false
}

private fun openNotificationSettings(context: Context) {
    context.startActivity(
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
fun SettingsScreen(vm: MainViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val appLocale = LocalConfiguration.current.locales[0]
    val s by vm.reminder.collectAsStateWithLifecycle()
    val langOverride by vm.languageOverride.collectAsStateWithLifecycle()
    var permissionDenied by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    var picking by remember { mutableStateOf<PickTarget?>(null) }
    LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose { } }
    @Suppress("UNUSED_EXPRESSION") tick // bei jedem Wiederkehren in die App neu prüfen
    val canPost = NotificationHelper.canPost(context)

    val scope = rememberCoroutineScope()
    val changeLanguage: (String?) -> Unit = { lang ->
        scope.launch {
            vm.setContentLanguage(lang)
            (context as? Activity)?.recreate() // lädt alle Texte in der neuen Sprache
        }
    }

    val backupFile = "kindwords-backup.json"
    val exportDone = stringResource(R.string.backup_export_done)
    val exportFailed = stringResource(R.string.backup_export_failed)
    val importInvalid = stringResource(R.string.backup_import_invalid)
    val resources = LocalResources.current
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = runCatching {
                val json = vm.exportBackup()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
            }.isSuccess
            Toast.makeText(context, if (ok) exportDone else exportFailed, Toast.LENGTH_LONG).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val json = runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)!!.use { BackupCodec.readLimited(it) }
                }
            }.getOrNull()
            val result = json?.let { vm.importBackup(it) }
            if (result == null) {
                Toast.makeText(context, importInvalid, Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(context, resources.getString(R.string.backup_import_done, result.first, result.second), Toast.LENGTH_LONG).show()
                (context as? Activity)?.recreate() // Sprache aus dem Backup übernehmen
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionDenied = !granted
        if (granted) vm.updateReminder { it.copy(enabled = true) }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle(R.string.nav_settings)

        SectionTitle(R.string.settings_reminders)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.reminders_enable), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = s.enabled, onCheckedChange = { on ->
                if (on && Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canPost(context)) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    permissionDenied = false
                    vm.updateReminder { it.copy(enabled = on) }
                }
            })
        }
        Text(stringResource(R.string.reminders_permission_info), style = MaterialTheme.typography.bodyMedium)
        if ((permissionDenied || s.enabled) && !canPost) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.reminders_permission_denied), color = MaterialTheme.colorScheme.onErrorContainer)
                    OutlinedButton(onClick = { openNotificationSettings(context) }) { Text(stringResource(R.string.open_notification_settings)) }
                }
            }
        }

        if (s.enabled) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = s.mode == ReminderMode.RANDOM, onClick = { vm.updateReminder { it.copy(mode = ReminderMode.RANDOM) } }, label = { Text(stringResource(R.string.mode_random)) })
                FilterChip(selected = s.mode == ReminderMode.FIXED, onClick = { vm.updateReminder { it.copy(mode = ReminderMode.FIXED) } }, label = { Text(stringResource(R.string.mode_fixed)) })
            }
            if (s.mode == ReminderMode.RANDOM) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (n in ReminderPlanner.MIN_PER_DAY..ReminderPlanner.MAX_PER_DAY) {
                        FilterChip(
                            selected = s.perDay == n,
                            onClick = { vm.updateReminder { it.copy(perDay = n) } },
                            label = { Text(pluralStringResource(R.plurals.times_per_day, n, n)) },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.window_from))
                    FilledTonalButton(onClick = { picking = PickTarget.WindowStart }) { Text(fmt(s.windowStartMin, appLocale)) }
                    Text(stringResource(R.string.window_to))
                    FilledTonalButton(onClick = { picking = PickTarget.WindowEnd }) { Text(fmt(s.windowEndMin, appLocale)) }
                }
            } else {
                s.fixedTimesMin.forEachIndexed { i, m ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { picking = PickTarget.Fixed(i) }) { Text(fmt(m, appLocale)) }
                        IconButton(onClick = { vm.updateReminder { it.copy(fixedTimesMin = it.fixedTimesMin.filterIndexed { j, _ -> j != i }) } }) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.time_remove, fmt(m, appLocale)))
                        }
                    }
                }
                if (s.fixedTimesMin.size < MAX_FIXED_TIMES) {
                    OutlinedButton(onClick = { picking = PickTarget.NewFixed }) { Text(stringResource(R.string.time_add)) }
                }
            }
            Text(stringResource(R.string.reminders_days), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (d in DayOfWeek.entries) {
                    FilterChip(
                        selected = d in s.days,
                        onClick = { vm.updateReminder { it.copy(days = if (d in it.days) it.days - d else it.days + d) } },
                        label = { Text(d.getDisplayName(TextStyle.SHORT, appLocale)) },
                    )
                }
            }
        }

        HorizontalDivider()
        SectionTitle(R.string.settings_language)
        Text(stringResource(R.string.settings_language_info), style = MaterialTheme.typography.bodyMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = langOverride == null, onClick = { changeLanguage(null) }, label = { Text(stringResource(R.string.lang_system)) })
            FilterChip(selected = langOverride == "de", onClick = { changeLanguage("de") }, label = { Text(stringResource(R.string.lang_de)) })
            FilterChip(selected = langOverride == "en", onClick = { changeLanguage("en") }, label = { Text(stringResource(R.string.lang_en)) })
        }

        HorizontalDivider()
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.feedback_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.feedback_text), style = MaterialTheme.typography.bodyMedium)
                val marketUrl = stringResource(R.string.rate_url_market)
                val webUrl = stringResource(R.string.rate_url_web)
                val email = stringResource(R.string.feedback_email)
                val version = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
                val subject = stringResource(R.string.feedback_subject, version)
                val rateError = stringResource(R.string.rate_error)
                val feedbackError = stringResource(R.string.feedback_error)
                val discordUrl = stringResource(R.string.discord_url)
                val discordError = stringResource(R.string.discord_error)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = {
                        if (!openRate(context, marketUrl, webUrl)) Toast.makeText(context, rateError, Toast.LENGTH_SHORT).show()
                    }) { Text(stringResource(R.string.rate_button)) }
                    OutlinedButton(onClick = {
                        if (!sendFeedback(context, email, subject)) Toast.makeText(context, feedbackError, Toast.LENGTH_SHORT).show()
                    }) { Text(stringResource(R.string.feedback_button)) }
                    OutlinedButton(onClick = {
                        if (!openRate(context, discordUrl, discordUrl)) Toast.makeText(context, discordError, Toast.LENGTH_SHORT).show()
                    }) { Text(stringResource(R.string.discord_button)) }
                }
            }
        }

        HorizontalDivider()
        SectionTitle(R.string.speech_title)
        Text(stringResource(R.string.speech_text), style = MaterialTheme.typography.bodyMedium)
        val speechRate by vm.speechRate.collectAsStateWithLifecycle()
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = speechRate == 70, onClick = { vm.setSpeechRate(70) }, label = { Text(stringResource(R.string.speech_rate_slower)) })
            FilterChip(selected = speechRate == 80, onClick = { vm.setSpeechRate(80) }, label = { Text(stringResource(R.string.speech_rate_slow)) })
            FilterChip(selected = speechRate == 100, onClick = { vm.setSpeechRate(100) }, label = { Text(stringResource(R.string.speech_rate_normal)) })
        }
        val uiLang = langOverride ?: appLocale.language
        TranslationSettings(vm, uiLang)
        val translation by vm.translationPrefs.collectAsStateWithLifecycle()
        val speechLang = if (translation.active) translation.target.orEmpty() else uiLang
        var voices by remember(speechLang) { mutableStateOf(emptyList<String>()) }
        LaunchedEffect(speechLang) { vm.loadVoices(speechLang) { voices = it } }
        val selectedVoice by remember(speechLang) { vm.voiceFlow(speechLang) }.collectAsStateWithLifecycle(initialValue = null)
        if (voices.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedVoice == null, onClick = { vm.setVoice(speechLang, null) }, label = { Text(stringResource(R.string.speech_voice_default)) })
                voices.forEachIndexed { i, name ->
                    FilterChip(selected = selectedVoice == name, onClick = { vm.setVoice(speechLang, name) }, label = { Text(stringResource(R.string.speech_voice_n, i + 1)) })
                }
            }
        }
        val sample = stringResource(R.string.speech_sample)
        OutlinedButton(onClick = { vm.speakSample(sample, uiLang) }) { Text(stringResource(R.string.speech_listen)) }
        val voiceContext = androidx.compose.ui.platform.LocalContext.current
        if (voices.isEmpty()) Text(stringResource(R.string.speech_no_voices_hint), style = MaterialTheme.typography.bodyMedium)
        OutlinedButton(onClick = { app.rpkindwords.speech.VoiceSetup.open(voiceContext) }) { Text(stringResource(R.string.speech_open_tts_settings)) }

        val donateUrl = stringResource(R.string.donate_url)
        if (donateUrl.startsWith("https://")) {
            HorizontalDivider()
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.donate_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.donate_text), style = MaterialTheme.typography.bodyMedium)
                    val error = stringResource(R.string.donate_error)
                    FilledTonalButton(onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, donateUrl.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        } catch (_: Exception) {
                            Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                        }
                    }) { Text(stringResource(R.string.donate_button)) }
                }
            }
        }

        HorizontalDivider()
        SectionTitle(R.string.backup_title)
        Text(stringResource(R.string.backup_text), style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { exportLauncher.launch(backupFile) }) { Text(stringResource(R.string.backup_export)) }
            OutlinedButton(onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) }) { Text(stringResource(R.string.backup_import)) }
        }

        HorizontalDivider()
        val ads = (context.applicationContext as app.rpkindwords.KindWordsApp).ads
        val adsPrivacyRequired by ads.privacyOptionsRequired.collectAsStateWithLifecycle()
        if (adsPrivacyRequired) {
            TextButton(onClick = { (context as? Activity)?.let { ads.showPrivacyOptions(it) } }) {
                Text(stringResource(R.string.ads_privacy_options))
            }
        }
        val privacyUrl = stringResource(R.string.privacy_url)
        val privacyError = stringResource(R.string.donate_error)
        TextButton(onClick = {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, privacyUrl.toUri()).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Exception) {
                Toast.makeText(context, privacyError, Toast.LENGTH_SHORT).show()
            }
        }) { Text(stringResource(R.string.privacy_link)) }

        val packageInfo = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0) }
        val versionText = stringResource(
            R.string.settings_version,
            packageInfo.versionName.orEmpty(),
            PackageInfoCompat.getLongVersionCode(packageInfo),
        )
        Text(versionText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    picking?.let { target ->
        val initial = when (target) {
            PickTarget.WindowStart -> s.windowStartMin
            PickTarget.WindowEnd -> s.windowEndMin
            is PickTarget.Fixed -> s.fixedTimesMin.getOrElse(target.index) { 18 * 60 }
            PickTarget.NewFixed -> 18 * 60
        }
        TimeDialog(initial, onDismiss = { picking = null }) { m ->
            picking = null
            vm.updateReminder { cur ->
                when (target) {
                    PickTarget.WindowStart -> cur.copy(windowStartMin = m, windowEndMin = maxOf(cur.windowEndMin, m + 30).coerceAtMost(1439))
                    PickTarget.WindowEnd -> cur.copy(windowEndMin = maxOf(m, cur.windowStartMin + 30).coerceAtMost(1439))
                    is PickTarget.Fixed -> cur.copy(fixedTimesMin = cur.fixedTimesMin.toMutableList().also { if (target.index in it.indices) it[target.index] = m }.distinct().sorted())
                    PickTarget.NewFixed -> cur.copy(fixedTimesMin = (cur.fixedTimesMin + m).distinct().sorted())
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(res: Int) {
    Text(stringResource(res), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeDialog(initialMin: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    val context = LocalContext.current
    val state = rememberTimePickerState(initialMin / 60, initialMin % 60, DateFormat.is24HourFormat(context))
    AlertDialog(
        onDismissRequest = onDismiss,
        text = { TimePicker(state) },
        confirmButton = { TextButton(onClick = { onConfirm(state.hour * 60 + state.minute) }) { Text(stringResource(R.string.action_ok)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}
