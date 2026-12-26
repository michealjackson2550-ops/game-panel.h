package app.gamepanel
import android.app.*; import android.content.*; import android.graphics.Color; import android.net.Uri; import android.os.Bundle; import android.provider.Settings; import android.widget.*
import kotlin.concurrent.thread
class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val v = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(44,70,44,44); setBackgroundColor(Color.parseColor("#0d1117")) }
        val info = TextView(this).apply { text = "GamePanel (mt6768 Root)"; textSize = 20f; setTextColor(Color.parseColor("#00f5d4")); setPadding(0,0,0,20) }
        val out = TextView(this).apply { text = "Tap Test Root first."; setTextColor(Color.WHITE); setPadding(0,20,0,20) }
        fun b(t: String, c: Int, fn: () -> Unit) = Button(this).apply { text = t; setBackgroundColor(c); setTextColor(Color.WHITE); setOnClickListener { fn() } }
        v.addView(info)
        v.addView(b("Grant Overlay Permission", Color.parseColor("#1f6feb")) { startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) })
        v.addView(b("Test Root", Color.parseColor("#30363d")) { thread { val ok = RootCtl.hasRoot(); runOnUiThread { out.text = if(ok) "ROOT OK! Ready." else "Root denied — grant in Magisk." } } })
        v.addView(b("Cool Down Now (BALANCED)", Color.parseColor("#238636")) { thread { val m = RootCtl.setMode("BAL"); runOnUiThread { out.text = "Switched to $m (sugov_ext)" } } })
        v.addView(b("LAUNCH GAME PANEL", Color.parseColor("#da3633")) {
            if (!Settings.canDrawOverlays(this)) out.text = "Enable Overlay Permission first!"
            else { startForegroundService(Intent(this, OverlayService::class.java)); moveTaskToBack(true) }
        })
        v.addView(out); setContentView(v)
    }
}
