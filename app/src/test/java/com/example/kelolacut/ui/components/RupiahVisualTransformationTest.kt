package com.example.kelolacut.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RupiahVisualTransformationTest {

    private val transformation = RupiahVisualTransformation()

    @Test
    fun emptyAndNonDigitInputs_returnIdentityWithoutCrash() {
        val inputs = listOf("", "12a3", "250.000", "-500")
        inputs.forEach { raw ->
            val input = AnnotatedString(raw)
            val result = transformation.filter(input)
            assertEquals(raw, result.text.text)
            assertEquals(OffsetMapping.Identity, result.offsetMapping)
            assertEquals(0, result.offsetMapping.originalToTransformed(0))
            assertEquals(raw.length, result.offsetMapping.originalToTransformed(raw.length))
            assertEquals(0, result.offsetMapping.transformedToOriginal(0))
            assertEquals(raw.length, result.offsetMapping.transformedToOriginal(raw.length))
        }
    }

    @Test
    fun formatsAndMapsAllOffsets_forSingleZero() {
        assertTransformAndOffsets(
            raw = "0",
            expectedFormatted = "0",
            expectedOriginalToTransformed = listOf(0, 1),
            expectedTransformedToOriginal = listOf(0, 1),
        )
    }

    @Test
    fun formatsAndMapsAllOffsets_forThreeDigits() {
        assertTransformAndOffsets(
            raw = "100",
            expectedFormatted = "100",
            expectedOriginalToTransformed = listOf(0, 1, 2, 3),
            expectedTransformedToOriginal = listOf(0, 1, 2, 3),
        )
    }

    @Test
    fun formatsAndMapsAllOffsets_forSixDigits() {
        assertTransformAndOffsets(
            raw = "250000",
            expectedFormatted = "250.000",
            expectedOriginalToTransformed = listOf(0, 1, 2, 3, 5, 6, 7),
            expectedTransformedToOriginal = listOf(0, 1, 2, 3, 3, 4, 5, 6),
        )
    }

    @Test
    fun formatsAndMapsAllOffsets_forSevenDigits() {
        assertTransformAndOffsets(
            raw = "3000000",
            expectedFormatted = "3.000.000",
            expectedOriginalToTransformed = listOf(0, 1, 3, 4, 5, 7, 8, 9),
            expectedTransformedToOriginal = listOf(0, 1, 1, 2, 3, 4, 4, 5, 6, 7),
        )
    }

    private fun assertTransformAndOffsets(
        raw: String,
        expectedFormatted: String,
        expectedOriginalToTransformed: List<Int>,
        expectedTransformedToOriginal: List<Int>,
    ) {
        val result = transformation.filter(AnnotatedString(raw))
        val formatted = result.text.text
        val mapping = result.offsetMapping

        assertEquals(expectedFormatted, formatted)

        val actualO2T = (0..raw.length).map { mapping.originalToTransformed(it) }
        val actualT2O = (0..formatted.length).map { mapping.transformedToOriginal(it) }

        assertEquals("originalToTransformed mismatch for '$raw'", expectedOriginalToTransformed, actualO2T)
        assertEquals("transformedToOriginal mismatch for '$raw'", expectedTransformedToOriginal, actualT2O)

        // Round-trip consistency for all original indices
        for (i in 0..raw.length) {
            val t = mapping.originalToTransformed(i)
            assertEquals("round-trip failed at original index $i for '$raw'", i, mapping.transformedToOriginal(t))
        }

        // Monotonicity & bounds check
        assertTrue(actualO2T.zipWithNext().all { (a, b) -> a <= b })
        assertTrue(actualT2O.zipWithNext().all { (a, b) -> a <= b })

        // Out-of-range offset clamping safety
        assertEquals(0, mapping.originalToTransformed(-5))
        assertEquals(formatted.length, mapping.originalToTransformed(999))
        assertEquals(0, mapping.transformedToOriginal(-5))
        assertEquals(raw.length, mapping.transformedToOriginal(999))
    }
}
