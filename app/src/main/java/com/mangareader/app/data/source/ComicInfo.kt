package com.mangareader.app.data.source

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element
import org.w3c.dom.Node

/** O que o app aproveita do ComicInfo.xml (padrão usado por ComicTagger, Komga, Kavita e outros). */
data class ComicMetadata(val title: String?, val series: String?, val number: String?)

/** Lê o `ComicInfo.xml` que muitos quadrinhos trazem dentro do arquivo. Não depende do Android. */
object ComicInfoParser {
    const val FILE_NAME = "ComicInfo.xml"

    /** Um ComicInfo.xml de verdade tem poucos KB; acima disso o arquivo é ignorado. */
    const val MAX_BYTES = 256 * 1024

    private const val MAX_FIELD_CHARS = 200
    private val decimalZero = Regex("^(\\d+)\\.0+$")

    /** @return os dados, ou `null` se o conteúdo não for um ComicInfo.xml válido ou não trouxer nada útil. */
    fun parse(bytes: ByteArray): ComicMetadata? {
        if (bytes.isEmpty() || bytes.size > MAX_BYTES) return null
        // Um ComicInfo.xml legítimo não tem DTD. Recusar de saída evita ataques por entidades externas
        // ou expansão de entidades (os bytes nulos são retirados para pegar também UTF-16).
        val ascii = String(bytes, Charsets.ISO_8859_1).replace("\u0000", "")
        if (ascii.contains("<!DOCTYPE", ignoreCase = true) || ascii.contains("<!ENTITY", ignoreCase = true)) return null

        return try {
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = false
                isExpandEntityReferences = false
                // Nem todo analisador aceita estas opções (o do Android, por exemplo): é só uma defesa extra.
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
                runCatching { setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true) }
            }
            val builder = factory.newDocumentBuilder().apply { setErrorHandler(null) }
            val root = builder.parse(ByteArrayInputStream(bytes)).documentElement ?: return null
            if (!root.tagName.equals("ComicInfo", ignoreCase = true)) return null
            ComicMetadata(
                title = root.field("Title"),
                series = root.field("Series"),
                number = root.field("Number")?.let(::normalizeNumber),
            ).takeIf { it.title != null || it.series != null || it.number != null }
        } catch (e: Exception) {
            null
        }
    }

    /** "01" e "1.0" viram "1"; qualquer outro valor ("1.5", "Annual 2") fica como está. */
    fun normalizeNumber(raw: String): String {
        val value = raw.trim()
        val integer = decimalZero.matchEntire(value)?.groupValues?.get(1) ?: value.takeIf { v -> v.all { it.isDigit() } }
        return integer?.trimStart('0')?.ifEmpty { "0" } ?: value
    }

    /** Texto do primeiro elemento filho com esse nome, sem espaços extras nem caracteres de controle. */
    private fun Element.field(name: String): String? {
        var child: Node? = firstChild
        while (child != null) {
            if (child is Element && child.tagName.equals(name, ignoreCase = true)) {
                return child.textContent.orEmpty()
                    .filter { !it.isISOControl() || it.isWhitespace() }
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(MAX_FIELD_CHARS)
                    .ifEmpty { null }
            }
            child = child.nextSibling
        }
        return null
    }
}

/**
 * Nome a mostrar na biblioteca. Com série e número: `Série #5` (mais ` - Título` se o título trouxer algo
 * além disso). Só com série ou só com título, usa o que houver; sem nada, volta ao nome do arquivo.
 */
fun ComicMetadata.displayTitle(fallback: String): String {
    val base = when {
        series != null && number != null -> "$series #$number"
        series != null -> series
        else -> null
    }
    return when {
        base != null && title != null && !title.equals(series, ignoreCase = true) && !title.equals(base, ignoreCase = true) ->
            "$base - $title"
        base != null -> base
        title != null -> title
        else -> fallback
    }
}
