package com.amanm.unicon

import com.amanm.unicon.data.local.SkillMarkdownParser
import com.amanm.unicon.data.model.GeneratedIcon
import com.amanm.unicon.data.model.IconPack
import com.amanm.unicon.data.model.PromptDraft
import com.amanm.unicon.data.model.PromptFinish
import com.amanm.unicon.data.model.PromptPalette
import com.amanm.unicon.data.model.PromptShapeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UniconUnitTests {

    @Test
    fun `guided prompt sentence updates cleanly for selected slots`() {
        val draft = PromptDraft(
            finish = PromptFinish.PAPER_CUT,
            palette = PromptPalette.SAGE,
            shapeOption = PromptShapeOption.SQUIRCLE
        )
        assertEquals(
            "An icon pack in paper cut, with sage tones and squircle shapes.",
            draft.buildGuidedSentence()
        )
    }

    @Test
    fun `skill markdown parser extracts frontmatter title and body`() {
        val md = """
            ---
            name: Clean Safe Zone
            description: Keep icons centered with generous margins
            ---
            # Ignored H1
            Keep primary glyphs inside the center 68% safe zone.
        """.trimIndent()

        val parsed = SkillMarkdownParser.parse(md, "safe-zone.md", "Imported from safe-zone.md").getOrThrow()
        assertEquals("Clean Safe Zone", parsed.name)
        assertEquals("Keep icons centered with generous margins", parsed.description)
        assertTrue(parsed.instructions.contains("68% safe zone"))
    }

    @Test
    fun `skill markdown parser rejects oversized or non-markdown files`() {
        val oversized = "a".repeat(70_000)
        assertTrue(SkillMarkdownParser.parse(oversized, "big.md", "test").isFailure)
        assertTrue(SkillMarkdownParser.parse("hello", "image.png", "test").isFailure)
        assertTrue(SkillMarkdownParser.parse("   ", "empty.md", "test").isFailure)
    }

    @Test
    fun `icon pack counts ready and missing icons accurately`() {
        val pack = IconPack(
            id = "p1",
            name = "Test",
            prompt = "Test",
            icons = listOf(
                GeneratedIcon("a.pkg", "App A", imagePath = "/tmp/a.png", isMissing = false),
                GeneratedIcon("b.pkg", "App B", imagePath = "", isMissing = true),
                GeneratedIcon("c.pkg", "App C", imagePath = "/tmp/c.png", isMissing = false)
            )
        )
        assertEquals(2, pack.readyCount)
        assertEquals(1, pack.missingCount)
    }
}
