package gui

import androidx.compose.foundation.layout.Row
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.concurrent.thread
import kotlin.time.Duration.Companion.seconds

fun main()  = application{
    Window(onCloseRequest = ::exitApplication) {
        val scope = rememberCoroutineScope()
        var job by remember { mutableStateOf<Job?>(null) }
        val clickable = job==null
        Row {
            Button(
                enabled = clickable,
                onClick = {
                    println("Click")
                    job = scope.launch {
                        repeat(5) {
                            print('.')
                            delay(1.seconds)
                        }
                        job = null
                    }
                }
            ) { Text("Click me") }
            Checkbox(checked = clickable, enabled = !clickable,
                onCheckedChange = {
                    job?.cancel().also { job = null }
                }
            )
        }
    }
}