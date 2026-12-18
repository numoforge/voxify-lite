package com.blazify.music.ui

import com.blazify.innertube.YouTube
import com.blazify.innertube.models.SongItem
import com.blazify.innertube.models.response.SearchResponse
import kotlinx.serialization.json.Json
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Parser bukti: respons InnerTube search nyata (hl=id, gl=ID, dipotong 10
 * section pertama) untuk query yang dilaporkan Jessica. Bukan data palsu —
 * file di resources/search adalah jawaban server apa adanya.
 */
class SearchParsingTest {
    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false }

    private fun page(name: String) =
        YouTube.parseSearchSummary(
            json.decodeFromString<SearchResponse>(
                javaClass.getResourceAsStream("/search/$name.json")!!.readBytes().decodeToString(),
            ),
        )

    @Test
    fun hindiaParsesToRealItems() {
        val page = page("hindia")
        val items = page.summaries.flatMap { it.items }
        println("hindia sections=${page.summaries.map { it.title to it.items.size }}")
        items.take(8).forEach { println("hindia item: ${it.title} | ${it.thumbnail} | ${it.id}") }
        assertTrue("summaries kosong", page.summaries.isNotEmpty())
        assertTrue("items kosong", items.isNotEmpty())
        assertTrue(items.any { it.thumbnail != null })
        assertTrue(items.filterIsInstance<SongItem>().any { it.artists.isNotEmpty() })
    }

    @Test
    fun filteredSearchParsesToRealItems() {
        for (name in listOf("song", "album", "artist")) {
            val result = YouTube.parseSearchResult(
                json.decodeFromString<SearchResponse>(
                    javaClass.getResourceAsStream("/search/hindia_$name.json")!!.readBytes().decodeToString(),
                ),
            )
            println("filter $name items=${result.items.size} continuation=${result.continuation != null}")
            result.items.take(3).forEach { println("filter $name: ${it.title} | cover=${it.thumbnail != null}") }
            assertTrue("$name kosong", result.items.isNotEmpty())
        }
    }

    @Test
    fun odnogoParsesToRealItems() {
        val page = page("odnogo")
        val items = page.summaries.flatMap { it.items }
        println("odnogo sections=${page.summaries.map { it.title to it.items.size }}")
        items.take(8).forEach { println("odnogo item: ${it.title} | ${it.thumbnail} | ${it.id}") }
        assertTrue(items.isNotEmpty())
    }
}
