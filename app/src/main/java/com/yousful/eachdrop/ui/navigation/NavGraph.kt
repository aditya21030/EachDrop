package com.yousful.eachdrop.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.yousful.eachdrop.ui.chat.ChatScreen
import com.yousful.eachdrop.ui.room.RoomSelectScreen
import com.yousful.eachdrop.ui.splash.SplashScreen
import kotlinx.coroutines.delay

private const val ROUTE_SPLASH = "splash"
private const val ROUTE_ROOM_SELECT = "room_select"
private const val ROUTE_CHAT = "chat"

@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_SPLASH
    ) {



        composable(ROUTE_SPLASH) {
            SplashScreen()

            LaunchedEffect(Unit) {
                delay(2000)
                navController.navigate(ROUTE_ROOM_SELECT) {
                    popUpTo(ROUTE_SPLASH) { inclusive = true }
                }
            }
        }



        composable(ROUTE_ROOM_SELECT) {
            RoomSelectScreen(
                onRoomSelected = { roomId, expiresAt ->
                    navController.navigate("$ROUTE_CHAT/$roomId/$expiresAt")
                }
            )
        }


        composable(
            route = "$ROUTE_CHAT/{roomId}/{expiresAt}",
            arguments = listOf(
                navArgument("roomId") {
                    type = NavType.StringType
                },
                navArgument("expiresAt") {
                    type = NavType.LongType
                }
            )
        ) {
            ChatScreen(navController = navController)
        }
    }
}
