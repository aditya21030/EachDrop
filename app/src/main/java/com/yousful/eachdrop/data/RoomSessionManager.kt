package com.yousful.eachdrop.data

import android.content.Context

object RoomSessionManager {

    private const val PREF_NAME = "room_session"
    private const val KEY_ROOM_ID = "active_room_id"
    private const val KEY_EXPIRES_AT = "expires_at"

    fun saveRoom(context: Context, roomId: String, expiresAt: Long) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_ROOM_ID, roomId)
            .putLong(KEY_EXPIRES_AT, expiresAt)
            .apply()
    }

    fun getActiveRoom(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)

        return if (System.currentTimeMillis() < expiresAt) {
            prefs.getString(KEY_ROOM_ID, null)
        } else {
            clear(context)
            null
        }
    }

    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
    }

    fun getExpiresAt(context: Context): Long? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT, 0L)
        return if (expiresAt > System.currentTimeMillis()) expiresAt else null
    }


}
