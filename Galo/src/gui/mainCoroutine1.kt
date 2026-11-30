package gui

import androidx.compose.material3.*
import androidx.compose.ui.window.*

fun log(label: String) { println("$label: ${Thread.currentThread().name}") }

fun main() {
    log("start")
    application(exitProcessOnExit = false) {
        log("App1")
        Window(onCloseRequest = ::exitApplication) {
            Button(onClick = { log("Click")}) { Text("Ok") }
        }
        log("App2")
    }
    log("end")
}