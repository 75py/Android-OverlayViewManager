"""How long after battery saver turns on does a bar that wrongly moves below the status bar really move?"""
import json, re, subprocess, time
P = "com.nagopy.android.overlaybatterybar.foss"; C = "com.nagopy.android.overlaybatterybar"
def sh(c): return subprocess.run(["adb", "shell", c], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=60).stdout.decode(errors="replace")
def frame():
    w = sh("dumpsys window windows"); i = [m.start() for m in re.finditer(r"  Window #", w)] + [len(w)]
    for a, b in zip(i, i[1:]):
        s = w[a:b]
        if P in s and re.search(r"APPLICATION_OVERLAY|ty=2038", s):
            m = re.search(r"[^a-zA-Z]frame=\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", s)
            if m: return list(map(int, m.groups()))
def watch(mode, secs):
    t0 = time.time(); last = None; log = []
    while time.time() - t0 < secs:
        sh(f"cmd power set-mode {mode}") if not log else None
        now = (sh("settings get global low_power").strip(), "".join(re.findall(r"mIsPowerSaveMode=\w+|Full.*?Enabled: \w+|mBatterySaverEnabled=\w+|Battery Saver is currently: \w+", sh("dumpsys power"))[:4]), frame())
        if now != last: log.append((round(time.time() - t0, 2), now)); last = now
    return log
subprocess.run(["adb", "install", "-r", "apk.apk"]); sh(f"appops set {P} SYSTEM_ALERT_WINDOW allow; pm grant {P} android.permission.POST_NOTIFICATIONS"); time.sleep(2)
sh(f"am start -n {P}/{C}.LookActivity -f 0x10008000 --ei thick 6"); time.sleep(4)
sh(f"am start -n {P}/{C}.LookActivity -f 0x10008000 --es page '#303030'"); time.sleep(4)
for k in range(5):
    print("BEFORE", frame()); sh("dumpsys battery unplug"); print("ON ", k, json.dumps(watch(1, 15)), flush=True)
    print("OFF", k, json.dumps(watch(0, 12)), flush=True); sh("dumpsys battery reset"); time.sleep(3)
b = sh("dumpsys activity broadcasts history"); i = b.find("POWER_SAVE_MODE_CHANGED"); print("BROADCAST", b[max(0, i - 300):i + 3500])
