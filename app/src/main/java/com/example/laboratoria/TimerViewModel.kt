import android.content.Context
import android.media.MediaPlayer
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewModelScope
import com.example.laboratoria.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class TimerViewModel : ViewModel() {
    var totalTime by mutableStateOf(0L)
    var currentTime by mutableStateOf(0L)
    var minutes by mutableStateOf(0L)
    var seconds by mutableStateOf(0L)
    var isTimerRunning by mutableStateOf(false)
    var isInitialized by mutableStateOf(false)
    var isTimeSet by mutableStateOf(false)

    fun initializeOnceFromStepTime(ms: Long) {
        if (!isInitialized) {
            totalTime = ms
            currentTime = ms
            minutes = (ms / 1000) / 60
            seconds = (ms / 1000) % 60
            isTimerRunning = false
            isInitialized = true
        }
    }

    fun reset() {
        totalTime = 0L
        currentTime = 0L
        minutes = 0L
        seconds = 0L
        isTimerRunning = false
        isInitialized = false
    }

    fun startTimer(context: Context) {
        isTimerRunning = true
        viewModelScope.launch {
            val step = 200L
            while (currentTime > 0 && isTimerRunning) {
                delay(step)
                currentTime = (currentTime - step).coerceAtLeast(0L)
            }
            isTimerRunning = false

            if (currentTime <= 0L) {
                try {
                    Toast.makeText(context, "Timer finished!", Toast.LENGTH_SHORT).show()
                    val mediaPlayer = MediaPlayer.create(context, R.raw.alarm)
                    mediaPlayer?.start()
                } catch (e: Exception) {
                    Log.e("TIMER", "Failed to play sound", e)
                }
            }
        }
    }


    fun resetTimer() {
        currentTime = totalTime
        isTimerRunning = false
        isTimeSet = false
    }


    fun setFromScroll(min: Long, sec: Long) {
        if (!isTimerRunning) {
            minutes = min
            seconds = sec
            totalTime = (min * 60 + sec) * 1000L
            currentTime = totalTime
            isTimeSet = true
        }
    }

}




