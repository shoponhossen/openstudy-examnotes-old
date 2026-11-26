package com.example

import com.example.domain.OutlineEngine
import com.example.model.Chapter
import com.example.model.ElementType
import com.example.model.NoteBlock
import com.example.model.Subject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OutlineEngineTest {

    @Test
    fun `auto numbering generates chapter-prefixed H1 H2 H3 numbers and resets properly`() {
        val blocks = listOf(
            NoteBlock(id = "h1a", type = ElementType.H1, title = "Conductor"),
            NoteBlock(id = "p1", type = ElementType.P, body = "Free electrons"),
            NoteBlock(id = "h1b", type = ElementType.H1, title = "Semiconductor"),
            NoteBlock(id = "h2a", type = ElementType.H2, title = "Intrinsic"),
            NoteBlock(id = "h3a", type = ElementType.H3, title = "Silicon Lattice"),
            NoteBlock(id = "f1", type = ElementType.F, title = "Law", body = "n * p = ni^2"),
            NoteBlock(id = "h2b", type = ElementType.H2, title = "Extrinsic"),
            NoteBlock(id = "h3b", type = ElementType.H3, title = "N-Type"),
            NoteBlock(id = "h1c", type = ElementType.H1, title = "Insulator")
        )

        val outlined = OutlineEngine.computeChapterOutline(chapterIndex = 2, blocks = blocks)
        val numbers = outlined.associate { it.block.id to it.numberLabel }

        assertEquals("2.1", numbers["h1a"])
        assertEquals("", numbers["p1"])
        assertEquals("2.2", numbers["h1b"])
        assertEquals("2.2.1", numbers["h2a"])
        assertEquals("2.2.1.1", numbers["h3a"])
        assertEquals("", numbers["f1"])
        assertEquals("2.2.2", numbers["h2b"])
        assertEquals("2.2.2.1", numbers["h3b"])
        assertEquals("2.3", numbers["h1c"])
    }

    @Test
    fun `collapsing H1 hides H2 H3 P F until next H1`() {
        val blocks = listOf(
            NoteBlock(id = "h1a", type = ElementType.H1, title = "Semiconductor", isExpanded = false),
            NoteBlock(id = "p1", type = ElementType.P, body = "Definition"),
            NoteBlock(id = "h2a", type = ElementType.H2, title = "Intrinsic", isExpanded = true),
            NoteBlock(id = "f1", type = ElementType.F, body = "n = p"),
            NoteBlock(id = "h1b", type = ElementType.H1, title = "Insulator", isExpanded = true),
            NoteBlock(id = "p2", type = ElementType.P, body = "Wide band gap")
        )

        val outlined = OutlineEngine.computeChapterOutline(2, blocks).associateBy { it.block.id }

        assertTrue(outlined.getValue("h1a").isVisible)
        assertFalse(outlined.getValue("p1").isVisible)
        assertFalse(outlined.getValue("h2a").isVisible)
        assertFalse(outlined.getValue("f1").isVisible)
        assertTrue(outlined.getValue("h1b").isVisible)
        assertTrue(outlined.getValue("p2").isVisible)
        assertEquals(3, outlined.getValue("h1a").childCount)
    }

    @Test
    fun `chapter index includes up to 2 headings and subject index includes up to 1 heading`() {
        val ch1 = Chapter(
            id = "c1",
            title = "Bonding",
            blocks = listOf(
                NoteBlock(id = "c1h1", type = ElementType.H1, title = "Covalent"),
                NoteBlock(id = "c1h2", type = ElementType.H2, title = "Silicon")
            )
        )
        val ch2 = Chapter(
            id = "c2",
            title = "Conductor, Semiconductor & Insulator",
            blocks = listOf(
                NoteBlock(id = "c2h1", type = ElementType.H1, title = "Conductor"),
                NoteBlock(id = "c2h1_2", type = ElementType.H1, title = "Semiconductor"),
                NoteBlock(id = "c2h2", type = ElementType.H2, title = "Intrinsic"),
                NoteBlock(id = "c2h3", type = ElementType.H3, title = "Lattice"),
                NoteBlock(id = "c2p", type = ElementType.P, body = "Details")
            )
        )
        val subject = Subject(id = "s1", name = "Physics", chapters = listOf(ch1, ch2))

        val chapterIndex = OutlineEngine.computeChapterIndex(2, ch2)
        assertEquals(listOf("2.1", "2.2", "2.2.1"), chapterIndex.map { it.numberLabel })
        assertEquals(listOf(1, 1, 2), chapterIndex.map { it.level })

        val subjectIndex = OutlineEngine.computeSubjectIndex(subject)
        assertEquals(2, subjectIndex.size)
        assertEquals(listOf("1.1"), subjectIndex[0].h1Entries.map { it.numberLabel })
        assertEquals(listOf("2.1", "2.2"), subjectIndex[1].h1Entries.map { it.numberLabel })
    }
}
