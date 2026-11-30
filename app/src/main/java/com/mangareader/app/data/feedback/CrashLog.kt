package com.mangareader.app.data.feedback

import android.content.Context
import java.io.File

/** Registro de um fechamento inesperado do app. */
data class CrashRecord(val timeMillis: Long, val trace: String)

/**
 * Guarda no próprio aparelho o registro do último fechamento inesperado, para o usuário poder anexá-lo
 * ao feedback. Nada sai do aparelho sozinho: o arquivo só é lido quando a tela de feedback é aberta.
 */
object CrashLog {
    private const val FILE_NAME = "last_crash.txt"
    private const val MAX_STORED_CHARS = 20_000

    /** Passa a gravar o erro de qualquer falha que derrube o app, e depois deixa o Android seguir. */
    fun install(context: Context) {
        val appContext = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { write(appContext, error) }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun file(context: Context) = File(context.filesDir, FILE_NAME)

    private fun write(context: Context, error: Throwable) {
        val trace = error.stackTraceToString().take(MAX_STORED_CHARS)
        file(context).writeText("${System.currentTimeMillis()}\n$trace")
    }

    /** O último fechamento inesperado, ou `null` se não houve nenhum (ou se já foi enviado). */
    fun read(context: Context): CrashRecord? {
        val stored = file(context)
        if (!stored.exists()) return null
        return runCatching {
            val lines = stored.readText().lines()
            val trace = lines.drop(1).joinToString("\n").trim()
            if (trace.isEmpty()) null else CrashRecord(lines.first().toLong(), trace)
        }.getOrNull()
    }

    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }
}
