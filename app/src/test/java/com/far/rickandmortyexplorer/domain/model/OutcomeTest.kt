package com.far.rickandmortyexplorer.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class OutcomeTest {

    @Test
    fun `GIVEN a success WHEN mapping THEN the data is transformed`() {
        // GIVEN
        val outcome: Outcome<Int> = Outcome.Success(2)

        // WHEN
        val result = outcome.map { it * 3 }

        // THEN
        assertEquals(Outcome.Success(6), result)
    }

    @Test
    fun `GIVEN a failure WHEN mapping THEN the failure is kept`() {
        // GIVEN
        val outcome: Outcome<Int> = Outcome.Failure(AppError.SERVER)

        // WHEN
        val result = outcome.map { it * 3 }

        // THEN
        assertEquals(Outcome.Failure(AppError.SERVER), result)
    }
}
