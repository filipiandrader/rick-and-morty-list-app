package com.far.rickandmortyexplorer.data.remote.dto

import com.far.rickandmortyexplorer.data.characterDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterDtoTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `GIVEN an api json WHEN decoding THEN the serial names are mapped`() {
        // GIVEN
        val payload = """
            {"id":1,"name":"Rick Sanchez","status":"Alive","species":"Human","type":"",
             "gender":"Male","origin":{"name":"Earth (C-137)","url":""},
             "location":{"name":"Citadel of Ricks"},"image":"https://example.test/1.png",
             "episode":["e1","e2"],"url":""}
        """.trimIndent()

        // WHEN
        val result = json.decodeFromString<CharacterDto>(payload)

        // THEN
        assertEquals(characterDto(), result)
    }
}
