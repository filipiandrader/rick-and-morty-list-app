package com.far.rickandmortyexplorer.data.repository

import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.Outcome
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException
import java.net.HttpURLConnection.HTTP_NOT_FOUND

internal suspend fun <T> safeCall(block: suspend () -> T): Outcome<T> =
    try {
        Outcome.Success(block())
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Outcome.Failure(exception.toAppError())
    }

private fun Exception.toAppError(): AppError = when (this) {
    is IOException -> AppError.NO_CONNECTION
    is HttpException -> if (code() == HTTP_NOT_FOUND) AppError.NOT_FOUND else AppError.SERVER
    else -> AppError.UNKNOWN
}
