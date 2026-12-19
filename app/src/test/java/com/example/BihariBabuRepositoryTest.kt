package com.example

import com.example.data.BihariDialect
import com.example.data.PlaceholderBihariBabuRepository
import com.example.data.ScriptStyle
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BihariBabuRepositoryTest {

    @Test
    fun `placeholder repository streams bhojpuri response and marks demo mode`() = runTest {
        val repository = PlaceholderBihariBabuRepository()
        assertFalse(repository.isLiveAiEnabled)

        val chunks = repository.streamAnswer(
            question = "Nalanda University ke baare mein batao",
            dialect = BihariDialect.BHOJPURI,
            scriptStyle = ScriptStyle.HINGLISH,
            history = emptyList()
        ).toList()

        assertTrue(chunks.isNotEmpty())
        val finalAnswer = chunks.last()
        assertTrue(finalAnswer.contains("Nalanda", ignoreCase = true))
        assertTrue(finalAnswer.contains("Sample response", ignoreCase = true))
    }

    @Test
    fun `placeholder repository supports devanagari maithili output`() = runTest {
        val repository = PlaceholderBihariBabuRepository()

        val chunks = repository.streamAnswer(
            question = "Litti chokha recipe",
            dialect = BihariDialect.MAITHILI,
            scriptStyle = ScriptStyle.DEVANAGARI,
            history = emptyList()
        ).toList()

        val finalAnswer = chunks.last()
        assertTrue(finalAnswer.contains("लिट्टी"))
        assertTrue(finalAnswer.contains("अहाँ"))
    }
}
