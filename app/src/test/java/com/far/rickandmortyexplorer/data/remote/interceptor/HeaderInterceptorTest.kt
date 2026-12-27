package com.far.rickandmortyexplorer.data.remote.interceptor

import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class HeaderInterceptorTest {

    private val chain = mockk<Interceptor.Chain>()
    private val interceptor = HeaderInterceptor()

    @Test
    fun `GIVEN a request WHEN intercepting THEN it proceeds with the accept json header`() {
        // GIVEN
        val sent = slot<Request>()
        val response = mockk<Response>()
        every { chain.request() } returns Request.Builder().url("https://example.test/").build()
        every { chain.proceed(capture(sent)) } returns response

        // WHEN
        val result = interceptor.intercept(chain)

        // THEN
        assertSame(response, result)
        assertEquals("application/json", sent.captured.header("Accept"))
    }
}
