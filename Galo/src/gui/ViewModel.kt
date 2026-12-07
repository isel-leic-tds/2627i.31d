package gui

import androidx.compose.runtime.*
import kotlinx.coroutines.*
import model.*
import storage.TextFileStorage
import storage.mongo.*
import kotlin.time.Duration.Companion.seconds

enum class EditFor(val text:String) { START("start"), JOIN("join") }

open class ViewModel(gs: GameStorage){
    var clash by mutableStateOf(Clash(gs))
    private set

    val isRun get() = clash is ClashRun
    val game get() = (clash as ClashRun).game
    val sidePlayer get() = (clash as ClashRun).side
    val canNew get() = clash is ClashRun && clash.canNew

    private fun exec( fx: Clash.()-> Clash ) {
        try{ clash = clash.fx() }
        catch (e: IllegalStateException) { errorMessage = e.message }
    }

    var editNameFor by mutableStateOf<EditFor?>(null)
    private set
    fun start() { editNameFor = EditFor.START }
    fun join() { editNameFor = EditFor.JOIN }
    fun cancelEdit() { editNameFor = null }
    fun action(name: Name) = exec {
        when (editNameFor as EditFor) {
            EditFor.START -> start(name)
            EditFor.JOIN -> join(name)
        }.also {
            cancelWaiting()
            editNameFor = null
            waitForOther()
        }
    }

    var errorMessage by mutableStateOf<String?>(null)
    private set
    fun hideError() { errorMessage = null }

    fun play(pos: Position) = exec { play(pos) }.also { waitForOther() }
    fun newBoard() = exec { if (!showScore) newBoard() else clash }
    //fun refresh() = exec { refresh() }
    open fun exit() = exec {
        cancelWaiting()
        clash.also { deleteIfOwner() }
    }

    var showScore by mutableStateOf(false)
    private set
    fun hideScore() { showScore = false }
    fun showScore() { showScore = true }

    private var waiting by mutableStateOf<Job?>(null)

    val isWaiting get() = waiting!=null

    lateinit var scope: CoroutineScope

    private fun waitForOther() {
        waiting = scope.launch{
            while(!canNew) {
                delay(3.seconds)
                try { clash = clash.refresh() }
                catch (_: NoChange) { }
                catch (e: IllegalStateException) {
                    errorMessage = e.message
                    if (e is NoGame)
                        clash = Clash(clash.gs)
                    break
                }
            }
            waiting = null
        }
    }
    private fun cancelWaiting() {
        waiting?.cancel()
        waiting = null
    }
}

const val baseName = "games"

class TextFileViewModel
    : ViewModel(TextFileStorage(baseName, GameSerializer))

@SuppressWarnings("unused")
class MongoViewModel(val driver: MongoDriver = MongoDriver())
    :ViewModel(MongoStorage(baseName, driver ,GameSerializer))
{
    override fun exit() {
        super.exit()
        driver.close()
    }
}



