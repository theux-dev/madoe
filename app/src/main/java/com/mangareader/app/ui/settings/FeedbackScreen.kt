package com.mangareader.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mangareader.app.R
import com.mangareader.app.data.feedback.CrashLog
import com.mangareader.app.data.feedback.FeedbackConfig
import com.mangareader.app.data.feedback.FeedbackKind
import com.mangareader.app.data.feedback.FeedbackReport
import com.mangareader.app.data.feedback.FeedbackSender
import com.mangareader.app.ui.components.MangaBackTopBar
import com.mangareader.app.ui.components.halftoneEdge
import java.text.DateFormat
import java.util.Date

/**
 * Feedback do usuário: o texto escrito aqui vira uma mensagem completa, mostrada na tela do jeito que
 * será enviada, e os botões abrem uma nova issue no GitHub ou o app de e-mail com ela já pronta.
 * Nada é enviado pelo Madoe (o app não usa a internet); o usuário revisa e envia por conta própria.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeedbackScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val info = remember { FeedbackSender.deviceInfo(context) }
    val crash = remember { CrashLog.read(context) }
    var kind by rememberSaveable { mutableStateOf(FeedbackKind.PROBLEM) }
    var note by rememberSaveable { mutableStateOf("") }
    var steps by rememberSaveable { mutableStateOf("") }
    var includeInfo by rememberSaveable { mutableStateOf(true) }
    var includeCrash by rememberSaveable { mutableStateOf(true) }
    var showPreview by rememberSaveable { mutableStateOf(true) }
    var githubFailed by rememberSaveable { mutableStateOf(false) }
    var emailFailed by rememberSaveable { mutableStateOf(false) }

    // Estas funções leem o estado no instante em que são chamadas: o que vai para o GitHub ou para o
    // e-mail é sempre exatamente o que está na tela, inclusive no momento do toque no botão.
    fun currentInfo() = if (includeInfo) info else null
    fun currentCrash() = if (includeCrash) crash?.trace else null
    fun currentTitle() = FeedbackReport.title(kind, currentInfo(), note, currentCrash() != null)
    fun currentBody() = FeedbackReport.body(kind, currentInfo(), note, steps, currentCrash())

    val canSend = FeedbackReport.canSend(note, currentCrash() != null)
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

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FeedbackKind.entries.forEach { option ->
                    FilterChip(
                        selected = kind == option,
                        onClick = { kind = option },
                        label = { Text(stringResource(kindLabel(option))) },
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(FeedbackReport.MAX_NOTE_CHARS) },
                label = { Text(stringResource(noteLabel(kind))) },
                placeholder = { Text(stringResource(notePlaceholder(kind))) },
                supportingText = { if (!canSend) Text(stringResource(R.string.feedback_note_required)) },
                minLines = 4,
                modifier = Modifier.fillMaxWidth(),
            )

            if (kind == FeedbackKind.PROBLEM) {
                OutlinedTextField(
                    value = steps,
                    onValueChange = { steps = it.take(FeedbackReport.MAX_NOTE_CHARS) },
                    label = { Text(stringResource(R.string.feedback_steps_label)) },
                    placeholder = { Text(stringResource(R.string.feedback_steps_placeholder)) },
                    supportingText = { Text(stringResource(R.string.feedback_steps_hint)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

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

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            stringResource(R.string.feedback_preview_title),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { showPreview = !showPreview }) {
                            Text(stringResource(if (showPreview) R.string.feedback_preview_hide else R.string.feedback_preview_show))
                        }
                    }
                    if (showPreview) {
                        SelectionContainer {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    currentTitle(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    currentBody(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        }
                    }
                }
            }

            Button(
                enabled = canSend,
                onClick = {
                    val url = FeedbackReport.issueUrl(kind, currentInfo(), note, steps, currentCrash())
                    val hadCrash = currentCrash() != null
                    githubFailed = !FeedbackSender.openUrl(context, url)
                    if (!githubFailed && hadCrash) CrashLog.clear(context)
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
                enabled = canSend,
                onClick = {
                    val hadCrash = currentCrash() != null
                    emailFailed = !FeedbackSender.sendEmail(context, currentTitle(), currentBody())
                    if (!emailFailed && hadCrash) CrashLog.clear(context)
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

private fun kindLabel(kind: FeedbackKind): Int = when (kind) {
    FeedbackKind.PROBLEM -> R.string.feedback_kind_problem
    FeedbackKind.SUGGESTION -> R.string.feedback_kind_suggestion
    FeedbackKind.OTHER -> R.string.feedback_kind_other
}

private fun noteLabel(kind: FeedbackKind): Int = when (kind) {
    FeedbackKind.PROBLEM -> R.string.feedback_note_label_problem
    FeedbackKind.SUGGESTION -> R.string.feedback_note_label_suggestion
    FeedbackKind.OTHER -> R.string.feedback_note_label_other
}

private fun notePlaceholder(kind: FeedbackKind): Int = when (kind) {
    FeedbackKind.PROBLEM -> R.string.feedback_note_placeholder_problem
    FeedbackKind.SUGGESTION -> R.string.feedback_note_placeholder_suggestion
    FeedbackKind.OTHER -> R.string.feedback_note_placeholder_other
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
