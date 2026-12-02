package edu.uoc.uocludoteca.viewmodel

import edu.uoc.uocludoteca.model.ModGame

sealed class CollectionUiState {

    object Loading : CollectionUiState()

    data class Success(val games: List<ModGame>) : CollectionUiState()

    data class Error(val message: String) : CollectionUiState()
}
