package com.ticketeasy.app.data.remote

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OmdbServiceTest {

    private val service = VolleyOmdbService(org.robolectric.RuntimeEnvironment.getApplication())

    @Test
    fun `parseResponse with successful JSON returns Success`() {
        val jsonString = """
            {
                "Title": "Moana",
                "Year": "2016",
                "Rated": "PG",
                "Runtime": "107 min",
                "Genre": "Animation, Adventure, Comedy",
                "Plot": "In Ancient Polynesia...",
                "Poster": "https://example.com/moana.jpg",
                "imdbID": "tt3521164",
                "Response": "True"
            }
        """.trimIndent()
        val json = JSONObject(jsonString)
        val result = service.parseResponse(json)

        assertTrue(result is OmdbResult.Success)
        val metadata = (result as OmdbResult.Success).metadata
        assertEquals("Moana", metadata.title)
        assertEquals("2016", metadata.year)
        assertEquals("PG", metadata.rated)
        assertEquals(3, metadata.genres.size)
        assertEquals("tt3521164", metadata.imdbId)
    }

    @Test
    fun `parseResponse with Response=False returns NotFound`() {
        val jsonString = """
            {
                "Response": "False",
                "Error": "Movie not found!"
            }
        """.trimIndent()
        val json = JSONObject(jsonString)
        val result = service.parseResponse(json)

        assertTrue(result is OmdbResult.NotFound)
        assertEquals("Movie not found!", (result as OmdbResult.NotFound).message)
    }

    @Test
    fun `parseResponse with NA values uses safe defaults`() {
        val jsonString = """
            {
                "Title": "Movie",
                "Rated": "N/A",
                "Runtime": "N/A",
                "Genre": "N/A",
                "Plot": "N/A",
                "Poster": "N/A",
                "Response": "True"
            }
        """.trimIndent()
        val json = JSONObject(jsonString)
        val result = service.parseResponse(json)

        assertTrue(result is OmdbResult.Success)
        val metadata = (result as OmdbResult.Success).metadata
        assertEquals("Not Rated", metadata.rated)
        assertEquals("Runtime unavailable", metadata.runtime)
        assertTrue(metadata.genres.isEmpty())
        assertEquals("Movie description unavailable", metadata.plot)
        assertEquals(null, metadata.posterUrl)
    }
}
