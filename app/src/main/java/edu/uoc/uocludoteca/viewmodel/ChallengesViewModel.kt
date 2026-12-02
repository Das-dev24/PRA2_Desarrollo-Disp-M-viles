package edu.uoc.uocludoteca.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.uoc.uocludoteca.model.DataSource
import edu.uoc.uocludoteca.model.ModChallenge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChallengesViewModel : ViewModel() {

    private val _challenges = MutableStateFlow<List<ModChallenge>>(emptyList())
    val challenges: StateFlow<List<ModChallenge>> = _challenges.asStateFlow()

    private val _level = MutableStateFlow(0)
    val level: StateFlow<Int> = _level.asStateFlow()

    fun loadChallenges(gameId: String) {
        if (_challenges.value.isNotEmpty()) return

        viewModelScope.launch {
            val dataSource = DataSource.getInstance()
            dataSource.loadChallengesAsync(gameId)
            _challenges.value = dataSource.getChallenges(gameId).toList()
            _level.value = dataSource.recalculate(gameId)
        }
    }

    fun onChallengeChanged(gameId: String) {
        _level.value = DataSource.getInstance().recalculate(gameId)
    }
}
