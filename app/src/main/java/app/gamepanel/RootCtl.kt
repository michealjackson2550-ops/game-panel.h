package app.gamepanel
object RootCtl {
    fun su(cmd: String): String = runCatching {
        val p = ProcessBuilder("su", "-c", cmd).redirectErrorStream(true).start()
        val out = p.inputStream.bufferedReader().readText().trim()
        p.waitFor(); out
    }.getOrDefault("")
    fun hasRoot(): Boolean = su("id").contains("uid=0")
    private fun setCpuGov(g: String) = "for c in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; do echo $g > \$c 2>/dev/null; done"
    fun setMode(mode: String): String = when (mode) {
        "BEAST" -> { su("${setCpuGov("performance")}; echo performance > /sys/class/devfreq/13040000.mali/governor 2>/dev/null; echo performance > /sys/class/devfreq/mtk-dvfsrc-devfreq/governor 2>/dev/null; settings put system peak_refresh_rate 120; am kill-all; sync; echo 3 > /proc/sys/vm/drop_caches"); "BEAST ON" }
        "ECO" -> { su("${setCpuGov("powersave")}; echo simple_ondemand > /sys/class/devfreq/13040000.mali/governor 2>/dev/null; settings put system peak_refresh_rate 60; wm size reset"); "ECO ON" }
        else -> { su("${setCpuGov("sugov_ext")}; echo simple_ondemand > /sys/class/devfreq/13040000.mali/governor 2>/dev/null; echo simple_ondemand > /sys/class/devfreq/mtk-dvfsrc-devfreq/governor 2>/dev/null; settings put system peak_refresh_rate 90; wm size reset"); "BALANCED" }
    }
    fun setRes(pct: Int): String = when (pct) {
        75 -> { su("wm size 540x1200"); "Res: 75%" }
        85 -> { su("wm size 612x1360"); "Res: 85%" }
        else -> { su("wm size reset"); "Res: 100%" }
    }
    fun clearRam(): String { su("am kill-all; sync; echo 3 > /proc/sys/vm/drop_caches"); return "RAM Cleared" }
    fun stats(): String {
        val mhz = su("cat /sys/devices/system/cpu/cpu6/cpufreq/scaling_cur_freq 2>/dev/null || cat /sys/devices/system/cpu/cpu0/cpufreq/scaling_cur_freq").toLongOrNull()?.div(1000) ?: 0
        val temp = su("cat /sys/class/power_supply/battery/temp 2>/dev/null").toFloatOrNull()?.div(10f) ?: 0f
        val ram = su("awk '/MemAvailable/ {print int(\$2/1024)}' /proc/meminfo")
        val fps = su("dumpsys SurfaceFlinger --latency 2>/dev/null | awk 'NF==3 && \$2>0 {c++; if(c==1)a=\$2; b=\$2} END {if(c>2 && b>a) printf \"%.0f\", (c-1)*1e9/(b-a); else print \"--\"}'")
        return "${if(fps.isBlank())"--" else fps} FPS | ${"%.1f".format(temp)}C | ${mhz}MHz | ${ram}MB"
    }
}
