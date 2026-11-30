package com.mangareader.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.mangareader.app.R
import com.mangareader.app.data.feedback.CrashLog
import com.mangareader.app.data.feedback.FeedbackConfig
import com.mangareader.app.data.feedback.FeedbackReport
import com.mangareader.app.data.feedback.FeedbackSender
import com.mangareader.app.ui.components.MangaBackTopBar
import com.mangareader.app.ui.components.halftoneEdge
import java.text.DateFormat
import java.util.Date

/**
 * Feedback do usuário: abre uma nova issue no GitHub ou o app de e-mail, já com o texto preparado.
 * Nada é enviado pelo Madoe (o app não usa a internet); o usuário vê tudo e envia por conta própria.
 */
@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val info = remember { FeedbackSender.deviceInfo(context) }
    val crash = remember { CrashLog.read(context) }
    var note by rememberSaveable { mutableStateOf("") }
    var includeInfo by rememberSaveable { mutableStateOf(true) }
    var includeCrash by rememberSaveable { mutableStateOf(true) }
    var showPreview by rememberSaveable { mutableStateOf(false) }
    var githubFailed by rememberSaveable { mutableStateOf(false) }
    var emailFailed by rememberSaveable { mutableStateOf(false) }

    val deviceInfo = if (includeInfo) info else null
    val crashTrace = if (includeCrash) crash?.trace else null
    val subject = stringResource(R.string.feedback_subject, info.appVersion)
    val body = remember(note, includeInfo, includeCrash) { FeedbackReport.body(deviceInfo, note, crashTrace) }
    val crashDate = remember(crash) {
        crash?.let { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it.timeMillis)) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .halftoneEdge(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
    ) {
        MangaBackTopBar(title = stringResource(R.string.feedback_title), onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.feedback_intro), style = MaterialTheme.typography.bodyMedium)

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(FeedbackReport.MAX_NOTE_CHARS) },
                label = { Text(stringResource(R.string.feedback_note_label)) },
                placeholder = { Text(stringResource(R.string.feedback_note_placeholder)) },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            OptionRow(
                checked = includeInfo,
                onChange = { includeInfo = it },
                title = stringResource(R.string.feedback_include_info),
                detail = stringResource(R.string.feedback_include_info_detail),
            )
            if (crash != null && crashDate != null) {
                OptionRow(
                    checked = includeCrash,
                    onChange = { includeCrash = it },
                    title = stringResource(R.string.feedback_include_crash),
                    detail = stringResource(R.string.feedback_include_crash_detail, crashDate),
                )
            }

            TextButton(onClick = { showPreview = !showPreview }) {
                Text(stringResource(if (showPreview) R.string.feedback_preview_hide else R.string.feedback_preview_show))
            }
            if (showPreview) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SelectionContainer {
                        Text(
                            body,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val url = FeedbackReport.issueUrl(subject, deviceInfo, note, crashTrace)
                    githubFailed = !FeedbackSender.openUrl(context, url)
                    if (!githubFailed && crashTrace != null) CrashLog.clear(context)
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.feedback_send_github)) }
            Text(
                stringResource(R.string.feedback_github_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (githubFailed) {
                Text(
                    stringResource(R.string.feedback_error_github),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            OutlinedButton(
                onClick = {
                    emailFailed = !FeedbackSender.sendEmail(context, subject, body)
                    if (!emailFailed && crashTrace != null) CrashLog.clear(context)
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text(stringResource(R.string.feedback_send_email)) }
            if (emailFailed) {
                SelectionContainer {
                    Text(
                        stringResource(R.string.feedback_error_email, FeedbackConfig.EMAIL),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun OptionRow(checked: Boolean, onChange: (Boolean) -> Unit, title: String, detail: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(value = checked, onValueChange = onChange, role = Role.Checkbox),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
