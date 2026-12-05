package app.usbdebugtoggle

import android.app.Activity
import android.app.StatusBarManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

/** 顯示權限狀態與授權指令，並協助把方塊加入快速設定面板。 */
class MainActivity : Activity() {

    private lateinit var adb: AdbSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        adb = AdbSettings(this)

        val command = TileLogic.grantCommand(packageName)
        findViewById<TextView>(R.id.command).text = command

        findViewById<Button>(R.id.copy).setOnClickListener {
            getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText("adb", command))
            Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show()
        }

        val addTile = findViewById<Button>(R.id.add_tile)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            addTile.setOnClickListener { requestAddTile() }
        } else {
            addTile.visibility = View.GONE
        }
    }

    override fun onResume() {
        super.onResume()
        val granted = adb.hasPermission()
        findViewById<TextView>(R.id.permission_status).setText(
            if (granted) R.string.permission_granted else R.string.permission_missing,
        )
        findViewById<TextView>(R.id.adb_status).setText(
            if (adb.isEnabled()) R.string.adb_status_on else R.string.adb_status_off,
        )
    }

    private fun requestAddTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, UsbDebugTileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_tile),
            mainExecutor,
        ) { }
    }
}
