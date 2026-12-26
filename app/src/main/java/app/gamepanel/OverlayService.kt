package app.gamepanel
import android.app.*; import android.content.*; import android.graphics.*; import android.os.*; import android.view.*; import android.widget.*
import kotlin.concurrent.thread
class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private lateinit var root: LinearLayout; private lateinit var pill: TextView; private lateinit var panel: LinearLayout; private lateinit var st: TextView
    private var open = false; @Volatile private var alive = true
    override fun onBind(i: Intent?) = null
    private fun btn(t: String, c: Int, fn: () -> Unit) = Button(this).apply { text = t; textSize = 11f; setTextColor(Color.WHITE); setBackgroundColor(c); setPadding(14,8,14,8); setOnClickListener { thread { val m = fn(); Handler(Looper.getMainLooper()).post { st.text = m } } } }
    private fun btnSync(t: String, c: Int, fn: () -> String) = Button(this).apply { text = t; textSize = 11f; setTextColor(Color.WHITE); setBackgroundColor(c); setPadding(14,8,14,8); setOnClickListener { thread { val m = fn(); Handler(Looper.getMainLooper()).post { st.text = m } } } }
    override fun onCreate() {
        super.onCreate()
        val ch = "gp"; getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(ch,"GamePanel",NotificationManager.IMPORTANCE_LOW))
        startForeground(1, Notification.Builder(this, ch).setContentTitle("GamePanel active").setSmallIcon(android.R.drawable.ic_media_play).build())
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START; x = 20; y = 180 }
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        pill = TextView(this).apply { text = "-- FPS"; textSize = 11f; setTextColor(Color.parseColor("#00f5d4")); setBackgroundColor(Color.parseColor("#cc0d1117")); setPadding(18,10,18,10) }
        st = TextView(this).apply { text = "Ready (mt6768)"; textSize = 11f; setTextColor(Color.parseColor("#f0883e")); setPadding(8,4,8,4) }
        panel = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; visibility = View.GONE; setBackgroundColor(Color.parseColor("#ee0d1117")); setPadding(14,10,14,10) }
        val r1 = LinearLayout(this).apply { addView(btnSync("ECO", Color.parseColor("#238636")){RootCtl.setMode("ECO")}); addView(btnSync("BAL", Color.parseColor("#1f6feb")){RootCtl.setMode("BAL")}); addView(btnSync("BEAST", Color.parseColor("#da3633")){RootCtl.setMode("BEAST")}) }
        val r2 = LinearLayout(this).apply { addView(btnSync("100%", Color.parseColor("#30363d")){RootCtl.setRes(100)}); addView(btnSync("85%", Color.parseColor("#30363d")){RootCtl.setRes(85)}); addView(btnSync("75%", Color.parseColor("#30363d")){RootCtl.setRes(75)}) }
        val r3 = LinearLayout(this).apply { addView(btnSync("CLEAR RAM", Color.parseColor("#6e40c9")){RootCtl.clearRam()}); addView(btn("CLOSE", Color.parseColor("#21262d")){ stopSelf() }) }
        panel.addView(st); panel.addView(r1); panel.addView(r2); panel.addView(r3)
        root.addView(pill); root.addView(panel)
        var ix=0; var iy=0; var tx=0f; var ty=0f; var moved=false
        pill.setOnTouchListener { _, e -> when(e.action) {
            MotionEvent.ACTION_DOWN -> { ix=lp.x; iy=lp.y; tx=e.rawX; ty=e.rawY; moved=false; true }
            MotionEvent.ACTION_MOVE -> { val dx=(e.rawX-tx).toInt(); val dy=(e.rawY-ty).toInt(); if(Math.abs(dx)>8||Math.abs(dy)>8) moved=true; lp.x=ix+dx; lp.y=iy+dy; wm.updateViewLayout(root,lp); true }
            MotionEvent.ACTION_UP -> { if(!moved){ open=!open; panel.visibility=if(open)View.VISIBLE else View.GONE }; true }
            else -> false
        }}
        wm.addView(root, lp)
        val ui = Handler(Looper.getMainLooper())
        thread { while(alive) { val s = RootCtl.stats(); ui.post { pill.text = s }; Thread.sleep(1000) } }
    }
    override fun onDestroy() { alive = false; runCatching { wm.removeView(root) }; super.onDestroy() }
}
