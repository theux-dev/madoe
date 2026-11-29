package com.mangareader.app.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Mantém o inglês (values-en) em dia com o português (values): mesmas chaves e mesmos marcadores
 * (%1$s, %2$d, %%). Um marcador errado só estoura em tempo de execução, quando a tela é aberta.
 * Os testes rodam na pasta do módulo `app`.
 */
class StringsTranslationTest {
    private val placeholder = Regex("%(?:\\d+\\$)?[sd]|%%")

    private fun load(path: String): Map<String, String> =
        Regex("<string name=\"([^\"]+)\">(.*?)</string>", RegexOption.DOT_MATCHES_ALL)
            .findAll(File(path).readText())
            .associate { it.groupValues[1] to it.groupValues[2] }

    private val pt get() = load("src/main/res/values/strings.xml")
    private val en get() = load("src/main/res/values-en/strings.xml")

    @Test fun everyPortugueseStringHasAnEnglishTranslation() {
        val missing = pt.keys - en.keys
        assertTrue("sem tradução em inglês: $missing", missing.isEmpty())
    }

    @Test fun noEnglishStringIsLeftWithoutAPortugueseOriginal() {
        val extra = en.keys - pt.keys
        assertTrue("no inglês mas não no português: $extra", extra.isEmpty())
    }

    @Test fun placeholdersMatchBetweenLanguages() {
        val english = en
        pt.forEach { (key, text) ->
            val expected = placeholder.findAll(text).map { it.value }.toList().sorted()
            val actual = placeholder.findAll(english.getValue(key)).map { it.value }.toList().sorted()
            assertEquals("marcadores de $key", expected, actual)
        }
    }

    @Test fun noTranslationIsEmpty() {
        (pt + en.mapKeys { "en:${it.key}" }).forEach { (key, text) ->
            assertTrue("$key está vazio", text.isNotBlank())
        }
    }
}
