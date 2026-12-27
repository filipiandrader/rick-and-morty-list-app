package com.far.rickandmortyexplorer.data.repository

import com.far.rickandmortyexplorer.data.httpException
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SafeCallTest {

    @Test
    fun `GIVEN a successful block WHEN calling safely THEN returns success`() = runTest {
        // GIVEN
        val block: suspend () -> String = { "ok" }

        // WHEN
        val result = safeCall(block)

        // THEN
        assertEquals(Outcome.Success("ok"), result)
    }

    @Test
    fun `GIVEN an io error WHEN calling safely THEN returns no connection`() =
        assertFailure(IOException(), AppError.NO_CONNECTION)

    @Test
    fun `GIVEN a 404 error WHEN calling safely THEN returns not found`() =
        assertFailure(httpException(404), AppError.NOT_FOUND)

    @Test
    fun `GIVEN a 500 error WHEN calling safely THEN returns server error`() =
        assertFailure(httpException(500), AppError.SERVER)

    @Test
    fun `GIVEN another error WHEN calling safely THEN returns unknown`() =
        assertFailure(IllegalStateException(), AppError.UNKNOWN)

    @Test
    fun `GIVEN a cancellation WHEN calling safely THEN it is rethrown`() {
        // GIVEN
        val block: suspend () -> Unit = { throw CancellationException() }

        // WHEN
        val call = { runBlocking { safeCall(block) } }

        // THEN
        assertThrows(CancellationException::class.java) { call() }
    }

    private fun assertFailure(exception: Exception, expected: AppError) = runTest {
        // GIVEN
        val block: suspend () -> Unit = { throw exception }

        // WHEN
        val result = safeCall(block)

        // THEN
        assertEquals(Outcome.Failure(expected), result)
    }
}
