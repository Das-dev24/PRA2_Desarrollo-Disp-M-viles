package edu.uoc.uocludoteca.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.uoc.uocludoteca.model.DataSource
import edu.uoc.uocludoteca.model.DataSourceFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CollectionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<CollectionUiState>(CollectionUiState.Loading)
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    fun loadGames() {
        if (_uiState.value is CollectionUiState.Success) return

        viewModelScope.launch {
            _uiState.value = CollectionUiState.Loading
            try {
                //BEGIN-CODE-UOC-3.1
                //val dataSource = DataSourceFactory.getDataSource(DataSource.DataSourceType.HARDCODED)
                val dataSource = DataSourceFactory.getDataSource(DataSource.DataSourceType.FIRESTORE)

                //END-CODE-UOC-3.1
                dataSource.loadModelAsync()
                _uiState.value = CollectionUiState.Success(dataSource.getGames().toList())
            } catch (e: Exception) {
                _uiState.value = CollectionUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun saveAndRefreshGame(gameId: String) {
        viewModelScope.launch {
            try {
                val dataSource = DataSource.getInstance()
                dataSource.recalculate(gameId)
                dataSource.saveChallengesAsync(gameId)
                _uiState.value = CollectionUiState.Success(dataSource.getGames().toList())
            } catch (e: Exception) {
                _uiState.value = CollectionUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun addGame(id: String, name: String, players: String, minutes: Int) {
        viewModelScope.launch {
            try {
                val dataSource = DataSource.getInstance()
                dataSource.addGameAsync(id, name, players, minutes)
                _uiState.value = CollectionUiState.Success(dataSource.getGames().toList())
            } catch (e: Exception) {
                _uiState.value = CollectionUiState.Error(e.message ?: "Unknown error")
            }
        }
    }
}
