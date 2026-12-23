package io.github.daino360.comicart

import io.github.daino360.comicart.model.ListingJson
import io.github.daino360.comicart.model.SourceTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Sample data must be impossible to mistake for real listings. */
class SampleDataTest {
    private val listings = ListingJson.decodeList(File("src/sample/assets/sample_listings.json").readText())

    @Test fun everyListingIsClearlyLabelled() {
        assertTrue(listings.isNotEmpty())
        listings.forEach {
            assertTrue(it.id, it.isSample)
            assertTrue(it.id, it.title.startsWith("SAMPLE – "))
            assertEquals(it.id, SourceTier.SAMPLE, it.source.tier)
            assertTrue(it.id, it.source.name.contains("not real"))
            assertTrue(it.id, it.url.startsWith("https://example.com/"))
            assertTrue(it.id, it.images.all { image -> image.url.startsWith("asset:sample_") })
        }
    }

    @Test fun everyImageFileExistsAndIsLabelledAsSample() {
        val images = listings.flatMap { it.images }
        assertTrue(images.size >= 10)
        images.forEach {
            assertTrue(it.url, File("src/sample/assets/" + it.url.removePrefix("asset:")).length() > 0)
            assertTrue(it.url, it.credit.contains("not real"))
        }
    }

    @Test fun oneListingHasNoImageSoTheEmptyStateCanBeTested() {
        assertTrue(listings.any { it.images.isEmpty() })
    }

    @Test fun idsAreUnique() {
        assertEquals(listings.size, listings.map { it.id }.toSet().size)
    }
}
