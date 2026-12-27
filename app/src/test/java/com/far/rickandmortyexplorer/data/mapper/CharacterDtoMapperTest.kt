package com.far.rickandmortyexplorer.data.mapper

import com.far.rickandmortyexplorer.data.character
import com.far.rickandmortyexplorer.data.characterDto
import com.far.rickandmortyexplorer.data.remote.dto.CharacterDto
import com.far.rickandmortyexplorer.data.remote.dto.PlaceDto
import com.far.rickandmortyexplorer.domain.model.CharacterGender
import com.far.rickandmortyexplorer.domain.model.CharacterStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterDtoMapperTest {

    @Test
    fun `GIVEN a complete dto WHEN mapping to domain THEN all fields are filled`() {
        // GIVEN
        val dto = characterDto()

        // WHEN
        val result = dto.toDomain()

        // THEN
        assertEquals(character(), result)
    }

    @Test
    fun `GIVEN an empty dto WHEN mapping to domain THEN defaults are used`() {
        // GIVEN
        val dto = CharacterDto()

        // WHEN
        val result = dto.toDomain()

        // THEN
        assertEquals(-1, result.id)
        assertEquals("", result.name)
        assertEquals("", result.species)
        assertEquals("", result.imageUrl)
        assertEquals(CharacterStatus.UNKNOWN, result.status)
        assertEquals(CharacterGender.UNKNOWN, result.gender)
        assertEquals(0, result.episodeCount)
        assertNull(result.type)
        assertNull(result.origin)
        assertNull(result.location)
    }

    @Test
    fun `GIVEN unrecognized status and gender WHEN mapping to domain THEN both are unknown`() {
        // GIVEN
        val dto = characterDto().copy(status = "zombie", gender = "other")

        // WHEN
        val result = dto.toDomain()

        // THEN
        assertEquals(CharacterStatus.UNKNOWN, result.status)
        assertEquals(CharacterGender.UNKNOWN, result.gender)
    }

    @Test
    fun `GIVEN unknown places from the api WHEN mapping to domain THEN places are null`() {
        // GIVEN
        val dto = characterDto().copy(origin = PlaceDto("unknown"), location = PlaceDto("Unknown"))

        // WHEN
        val result = dto.toDomain()

        // THEN
        assertNull(result.origin)
        assertNull(result.location)
    }

    @Test
    fun `GIVEN a status WHEN converting to api value THEN it is lowercase`() {
        // GIVEN
        val status = CharacterStatus.ALIVE

        // WHEN
        val result = status.toApiValue()

        // THEN
        assertEquals("alive", result)
    }
}
