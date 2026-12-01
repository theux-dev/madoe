package com.mangareader.app.data.feedback

import java.net.URLEncoder

/** Para onde o feedback do usuário vai. */
object FeedbackConfig {
    const val EMAIL = "contatotheusbarbosa@hotmail.com"
    const val ISSUES_NEW_URL = "https://github.com/theux-dev/madoe/issues/new"
}

/** O que a tela de feedback pode anexar sobre o app e o aparelho (só com o consentimento do usuário). */
data class DeviceInfo(
    val appVersion: String,
    val versionCode: Long,
    val androidRelease: String,
    val sdk: Int,
    val manufacturer: String,
    val model: String,
    val locale: String,
)

/**
 * Tipo de mensagem. [tag] vai no começo do título; [githubLabel] é o rótulo pedido à issue (o GitHub só
 * aplica quando quem abre a issue tem permissão no repositório; para os demais ele é ignorado).
 */
enum class FeedbackKind(val tag: String, val githubLabel: String?, val heading: String) {
    PROBLEM("Bug", "bug", "## O que aconteceu? / What happened?"),
    SUGGESTION("Suggestion", "enhancement", "## Sugestão / Suggestion"),
    OTHER("Feedback", null, "## Mensagem / Message"),
}

/**
 * Monta o título, o texto do relatório e o endereço de uma nova issue no GitHub. Não usa nada do
 * Android, então dá para testar na JVM. Os títulos do texto são bilíngues porque o relatório é lido por
 * quem cuida do projeto, qualquer que seja o idioma do usuário. Só entram no texto as partes que o
 * usuário preencheu: a mensagem sai pronta, sem modelos vazios para completar depois.
 */
object FeedbackReport {
    /** O GitHub recusa endereços muito longos; deixamos uma folga. */
    const val MAX_URL_LENGTH = 7000
    const val MAX_NOTE_CHARS = 2000
    const val MAX_TITLE_SUMMARY = 70
    const val MAX_CRASH_CHARS = 3500
    const val MAX_CRASH_LINES = 40

    private const val NO_TEXT = "(sem descrição / no description)"

    private val uriPattern = Regex("(?i)\\b(content|file)://\\S+")
    private val pathPattern = Regex("/(storage|sdcard|data|mnt)/\\S+")

    /** Só vale enviar com uma descrição, ou então com o registro de um fechamento inesperado anexado. */
    fun canSend(note: String, hasCrash: Boolean): Boolean = note.isNotBlank() || hasCrash

    /** Ex.: `[Bug] Madoe 0.2.0: o app não abriu o quadrinho` (a versão só aparece se o usuário a incluir). */
    fun title(kind: FeedbackKind, info: DeviceInfo?, note: String, hasCrash: Boolean = false): String {
        val firstLine = note.lineSequence().map { it.trim() }.firstOrNull { it.isNotEmpty() }
        val summary = when {
            firstLine == null -> if (hasCrash) "unexpected close" else ""
            firstLine.length > MAX_TITLE_SUMMARY -> firstLine.take(MAX_TITLE_SUMMARY).trimEnd() + "…"
            else -> firstLine
        }
        val app = if (info != null) "Madoe ${info.appVersion}" else "Madoe"
        return "[${kind.tag}] $app" + if (summary.isEmpty()) "" else ": $summary"
    }

    /**
     * Prepara o registro de um fechamento inesperado para ser enviado: tira endereços de arquivos
     * (podem conter nomes de quadrinhos ou de pastas pessoais) e limita o tamanho.
     */
    fun sanitizeCrash(raw: String): String {
        val cleaned = raw
            .replace(uriPattern, "<uri>")
            .replace(pathPattern, "<path>")
            .replace("```", "'''")
        val limited = cleaned.lines().take(MAX_CRASH_LINES).joinToString("\n").trim()
        return if (limited.length > MAX_CRASH_CHARS) limited.take(MAX_CRASH_CHARS).trimEnd() + "\n…" else limited
    }

    /** Texto do relatório, em Markdown (o GitHub formata; no e-mail ele continua legível). */
    fun body(kind: FeedbackKind, info: DeviceInfo?, note: String, steps: String, crash: String?): String {
        val sections = mutableListOf<String>()
        sections += kind.heading + "\n" + note.trim().take(MAX_NOTE_CHARS).ifEmpty { NO_TEXT }
        if (kind == FeedbackKind.PROBLEM && steps.isNotBlank()) {
            sections += "## Como repetir? / How to reproduce?\n" + steps.trim().take(MAX_NOTE_CHARS)
        }
        if (info != null) {
            sections += "## Informações / Info\n" +
                "- App: Madoe ${info.appVersion} (${info.versionCode})\n" +
                "- Android: ${info.androidRelease} (API ${info.sdk})\n" +
                "- Device: ${info.manufacturer} ${info.model}\n" +
                "- Language: ${info.locale}"
        }
        if (!crash.isNullOrBlank()) {
            sections += "## Último fechamento inesperado / Last crash\n```\n${sanitizeCrash(crash)}\n```"
        }
        return sections.joinToString("\n\n") + "\n"
    }

    /** Endereço que abre o formulário de nova issue com título, texto e rótulo já preenchidos. */
    fun issueUrl(kind: FeedbackKind, info: DeviceInfo?, note: String, steps: String, crash: String?): String {
        var trace = crash?.let(::sanitizeCrash)?.takeIf { it.isNotBlank() }
        var how = steps.trim().take(MAX_NOTE_CHARS)
        var text = note.trim().take(MAX_NOTE_CHARS)
        fun make() = build(kind, title(kind, info, text, trace != null), body(kind, info, text, how, trace))
        var url = make()
        // Se passar do limite, encurta primeiro o registro do erro, depois os passos e só por último a descrição.
        while (url.length > MAX_URL_LENGTH) {
            val t = trace
            when {
                t != null -> trace = if (t.length <= 300) null else t.take(t.length * 3 / 4)
                how.isNotEmpty() -> how = how.take(how.length * 3 / 4)
                text.isNotEmpty() -> text = text.take(text.length * 3 / 4)
                else -> break
            }
            url = make()
        }
        return url
    }

    private fun build(kind: FeedbackKind, title: String, body: String): String {
        val labels = kind.githubLabel?.let { "&labels=${encode(it)}" }.orEmpty()
        return "${FeedbackConfig.ISSUES_NEW_URL}?title=${encode(title)}&body=${encode(body)}$labels"
    }

    // A issue entende %20 em qualquer lugar; o "+" do URLEncoder só vale como espaço em consultas.
    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
