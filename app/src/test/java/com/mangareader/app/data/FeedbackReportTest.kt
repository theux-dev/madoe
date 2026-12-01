package com.mangareader.app.data

import com.mangareader.app.data.feedback.DeviceInfo
import com.mangareader.app.data.feedback.FeedbackConfig
import com.mangareader.app.data.feedback.FeedbackKind
import com.mangareader.app.data.feedback.FeedbackReport
import java.net.URLDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Confere o texto do relatório de feedback, o título e o endereço da issue no GitHub. */
class FeedbackReportTest {
    private val info = DeviceInfo(
        appVersion = "0.2.0", versionCode = 2, androidRelease = "14", sdk = 34,
        manufacturer = "samsung", model = "SM-A146P", locale = "pt-BR",
    )

    private val longTrace = buildString {
        appendLine("java.lang.IllegalStateException: boom")
        repeat(60) { appendLine("\tat com.mangareader.app.Fake.method$it(Fake.kt:$it)") }
    }

    private val problem = FeedbackKind.PROBLEM

    private fun decode(value: String) = URLDecoder.decode(value, "UTF-8")
    private fun decodedBody(url: String) = decode(url.substringAfter("&body=").substringBefore("&labels="))
    private fun decodedTitle(url: String) = decode(url.substringAfter("title=").substringBefore("&body="))

    // --- texto do relatório ---

    @Test fun bodyHasTheUserNoteUnderTheFirstHeading() {
        val body = FeedbackReport.body(problem, info, "O app não abriu o quadrinho.", "", null)
        val afterHeading = body.substringAfter("What happened?").trimStart()
        assertTrue("a mensagem do usuário tem que vir logo depois do título", afterHeading.startsWith("O app não abriu o quadrinho."))
    }

    @Test fun bodyHasTheDeviceInfoOnlyWhenAsked() {
        val with = FeedbackReport.body(problem, info, "x", "", null)
        assertTrue(with.contains("Madoe 0.2.0 (2)") && with.contains("Android: 14 (API 34)"))
        assertTrue(with.contains("samsung SM-A146P") && with.contains("pt-BR"))
        val without = FeedbackReport.body(problem, null, "x", "", null)
        assertFalse(without.contains("SM-A146P") || without.contains("Android:"))
    }

    @Test fun bodyLeavesOutEmptySectionsInsteadOfEmptyTemplates() {
        val body = FeedbackReport.body(problem, null, "só a descrição", "   ", null)
        assertFalse(body.contains("How to reproduce"))
        assertFalse(body.contains("Info"))
        assertFalse(body.contains("Last crash"))
        assertTrue(body.contains("só a descrição"))
    }

    @Test fun bodyIncludesTheStepsOnlyForProblems() {
        val steps = "1. Abri o PDF\n2. Toquei na página"
        assertTrue(FeedbackReport.body(problem, null, "x", steps, null).contains(steps))
        assertFalse(FeedbackReport.body(FeedbackKind.SUGGESTION, null, "x", steps, null).contains("Abri o PDF"))
    }

    @Test fun bodyUsesTheHeadingOfTheKind() {
        assertTrue(FeedbackReport.body(FeedbackKind.SUGGESTION, null, "x", "", null).contains("## Sugestão / Suggestion"))
        assertTrue(FeedbackReport.body(FeedbackKind.OTHER, null, "x", "", null).contains("## Mensagem / Message"))
    }

    @Test fun bodyIncludesTheCrashOnlyWhenGiven() {
        val body = FeedbackReport.body(problem, info, "x", "", "java.lang.IllegalStateException: boom")
        assertTrue(body.contains("Last crash") && body.contains("IllegalStateException: boom"))
        assertFalse(FeedbackReport.body(problem, info, "x", "", "   ").contains("Last crash"))
    }

    @Test fun bodyWithOnlyACrashStillSaysThereIsNoDescription() {
        val body = FeedbackReport.body(problem, null, "  ", "", "java.lang.IllegalStateException: boom")
        assertTrue(body.contains("no description") && body.contains("boom"))
    }

    // --- título e envio ---

    @Test fun titleHasTheKindTheVersionAndTheFirstLine() {
        assertEquals(
            "[Bug] Madoe 0.2.0: o app não abriu o quadrinho",
            FeedbackReport.title(problem, info, "\n  o app não abriu o quadrinho\nsegunda linha"),
        )
        assertEquals("[Suggestion] Madoe 0.2.0: mais uma opção", FeedbackReport.title(FeedbackKind.SUGGESTION, info, "mais uma opção"))
    }

