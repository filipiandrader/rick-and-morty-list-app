package com.far.rickandmortyexplorer.presentation.component

import androidx.annotation.StringRes
import com.far.rickandmortyexplorer.R
import com.far.rickandmortyexplorer.domain.model.AppError
import com.far.rickandmortyexplorer.domain.model.CharacterStatus

@get:StringRes
val AppError.messageRes: Int
    get() = when (this) {
        AppError.NO_CONNECTION -> R.string.error_no_connection
        AppError.NOT_FOUND -> R.string.error_not_found
        AppError.SERVER -> R.string.error_server
        AppError.UNKNOWN -> R.string.error_unknown
    }

@get:StringRes
val CharacterStatus.labelRes: Int
    get() = when (this) {
        CharacterStatus.ALIVE -> R.string.status_alive
        CharacterStatus.DEAD -> R.string.status_dead
        CharacterStatus.UNKNOWN -> R.string.status_unknown
    }