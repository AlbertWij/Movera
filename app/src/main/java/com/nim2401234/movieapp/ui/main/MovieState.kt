package com.nim2401234.movieapp.ui.main

sealed class MovieState {
    object Loading : MovieState()
    data class Success(val count: Int) : MovieState()
    data class Error(val message: String) : MovieState()
}
