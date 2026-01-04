package com.yousful.eachdrop.ui.room

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yousful.eachdrop.data.SessionManager
import com.yousful.eachdrop.data.repository.ChatRepository

@Composable
fun RoomSelectScreen(
    onRoomSelected: (roomId: String, expiresAt: Long) -> Unit
) {
    val repository = ChatRepository()

    fun handleRoomClick(durationMinutes: Int) {

        SessionManager.signInAnonymously(
            onSuccess = { userId ->

                repository.getOrCreateRoomByDuration(
                    durationMinutes = durationMinutes,
                    userId = userId,
                    onSuccess = { roomId, expiresAt ->
                        onRoomSelected(roomId, expiresAt)
                    },
                    onError = {
                        Log.e("EachDropRoom", it.message ?: "Failed to join room")
                    }
                )
            },
            onError = {
                Log.e("EachDropAuth", it.message ?: "Auth failed")
            }
        )
    }



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0F0C29),
                        Color(0xFF302B63),
                        Color(0xFF24243E)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(60.dp))

            Text(
                text = "Choose a Time Room",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Everyone choosing the same time joins together",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(40.dp))

            TimeButton(
                text = "10 Minutes",
                backgroundColor = Color(0xFF6C63FF)
            ) { handleRoomClick(10) }

            Spacer(modifier = Modifier.height(16.dp))

            TimeButton(
                text = "30 Minutes",
                backgroundColor = Color(0xFF4ECDC4)
            ) { handleRoomClick(30) }

            Spacer(modifier = Modifier.height(16.dp))

            TimeButton(
                text = "60 Minutes",
                backgroundColor = Color(0xFFFFC857)
            ) { handleRoomClick(60) }
        }
    }
}

@Composable
private fun TimeButton(
    text: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = backgroundColor)
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}
