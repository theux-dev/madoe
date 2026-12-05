package com.mangareader.app.data

import com.mangareader.app.data.source.ComicInfoParser
import com.mangareader.app.data.source.ComicMetadata
import com.mangareader.app.data.source.displayTitle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/** Confere a leitura do ComicInfo.xml e o nome que o app mostra a partir dele. */
class ComicInfoParserTest {
    private fun xml(body: String) = """<?xml version="1.0" encoding="utf-8"?>
        <ComicInfo xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema">
        $body</ComicInfo>""".trimIndent().toByteArray()

    @Test fun readsTitleSeriesAndNumber() {
        val meta = ComicInfoParser.parse(xml("<Title>A Volta</Title><Series>Berserk</Series><Number>5</Number><Writer>x</Writer>"))
        assertEquals(ComicMetadata("A Volta", "Berserk", "5"), meta)
    }

    @Test fun missingFieldsStayNull() {
        assertEquals(ComicMetadata(null, "Berserk", null), ComicInfoParser.parse(xml("<Series>Berserk</Series>")))
    }

    @Test fun trimsAndCollapsesWhitespace() {
        val meta = ComicInfoParser.parse(xml("<Series>  Dragon\n   Ball  </Series>"))
        assertEquals("Dragon Ball", meta?.series)
    }

    @Test fun blankFieldsCountAsMissing() {
        assertNull(ComicInfoParser.parse(xml("<Title>   </Title><Series></Series><Number/>")))
    }

    @Test fun fileWithoutUsefulFieldsGivesNothing() {
        assertNull(ComicInfoParser.parse(xml("<Writer>Fulano</Writer><Year>2001</Year>")))
    }

    @Test fun fieldNamesAreNotCaseSensitive() {
        assertEquals("X", ComicInfoParser.parse(xml("<series>X</series>"))?.series)
    }

    @Test fun readsAFileWithByteOrderMark() {
        val bom = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())
        assertEquals("Nemo", ComicInfoParser.parse(bom + xml("<Series>Nemo</Series>"))?.series)
    }

    @Test fun readsUtf8Accents() {
        assertEquals("Aventuras de Nhô-Quim", ComicInfoParser.parse(xml("<Series>Aventuras de Nhô-Quim</Series>"))?.series)
    }

    @Test fun cutsVeryLongFields() {
        assertEquals(200, ComicInfoParser.parse(xml("<Title>${"a".repeat(5_000)}</Title>"))?.title?.length)
    }

    @Test fun rejectsFilesThatAreNotXmlOrAreTooBig() {
        assertNull(ComicInfoParser.parse("isto não é xml".toByteArray()))
        assertNull(ComicInfoParser.parse(ByteArray(0)))
        assertNull(ComicInfoParser.parse(xml("<Title>${"a".repeat(ComicInfoParser.MAX_BYTES)}</Title>")))
        assertNull(ComicInfoParser.parse("<Outro><Title>x</Title></Outro>".toByteArray()))
    }

    @Test fun rejectsDocumentsWithADtdOrEntities() {
        val xxe = """<?xml version="1.0"?><!DOCTYPE ComicInfo [<!ENTITY a SYSTEM "file:///etc/passwd">]>
            <ComicInfo><Title>&a;</Title></ComicInfo>""".toByteArray()
        assertNull(ComicInfoParser.parse(xxe))
        val bomb = """<?xml version="1.0"?><!doctype ComicInfo [<!ENTITY a "aaaa">]><ComicInfo><Title>&a;&a;</Title></ComicInfo>""".toByteArray()
        assertNull(ComicInfoParser.parse(bomb))
    }

    @Test fun rejectsDocumentsWithADtdEvenInUtf16() {
        val utf16 = """<?xml version="1.0" encoding="utf-16"?><!DOCTYPE ComicInfo [<!ENTITY a "x">]><ComicInfo><Title>&a;</Title></ComicInfo>"""
            .toByteArray(Charsets.UTF_16LE)
        assertNull(ComicInfoParser.parse(utf16))
    }

    @Test fun numbersAreNormalized() {
        assertEquals("1", ComicInfoParser.normalizeNumber("01"))
        assertEquals("12", ComicInfoParser.normalizeNumber(" 12 "))
        assertEquals("0", ComicInfoParser.normalizeNumber("000"))
        assertEquals("3", ComicInfoParser.normalizeNumber("3.0"))
        assertEquals("1.5", ComicInfoParser.normalizeNumber("1.5"))
        assertEquals("Annual 2", ComicInfoParser.normalizeNumber("Annual 2"))
    }

    @Test fun displayTitleWithSeriesAndNumber() {
        assertEquals("Berserk #5", ComicMetadata(null, "Berserk", "5").displayTitle("arquivo"))
        assertEquals("Berserk #5 - A Volta", ComicMetadata("A Volta", "Berserk", "5").displayTitle("arquivo"))
    }

    @Test fun displayTitleDoesNotRepeatTheSeries() {
        assertEquals("Berserk #5", ComicMetadata("Berserk", "Berserk", "5").displayTitle("arquivo"))
        assertEquals("Berserk #5", ComicMetadata("berserk #5", "Berserk", "5").displayTitle("arquivo"))
    }

    @Test fun displayTitleFallbacks() {
        assertEquals("Berserk - A Volta", ComicMetadata("A Volta", "Berserk", null).displayTitle("arquivo"))
        assertEquals("Só o título", ComicMetadata("Só o título", null, null).displayTitle("arquivo"))
        assertEquals("arquivo", ComicMetadata(null, null, "7").displayTitle("arquivo"))
        assertNotNull(ComicInfoParser.parse(xml("<Number>7</Number>")))
    }
}
