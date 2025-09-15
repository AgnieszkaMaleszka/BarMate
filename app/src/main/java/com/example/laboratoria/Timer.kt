package com.example.laboratoria
import TimerViewModel
import android.widget.Toast

import androidx.compose.material.icons.filled.Pause
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextAlign
import android.media.MediaPlayer
import androidx.compose.ui.platform.LocalContext

@Composable
fun Timer(timerViewModel: TimerViewModel)
{

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val totalTime = timerViewModel.totalTime
    val currentTime = timerViewModel.currentTime
    val isTimerRunning = timerViewModel.isTimerRunning
    val minutes = timerViewModel.minutes
    val seconds = timerViewModel.seconds
    val minuteState = rememberLazyListState(initialFirstVisibleItemIndex = minutes.toInt())
    val secondState = rememberLazyListState(initialFirstVisibleItemIndex = seconds.toInt())
    suspend fun snapToNearest(state: LazyListState) {
        val itemHeightPx = 40 // wysokość pojedynczego itema w dp
        val threshold = itemHeightPx / 2
        val offset = state.firstVisibleItemScrollOffset
        val index = state.firstVisibleItemIndex + if (offset > threshold) 1 else 0
        val target = index.coerceIn(0, 59)
        state.animateScrollToItem(target, scrollOffset = 0)
    }


    LaunchedEffect(Unit) {
        snapshotFlow { minuteState.isScrollInProgress }
            .collect { isScrolling: Boolean ->
                if (!isScrolling) {
                    snapToNearest(minuteState)
                    val newMinutes = minuteState.firstVisibleItemIndex.toLong()
                    val newSeconds = secondState.firstVisibleItemIndex.toLong()
                    timerViewModel.setFromScroll(min = newMinutes, sec = newSeconds)
                }
            }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { secondState.isScrollInProgress }
            .collect { isScrolling: Boolean ->
                if (!isScrolling) {
                    snapToNearest(secondState)
                    val newMinutes = minuteState.firstVisibleItemIndex.toLong()
                    val newSeconds = secondState.firstVisibleItemIndex.toLong()
                    timerViewModel.setFromScroll(min = newMinutes, sec = newSeconds)
                }
            }
    }

 /*   LaunchedEffect(isTimerRunning) {
        if (isTimerRunning) {
            val step = 200L
            while (timerViewModel.currentTime > 0 && timerViewModel.isTimerRunning) {
                delay(step)
                timerViewModel.currentTime = (timerViewModel.currentTime - step).coerceAtLeast(0L)
            }
            timerViewModel.isTimerRunning = false

            if (timerViewModel.currentTime <= 0L) {
                Toast.makeText(context, "Timer finished!", Toast.LENGTH_SHORT).show()
                val mediaPlayer = MediaPlayer.create(context, R.raw.alarm)
                mediaPlayer.start()
            }
        }
    }
*/
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(220.dp)
                .fillMaxWidth(),
        ) {
            CircularTimer(
                currentTime = timerViewModel.currentTime.toFloat(),
                totalTime = timerViewModel.totalTime.toFloat()
            )
            if (isTimerRunning || (timerViewModel.currentTime < totalTime && timerViewModel.isTimeSet)){
                Text(
                    text = "%02d:%02d".format(
                        ((timerViewModel.currentTime + 999) / 1000) / 60,
                        ((timerViewModel.currentTime + 999) / 1000) % 60
                    ),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                val itemHeight = 40.dp

                Row(
                    modifier = Modifier
                        .height(itemHeight * 3)
                        .wrapContentWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    LazyColumn(
                        state = minuteState,
                        modifier = Modifier
                            .width(50.dp)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(vertical = itemHeight), // padding na górze i dole
                    ) {
                        items(60) { value ->
                            Text(
                                text = "%02d".format(value),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (value == timerViewModel.minutes.toInt())
                                    MaterialTheme.colorScheme.onBackground
                                else
                                    MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier
                                    .height(itemHeight)
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                            )
                        }
                    }

                    Text(
                        text = ":",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .align(Alignment.CenterVertically)
                    )

                    LazyColumn(
                        state = secondState,
                        modifier = Modifier
                            .width(50.dp)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        contentPadding = PaddingValues(vertical = itemHeight),
                    ) {
                        items(60) { value ->
                            Text(
                                text = "%02d".format(value),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (value == timerViewModel.seconds.toInt())
                                    MaterialTheme.colorScheme.onBackground
                                else
                                    MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier
                                    .height(itemHeight)
                                    .wrapContentHeight(align = Alignment.CenterVertically)
                            )
                        }
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (isTimerRunning) {
                        timerViewModel.isTimerRunning = false
                    } else {
                        coroutineScope.launch {
                            if (!timerViewModel.isTimeSet) {
                                snapToNearest(minuteState)
                                snapToNearest(secondState)

                                val min = minuteState.firstVisibleItemIndex.toLong()
                                val sec = secondState.firstVisibleItemIndex.toLong()
                                timerViewModel.setFromScroll(min = min, sec = sec)
                            }
                            timerViewModel.startTimer(context)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isTimerRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier
                    .width(100.dp)
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = if (isTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isTimerRunning) "Pause" else "Play"
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = {
                    timerViewModel.resetTimer()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier
                    .width(100.dp)
                    .height(50.dp)
                //     .background(MaterialTheme.colorScheme.secondary)
            ) {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = "Reset",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
fun CircularTimer(currentTime: Float, totalTime: Float, strokeWidth: Float = 12f) {
    val baseColor = MaterialTheme.colorScheme.onPrimary
    val baseColor2 = MaterialTheme.colorScheme.primary

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        Canvas(modifier = Modifier.size(200.dp)) {
            drawArc(
                color = baseColor,
                startAngle = -215f,
                sweepAngle = 250f,
                useCenter = false,
                size = Size(size.width, size.height),
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = baseColor2,
                startAngle = -215f,
                sweepAngle = if (totalTime > 0) 250f * (currentTime / totalTime) else 0f,
                useCenter = false,
                size = Size(size.width, size.height),
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        }
    }
}