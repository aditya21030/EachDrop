package com.yousful.eachdrop.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

private const val ROUTE_ROOM_SELECT = "room_select"

@Composable
fun ChatScreen(
    navController: NavController,
    chatViewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current


    LaunchedEffect(chatViewModel.roomExpired) {
        if (chatViewModel.roomExpired) {
            chatViewModel.leaveRoom()

            navController.navigate(ROUTE_ROOM_SELECT) {
                popUpTo(ROUTE_ROOM_SELECT) { inclusive = true }
                launchSingleTop = true
            }
        }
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
        Column(modifier = Modifier.fillMaxSize()) {



            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(
                        text = "Anonymous Room",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${chatViewModel.onlineCount} online",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = chatViewModel.formatTime(),
                    color = Color(0xFFFF6B6B),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.width(12.dp))

                TextButton(
                    onClick = {
                        chatViewModel.leaveRoom()

                        navController.navigate(ROUTE_ROOM_SELECT) {
                            popUpTo(ROUTE_ROOM_SELECT) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("Leave", color = Color.White)
                }
            }



            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(chatViewModel.messages) { message ->
                    MessageBubble(text = message)
                }
            }



            ChatInput(
                text = chatViewModel.inputText,
                enabled = !chatViewModel.roomExpired,
                onTextChange = chatViewModel::onInputChange,
                onSendClick = { chatViewModel.sendMessage(context) }
            )
        }
    }
}



@Composable
private fun MessageBubble(text: String) {
    val parts = text.split(":", limit = 2)
    val sender = parts.getOrNull(0)?.trim().orEmpty()
    val message = parts.getOrNull(1)?.trim().orEmpty()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.1f),
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {

                if (sender.isNotBlank()) {
                    Text(
                        text = sender,
                        color = Color(0xFF6C63FF),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                Text(
                    text = message,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }
    }
}



@Composable
private fun ChatInput(
    text: String,
    enabled: Boolean,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        TextField(
            value = text,
            onValueChange = onTextChange,
            enabled = enabled,
            placeholder = { Text("Type anonymously…") },
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.1f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.1f),
                disabledContainerColor = Color.White.copy(alpha = 0.05f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                disabledTextColor = Color.White.copy(alpha = 0.4f),
                focusedPlaceholderColor = Color.White.copy(alpha = 0.5f),
                unfocusedPlaceholderColor = Color.White.copy(alpha = 0.5f)
            )
        )

        Spacer(modifier = Modifier.width(8.dp))

        Button(
            onClick = onSendClick,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6C63FF),
                disabledContainerColor = Color.Gray
            )
        ) {
            Text("Send")
        }
    }
}
