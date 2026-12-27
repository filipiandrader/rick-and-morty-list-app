package com.far.rickandmortyexplorer.data.mapper

import com.far.rickandmortyexplorer.data.character
import com.far.rickandmortyexplorer.data.characterEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CharacterEntityMapperTest {

    @Test
    fun `GIVEN an entity WHEN mapping to domain THEN the character has the same data`() {
        // GIVEN
        val entity = characterEntity()

        // WHEN
        val result = entity.toDomain()

        // THEN
        assertEquals(character(), result)
    }

    @Test
    fun `GIVEN a character WHEN mapping to entity THEN enums are stored by name`() {
        // GIVEN
        val character = character()

        // WHEN
        val result = character.toEntity()

        // THEN
        assertEquals(characterEntity(), result)
    }
}
