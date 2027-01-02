import re
p="obb/acceptance/src/main/java/com/nagopy/android/overlaybatterybar/acceptance/AcceptanceTest.kt"; s=open(p).read()
i=s.index("        device.executeShellCommand(\"dumpsys battery unplug\")\n        turnBatterySaverOn()"); j=s.index('        screenshot("battery-saver-off")')
s=s[:i]+'''        repeat(5) { k ->
            android.util.Log.i("DIAG", "$k before $before")
            device.executeShellCommand("dumpsys battery unplug")
            turnBatterySaverOn()
            val start = System.currentTimeMillis(); var last = ""
            fun watch(name: String, ms: Long) { val t = System.currentTimeMillis(); while (System.currentTimeMillis() - t < ms) {
                val now = "${findBar()} low_power=${device.executeShellCommand("settings get global low_power").trim()}"
                if (now != last) { last = now; android.util.Log.i("DIAG", "$k $name ${System.currentTimeMillis() - start} ms $now") }
            } }
            watch("on", 12000)
            if (k == 0) screenshot("battery-saver")
            setBatterySaver(0)
            watch("off", 6000)
            device.executeShellCommand("dumpsys battery reset"); Thread.sleep(3000)
        }
'''+s[j:]
open(p,"w").write(s)
p="obb/app/src/main/java/com/nagopy/android/overlaybatterybar/BatteryBarDelegate.kt"; s=open(p).read()
a="Build.VERSION.SDK_INT >= Build.VERSION_CODES.P || "; assert a in s; s=s.replace(a,"")
a="        val bar = calculateBatteryBarPositionAndWidth()\n\n"; assert a in s
s=s.replace(a,a+'        android.util.Log.i("DIAG", "app: saver=${powerManager.isPowerSaveMode} $bar")\n'); open(p,"w").write(s)
