package ph.edu.comteq.jokesapiclient

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class JokesUiState{
    object Idle: JokesUiState() // Initial State
    object Loading: JokesUiState() // Fetching Data
    data class Success(val jokes: List<Joke>): JokesUiState() // Data fetched successful
    data class Error(val message: String): JokesUiState() // Failed
}

class JokesViewModel: ViewModel() {
    private val api = RetroFitInstance.jokeApi

    // private only: only viewmodel cam change
    private val _uiState = MutableStateFlow<JokesUiState>(JokesUiState.Idle)

    // public: can be observed by UI
    val uiState: StateFlow<JokesUiState> = _uiState.asStateFlow()

    // fetch jokes
    fun getJokes(){
        viewModelScope.launch {
            _uiState.value = JokesUiState.Loading
            try {
                val jokes = api.getJokes()
                _uiState.value = JokesUiState.Success(jokes)
            } catch (e: Exception) {
                _uiState.value = JokesUiState.Error(
                    e.message ?: "Unknown error"
                )
            }
        }
    }

    fun addJoke(setup: String, punchline: String){
        viewModelScope.launch {
            try{
                val newJoke = Joke(id = null, setup = setup, punchline = punchline)
                api.addJoke(newJoke)
                getJokes()
            }catch (e: Exception){
                _uiState.value = JokesUiState.Error(
                    e.message ?: "Failed to add joke"
                )
            }
        }
    }

    fun deleteJoke(id: Int){
        viewModelScope.launch {
            try{
                api.deleteJoke(id)
                getJokes()
            }catch (e: Exception){
                _uiState.value = JokesUiState.Error(
                    "Failed to delete joke: ${e.message ?: "Unknown Error"}"
                )
            }
        }
    }

    fun updateJoke(id: Int, setup: String, punchline: String){
        viewModelScope.launch {
            try{
                val updatedJoke = Joke(id = id, setup = setup, punchline = punchline)
                api.updateJoke(id, updatedJoke)
                getJokes()
            }catch (e: Exception){
                _uiState.value = JokesUiState.Error(
                    "Failed to update joke: ${e.message ?: "Unknown Error"}"
                )
            }
        }
    }

}