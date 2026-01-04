package com.yousful.eachdrop.ui.chat

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yousful.eachdrop.data.SessionManager
import com.yousful.eachdrop.data.repository.ChatRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.random.Random

class ChatViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val repository = ChatRepository()



    private val roomId: String =
        savedStateHandle["roomId"] ?: ""

    private val expiresAt: Long =
        savedStateHandle["expiresAt"] ?: 0L



    var remainingSeconds by mutableIntStateOf(0)
        private set

    var roomExpired by mutableStateOf(false)
        private set



    val messages = mutableStateListOf<String>()

    var inputText by mutableStateOf("")
        private set



    var onlineCount by mutableIntStateOf(0)
        private set



    private var nickname: String = ""
    private var userId: String = ""



    private var cleanupDone = false

    init {
        Log.d("EachDropVM", "Init → roomId=$roomId expiresAt=$expiresAt")

        calculateRemainingTime()
        startTimer()
        startListeningMessages()
        joinRoomPresence()
    }



    private fun calculateRemainingTime() {
        val now = System.currentTimeMillis()
        remainingSeconds = max(((expiresAt - now) / 1000).toInt(), 0)
        roomExpired = remainingSeconds == 0
    }

    private fun startTimer() {
        viewModelScope.launch {
            while (remainingSeconds > 0) {
                delay(1000)
                remainingSeconds--
                Log.d("EachDropTimer", "Remaining: $remainingSeconds")
            }

            Log.d("EachDropTimer", "TIMER FINISHED")

            roomExpired = true
            cleanupRoom()
        }
    }



    private fun cleanupRoom() {
        if (cleanupDone) {
            Log.d("EachDropCleanup", "Cleanup already done, skipping")
            return
        }

        if (roomId.isBlank()) {
            Log.e("EachDropCleanup", "RoomId empty, cannot cleanup")
            return
        }

        cleanupDone = true

        Log.d("EachDropCleanup", "Deleting messages & marking room inactive")

        repository.clearRoomMessages(
            roomId = roomId,
            onComplete = {
                Log.d("EachDropCleanup", "Messages deleted")
            },
            onError = {
                Log.e("EachDropCleanup", it.message ?: "Message delete failed")
            }
        )

        repository.markRoomInactive(roomId)
    }



    private fun joinRoomPresence() {
        if (roomId.isBlank()) return

        SessionManager.signInAnonymously(
            onSuccess = { uid ->
                userId = uid

                repository.addUserPresence(
                    roomId = roomId,
                    userId = userId
                )

                repository.listenOnlineCount(roomId) { count ->
                    onlineCount = count
                }
            },
            onError = {
                Log.e("EachDropPresence", it.message ?: "Auth failed")
            }
        )
    }

    fun leaveRoom() {
        if (roomId.isBlank() || userId.isBlank()) return

        repository.removeUserPresence(
            roomId = roomId,
            userId = userId
        )
    }



    private fun startListeningMessages() {
        if (roomId.isBlank()) return

        repository.listenMessages(
            roomId = roomId,
            onUpdate = { newMessages ->
                messages.clear()
                messages.addAll(
                    newMessages.map { "${it.senderId}: ${it.text}" }
                )
            },
            onError = {
                Log.e("EachDropMsg", it.message ?: "Listen failed")
            }
        )
    }

    fun sendMessage(context: Context) {
        if (inputText.isBlank() || roomExpired || roomId.isBlank()) return

        if (nickname.isBlank()) {
            nickname = getOrCreateNickname(context)
        }

        repository.sendMessage(
            roomId = roomId,
            messageText = inputText,
            senderId = nickname,
            onSuccess = {
                inputText = ""
            },
            onError = {
                Log.e("EachDropMsg", it.message ?: "Send failed")
            }
        )
    }



    private fun getOrCreateNickname(context: Context): String {
        val prefs = context.getSharedPreferences("eachdrop_user", Context.MODE_PRIVATE)
        val saved = prefs.getString("nickname", null)
        if (saved != null) return saved

        val newName = generateNickname()
        prefs.edit().putString("nickname", newName).apply()
        return newName
    }

    private fun generateNickname(): String {
        val adjectives = listOf(
            "Silent", "Blue", "Lost", "Hidden", "Calm", "Dark", "Gentle"
        )
        val nouns = listOf(
            "Fox", "Wave", "Echo", "Drop", "Wolf", "Leaf", "Shadow"
        )
        return adjectives.random() + nouns.random() + Random.nextInt(10, 99)
    }



    fun onInputChange(text: String) {
        inputText = text
    }

    fun formatTime(): String {
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }
}
