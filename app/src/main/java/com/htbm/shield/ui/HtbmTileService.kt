package com.htbm.shield.ui

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.htbm.shield.MainActivity
import com.htbm.shield.data.ShieldPreferences

/**
 * Quick Settings tile allowing the user to reopen HTBM even when the launcher icon is hidden.
 */
class HtbmTileService : TileService() {

    override fun onStartListening() {
        super.onStartListening()
        val langCode = ShieldPreferences(this).appLanguage.resolveCode()
        qsTile?.apply {
            state = Tile.STATE_ACTIVE
            label = when (langCode) {
                "ar" -> "درع HTBM"
                "en" -> "HTBM Shield"
                else -> "HTBM Kalkan"
            }
            updateTile()
        }
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        super.onClick()
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            startActivityAndCollapse(pendingIntent)
        } else {
            @Suppress("DEPRECATION")
            startActivityAndCollapse(intent)
        }
    }
}
