package com.mangareader.app.data

import com.mangareader.app.data.feedback.DeviceInfo
import com.mangareader.app.data.feedback.FeedbackConfig
import com.mangareader.app.data.feedback.FeedbackReport
import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Confere o texto do relatório de feedback e o endereço da issue no GitHub. */
class FeedbackReportTest {
    private val info = DeviceInfo(
        appVersion = "0.1.0", versionCode = 1, androidRelease = "14", sdk = 34,
        manufacturer = "samsung", model = "SM-A146P", locale = "pt-BR",
    )

    private val longTrace = buildString {
        appendLine("java.lang.IllegalStateException: boom")
        repeat(60) { appendLine("\tat com.mangareader.app.Fake.method$it(Fake.kt:$it)") }
    }

    private fun decodedBody(url: String) =
        URLDecoder.decode(url.substringAfter("&body="), "UTF-8")

    @Test fun bodyHasTheUserNoteAndTheDeviceInfo() {
        val body = FeedbackReport.body(info, "O leitor fecha sozinho", null)
        assertTrue(body.contains("O leitor fecha sozinho"))
        assertTrue(body.contains("Madoe 0.1.0 (1)"))
        assertTrue(body.contains("Android: 14 (API 34)"))
        assertTrue(body.contains("samsung SM-A146P"))
        assertTrue(body.contains("pt-BR"))
        assertFalse(body.contains("Last crash"))
    }

    @Test fun bodyLeavesOutTheDeviceInfoWhenTheUserDoesNotWantIt() {
        val body = FeedbackReport.body(null, "texto", null)
        assertFalse(body.contains("SM-A146P"))
        assertFalse(body.contains("Android:"))
        assertTrue(body.contains("texto"))
    }

    @Test fun bodyIncludesTheCrashOnlyWhenGiven() {
        val body = FeedbackReport.body(info, "x", "java.lang.IllegalStateException: boom")
        assertTrue(body.contains("Last crash"))
        assertTrue(body.contains("IllegalStateException: boom"))
        assertFalse(FeedbackReport.body(info, "x", "   ").contains("Last crash"))
    }

    @Test fun sanitizeRemovesFileAddresses() {
        val raw = "java.io.FileNotFoundException: content://com.android.providers/document/123/Meu%20Gibi.cbz\n" +
            "Caused by: open failed: /storage/emulated/0/Download/Gibi.cbz and file:///sdcard/x.cbr"
        val clean = FeedbackReport.sanitizeCrash(raw)
        assertFalse(clean.contains("content://"))
        assertFalse(clean.contains("Gibi"))
        assertFalse(clean.contains("/storage/"))
        assertFalse(clean.contains("file://"))
        assertTrue(clean.contains("<uri>") && clean.contains("<path>"))
    }

    @Test fun sanitizeLimitsLinesAndSize() {
        val clean = FeedbackReport.sanitizeCrash(longTrace)
        assertTrue(clean.lines().size <= FeedbackReport.MAX_CRASH_LINES)
        assertTrue(FeedbackReport.sanitizeCrash("x".repeat(20_000)).length <= FeedbackReport.MAX_CRASH_CHARS + 2)
    }

    @Test fun sanitizeKeepsTheCodeFenceFromBreaking() {
        assertFalse(FeedbackReport.sanitizeCrash("a ``` b").contains("```"))
    }

    @Test fun issueUrlPointsToTheRepositoryAndKeepsTheContent() {
        val url = FeedbackReport.issueUrl("Feedback do Madoe 0.1.0", info, "Não abre o PDF", null)
        assertTrue(url.startsWith(FeedbackConfig.ISSUES_NEW_URL + "?title="))
        assertTrue(URLDecoder.decode(url.substringAfter("title=").substringBefore("&body="), "UTF-8") == "Feedback do Madoe 0.1.0")
        assertTrue(decodedBody(url).contains("Não abre o PDF"))
    }

    @Test fun issueUrlEncodesSpacesAsPercent20AndHasOneSeparator() {
        val url = FeedbackReport.issueUrl("a b", info, "um dois & três\nlinha 2", null)
        assertFalse(url.contains("+"))
        assertFalse(url.contains(" "))
        assertFalse(url.contains("\n"))
        assertEquals("só um & entre título e texto", 1, url.count { it == '&' })
    }

    @Test fun issueUrlStaysUnderTheLimitEvenWithAHugeCrashOrNote() {
        val huge = FeedbackReport.issueUrl("t", info, "n".repeat(50_000), longTrace.repeat(50))
        assertTrue("url com ${huge.length} caracteres", huge.length <= FeedbackReport.MAX_URL_LENGTH)
    }

    @Test fun issueUrlShortensTheCrashBeforeTheUserNote() {
        val note = "Minha descrição importante " + "d".repeat(1_500)
        val url = FeedbackReport.issueUrl("t", info, note, longTrace.repeat(50))
        assertTrue(url.length <= FeedbackReport.MAX_URL_LENGTH)
        assertTrue("a nota do usuário tem que ficar inteira", decodedBody(url).contains(note))
    }
}
