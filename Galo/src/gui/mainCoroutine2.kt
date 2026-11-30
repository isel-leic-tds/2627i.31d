package gui

import androidx.compose.foundation.layout.Row
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlin.concurrent.thread

fun main()  = application{
    var clickable by mutableStateOf(true)
    Window(onCloseRequest = ::exitApplication) {
        Row {
            Button(
                enabled = clickable,
                onClick = {
                    println("Click")
                    clickable = false
                    val _ = thread { // Pode não funcionar
                        repeat(5) { print('.'); Thread.sleep(1000) }
                        clickable = true
                    }
                }
            ) { Text("Click me") }
            Checkbox(checked = clickable, enabled = !clickable,
                onCheckedChange = { clickable = true }
            )
        }
    }
}