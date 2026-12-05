package com.mangareader.app.data.source

import android.graphics.Bitmap
import androidx.annotation.StringRes
import com.mangareader.app.R
import java.io.Closeable
import java.io.IOException

/** Acesso às páginas de um quadrinho, independente do formato do arquivo. */
interface PageSource : Closeable {
    val pageCount: Int

    /**
     * Decodifica a página [index] já reduzida (sem ficar muito maior que [maxWidth] x [maxHeight]),
     * para não carregar imagens enormes na memória.
     * @throws CorruptComicException se a página não puder ser lida.
     */
    fun loadPage(index: Int, maxWidth: Int, maxHeight: Int): Bitmap

    /**
     * A imagem original da página, sem recompressão (para "salvar página como imagem").
     * Devolve `null` se o formato não oferecer isso.
     * @throws CorruptComicException se a página não puder ser lida.
     */
    fun readOriginal(index: Int): OriginalPage? = null

    /**
     * Título, série e número do `ComicInfo.xml` que o arquivo traz, se houver. Nunca falha: qualquer problema
     * ao ler esse arquivo só significa "sem metadados".
     */
    fun readMetadata(): ComicMetadata? = null
}

class UnsupportedFormatException(message: String) : Exception(message)

/**
 * Por que um quadrinho não abriu. A interface mostra [messageRes] no idioma do usuário; a mensagem
 * das exceções serve só para o log e para quem desenvolve.
 */
enum class ComicError(@StringRes val messageRes: Int) {
    CANNOT_OPEN(R.string.error_cannot_open),
    PASSWORD_PROTECTED(R.string.error_password_protected),
    INVALID_OR_CORRUPT(R.string.error_invalid_or_corrupt),
    UNRECOGNIZED_FORMAT(R.string.error_unrecognized_format),
    NO_PAGES(R.string.error_no_pages),
    OUT_OF_MEMORY(R.string.error_out_of_memory),
    NOT_IN_LIBRARY(R.string.error_not_in_library),
    UNEXPECTED(R.string.error_unexpected),
}

class CorruptComicException(
    message: String,
    cause: Throwable? = null,
    val error: ComicError = ComicError.INVALID_OR_CORRUPT,
) : Exception(message, cause)

/** Traduz qualquer falha ao abrir ou importar um quadrinho para um motivo que a interface sabe mostrar. */
fun Throwable.toComicError(): ComicError = when (this) {
    is CorruptComicException -> error
    is UnsupportedFormatException -> ComicError.UNRECOGNIZED_FORMAT
    is OutOfMemoryError -> ComicError.OUT_OF_MEMORY
    is IOException, is SecurityException -> ComicError.CANNOT_OPEN
    else -> ComicError.UNEXPECTED
}