    @Test fun titleLeavesTheVersionOutWhenTheInfoIsNotIncluded() {
        assertEquals("[Feedback] Madoe: oi", FeedbackReport.title(FeedbackKind.OTHER, null, "oi"))
    }

    @Test fun titleIsShortenedAndHasAFallbackForCrashes() {
        val title = FeedbackReport.title(problem, info, "a".repeat(300))
        assertTrue(title.endsWith("…") && title.length <= "[Bug] Madoe 0.2.0: ".length + FeedbackReport.MAX_TITLE_SUMMARY + 1)
        assertEquals("[Bug] Madoe 0.2.0: unexpected close", FeedbackReport.title(problem, info, "", hasCrash = true))
        assertEquals("[Bug] Madoe 0.2.0", FeedbackReport.title(problem, info, ""))
    }

    @Test fun sendingNeedsADescriptionOrACrash() {
        assertFalse(FeedbackReport.canSend("   ", hasCrash = false))
        assertTrue(FeedbackReport.canSend("algo", hasCrash = false))
        assertTrue(FeedbackReport.canSend("", hasCrash = true))
    }

    // --- endereço da issue ---

    @Test fun issueUrlPointsToTheRepositoryAndKeepsTitleAndText() {
        val url = FeedbackReport.issueUrl(problem, info, "Não abre o PDF", "1. Abri\n2. Toquei", null)
        assertTrue(url.startsWith(FeedbackConfig.ISSUES_NEW_URL + "?title="))
        assertEquals("[Bug] Madoe 0.2.0: Não abre o PDF", decodedTitle(url))
        val body = decodedBody(url)
        assertTrue(body.contains("Não abre o PDF") && body.contains("1. Abri"))
    }

    @Test fun issueUrlAsksForTheLabelOfTheKind() {
        assertTrue(FeedbackReport.issueUrl(problem, info, "x", "", null).endsWith("&labels=bug"))
        assertTrue(FeedbackReport.issueUrl(FeedbackKind.SUGGESTION, info, "x", "", null).endsWith("&labels=enhancement"))
        assertFalse(FeedbackReport.issueUrl(FeedbackKind.OTHER, info, "x", "", null).contains("labels="))
    }

    @Test fun issueUrlEncodesSpacesAsPercent20() {
        val url = FeedbackReport.issueUrl(FeedbackKind.OTHER, info, "um dois & três\nlinha 2", "", null)
        assertFalse(url.contains("+") || url.contains(" ") || url.contains("\n"))
        assertEquals("só um & entre o título e o texto", 1, url.count { it == '&' })
    }

    @Test fun issueUrlStaysUnderTheLimitEvenWithHugeContent() {
        val huge = FeedbackReport.issueUrl(problem, info, "n".repeat(50_000), "s".repeat(50_000), longTrace.repeat(50))
        assertTrue("url com ${huge.length} caracteres", huge.length <= FeedbackReport.MAX_URL_LENGTH)
    }

    @Test fun issueUrlShortensTheCrashAndStepsBeforeTheDescription() {
        val note = "Minha descrição importante " + "d".repeat(1_200)
        val url = FeedbackReport.issueUrl(problem, info, note, "p".repeat(2_000), longTrace.repeat(50))
        assertTrue(url.length <= FeedbackReport.MAX_URL_LENGTH)
        assertTrue("a descrição do usuário tem que ficar inteira", decodedBody(url).contains(note))
    }

    // --- registro de fechamento ---

    @Test fun sanitizeRemovesFileAddresses() {
        val raw = "java.io.FileNotFoundException: content://com.android.providers/document/123/Meu%20Gibi.cbz\n" +
            "Caused by: open failed: /storage/emulated/0/Download/Gibi.cbz and file:///sdcard/x.cbr"
        val clean = FeedbackReport.sanitizeCrash(raw)
        assertFalse(clean.contains("content://") || clean.contains("Gibi") || clean.contains("/storage/") || clean.contains("file://"))
        assertTrue(clean.contains("<uri>") && clean.contains("<path>"))
    }

    @Test fun sanitizeLimitsLinesAndSize() {
        assertTrue(FeedbackReport.sanitizeCrash(longTrace).lines().size <= FeedbackReport.MAX_CRASH_LINES)
        assertTrue(FeedbackReport.sanitizeCrash("x".repeat(20_000)).length <= FeedbackReport.MAX_CRASH_CHARS + 2)
    }

    @Test fun sanitizeKeepsTheCodeFenceFromBreaking() {
        assertFalse(FeedbackReport.sanitizeCrash("a ``` b").contains("```"))
    }
}
