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
 * Monta o texto do relatório e o endereço de uma nova issue no GitHub. Não usa nada do Android, então
 * dá para testar na JVM. Os títulos do texto são bilíngues porque o relatório é lido por quem cuida do
 * projeto, qualquer que seja o idioma do usuário.
 */
object FeedbackReport {
    /** O GitHub recusa endereços muito longos; deixamos uma folga. */
    const val MAX_URL_LENGTH = 7000
    const val MAX_NOTE_CHARS = 2000
    const val MAX_CRASH_CHARS = 3500
    const val MAX_CRASH_LINES = 40

    private val uriPattern = Regex("(?i)\\b(content|file)://\\S+")
    private val pathPattern = Regex("/(storage|sdcard|data|mnt)/\\S+")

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
    fun body(info: DeviceInfo?, note: String, crash: String?): String = buildString {
        appendLine("## O que aconteceu? / What happened?")
        appendLine(note.trim().take(MAX_NOTE_CHARS))
        appendLine()
        appendLine("## Como repetir? / How to reproduce?")
        appendLine()
        if (info != null) {
            appendLine()
            appendLine("## Informações / Info")
            appendLine("- App: Madoe ${info.appVersion} (${info.versionCode})")
            appendLine("- Android: ${info.androidRelease} (API ${info.sdk})")
            appendLine("- Device: ${info.manufacturer} ${info.model}")
            appendLine("- Language: ${info.locale}")
        }
        if (!crash.isNullOrBlank()) {
            appendLine()
            appendLine("## Último fechamento inesperado / Last crash")
            appendLine("```")
            appendLine(sanitizeCrash(crash))
            appendLine("```")
        }
    }

    /** Endereço que abre o formulário de nova issue com título e texto já preenchidos. */
    fun issueUrl(title: String, info: DeviceInfo?, note: String, crash: String?): String {
        var trace = crash?.let(::sanitizeCrash)?.takeIf { it.isNotBlank() }
        var text = note.trim().take(MAX_NOTE_CHARS)
        var url = build(title, body(info, text, trace))
        // Se passar do limite, encurta primeiro o registro do erro e só depois o texto do usuário.
        while (url.length > MAX_URL_LENGTH) {
            val t = trace
            if (t != null) {
                trace = if (t.length <= 300) null else t.take(t.length * 3 / 4)
            } else if (text.isNotEmpty()) {
                text = text.take(text.length * 3 / 4)
            } else {
                break
            }
            url = build(title, body(info, text, trace))
        }
        return url
    }

    private fun build(title: String, body: String) =
        "${FeedbackConfig.ISSUES_NEW_URL}?title=${encode(title)}&body=${encode(body)}"

    // A issue entende %20 em qualquer lugar; o "+" do URLEncoder só vale como espaço em consultas.
    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8").replace("+", "%20")
}
