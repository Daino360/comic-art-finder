package io.github.daino360.comicart.model.search

import kotlin.test.Test
import kotlin.test.assertEquals

class SimilarTest {
    @Test
    fun ranksByArtistThenCharacterAndSkipsUnrelated() {
        val target = Fixtures.listing("a", artists = listOf("Moebius"), characters = listOf("Blueberry"))
        val byCharacter = Fixtures.listing("b", characters = listOf("Blueberry"))
        val byArtist = Fixtures.listing("c", artists = listOf("moebius"))
        val unrelated = Fixtures.listing("d", artists = listOf("Hergé"))
        val result = similarTo(target, listOf(target, byCharacter, byArtist, unrelated))
        assertEquals(listOf(byArtist, byCharacter), result)
    }
}
