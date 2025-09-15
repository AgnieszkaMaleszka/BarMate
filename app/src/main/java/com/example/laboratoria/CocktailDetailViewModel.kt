package com.example.laboratoria
import TimerViewModel
import android.util.Log
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.State
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.lifecycle.MutableLiveData
class CocktailDetailViewModel : ViewModel() {
    private val _checkedState = mutableStateListOf<Boolean>()
    val checkedState: List<Boolean> get() = _checkedState

    private val _activeTimerIndex = mutableStateOf<Int?>(null)
    val activeTimerIndex: State<Int?> = _activeTimerIndex

    private val _timerStates = mutableStateListOf<TimerState>()
    val timerStates: List<TimerState> get() = _timerStates

    private val _tutorial = mutableStateListOf<Pair<Int, String>>()
    val tutorial: List<Pair<Int, String>> get() = _tutorial

    private val _perStepTimers = mutableMapOf<Int, TimerViewModel>()
    fun getTimer(index: Int): TimerViewModel {
        return _perStepTimers.getOrPut(index) { TimerViewModel() }
    }

    private var isInitialized = false

    fun initialize(numberOfIngeredients: Int, numberOfSteps: Int, tutorialData: List<Pair<Int, String>>) {
        if (isInitialized) return

        _checkedState.clear()
        _checkedState.addAll(List(numberOfIngeredients) { false })

        _timerStates.clear()
        _timerStates.addAll(List(numberOfSteps) { TimerState(timeRemaining = 0L, isRunning = false) })

        _tutorial.clear()
        _tutorial.addAll(tutorialData)

        isInitialized = true
    }


    fun toggleCheckbox(index: Int, isChecked: Boolean) {
        _checkedState[index] = isChecked
    }

    fun toggleTimer(index: Int) {
        val timerState = _timerStates[index]
        if (timerState.isRunning) {
            // Timer był włączony - zatrzymaj i zresetuj
            val initialTime = tutorial[index].first * 60L * 1000L
            _timerStates[index] = timerState.copy(isRunning = false, timeRemaining = initialTime)
            _activeTimerIndex.value = null
        } else {
            if (timerState.timeRemaining == 0L) {
                val initialTime = tutorial[index].first * 60L * 1000L
                _timerStates[index] = timerState.copy(isRunning = true, timeRemaining = initialTime)
            } else {
                _timerStates[index] = timerState.copy(isRunning = true)
            }
            startTimer(index)
            _activeTimerIndex.value = index
        }
    }



    private fun startTimer(index: Int) {
        viewModelScope.launch {
            while (_timerStates[index].isRunning && _timerStates[index].timeRemaining > 0L) {
                delay(1000L)
                val newState = _timerStates[index].copy(timeRemaining = _timerStates[index].timeRemaining - 1000L)
                _timerStates[index] = newState
            }
        }
    }

    fun isTimerVisible(index: Int): Boolean {
        return _activeTimerIndex.value == index
    }

    private val _isFavorite = MutableLiveData(false)
    val isFavorite: LiveData<Boolean> get() = _isFavorite
/*
    fun toggleFavoriteDrink(context: Context, drinkName: String) {
        val favorites = getFavoriteDrinks(context).toMutableSet()

        if (favorites.contains(drinkName)) {
            // Usuń z ulubionych
            favorites.remove(drinkName)
        } else {
            // Dodaj do ulubionych
            favorites.add(drinkName)
        }

        // Zapisz zmiany
        val sharedPreferences = context.getSharedPreferences("favorites", Context.MODE_PRIVATE)
        sharedPreferences.edit().putStringSet("favorite_drinks", favorites).apply()
    }*/

}

data class TimerState(
    val timeRemaining: Long,
    val isRunning: Boolean
)
