package com.mangareader.app.data

import com.mangareader.app.data.source.ComicError
import com.mangareader.app.data.source.CorruptComicException
import com.mangareader.app.data.source.UnsupportedFormatException
import com.mangareader.app.data.source.toComicError
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Confere como as falhas ao abrir ou importar viram um motivo que a interface mostra traduzido. */
class ComicErrorTest {
    @Test fun aCorruptComicExceptionKeepsItsReason() {
        val e = CorruptComicException("log", error = ComicError.PASSWORD_PROTECTED)
        assertEquals(ComicError.PASSWORD_PROTECTED, e.toComicError())
    }

    @Test fun aCorruptComicExceptionWithoutAReasonMeansInvalidOrCorrupt() {
        assertEquals(ComicError.INVALID_OR_CORRUPT, CorruptComicException("log").toComicError())
    }

    @Test fun otherFailuresAreMappedToTheClosestReason() {
        assertEquals(ComicError.UNRECOGNIZED_FORMAT, UnsupportedFormatException("log").toComicError())
        assertEquals(ComicError.OUT_OF_MEMORY, OutOfMemoryError().toComicError())
        assertEquals(ComicError.CANNOT_OPEN, IOException("log").toComicError())
        assertEquals(ComicError.CANNOT_OPEN, SecurityException("log").toComicError())
        assertEquals(ComicError.UNEXPECTED, IllegalStateException("log").toComicError())
    }

    @Test fun everyReasonHasItsOwnMessage() {
        val ids = ComicError.entries.map { it.messageRes }
        assertEquals("duas razões usam o mesmo texto", ids.size, ids.toSet().size)
        assertTrue(ids.all { it != 0 })
    }
}
