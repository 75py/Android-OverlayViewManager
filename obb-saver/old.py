"""Overlay Battery Bar with its red bar in battery saver on old Android, without SystemUI's demo mode, which would hide how battery saver paints the status bar."""
import io, json, os, re, subprocess, sys, time, traceback
from PIL import Image
P = "com.nagopy.android.overlaybatterybar.foss"; C = "com.nagopy.android.overlaybatterybar"
API = sys.argv[1]; OUT = f"obb-saver/results/{API}"; os.makedirs(OUT, exist_ok=True)
def adb(*a, t=120): return subprocess.run(["adb", *a], stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=t).stdout
def sh(c): return adb("shell", c).decode(errors="replace")
def shot(): return Image.open(io.BytesIO(subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=subprocess.PIPE, timeout=60).stdout)).convert("RGB")
def frame():
    w = sh("dumpsys window windows"); i = [m.start() for m in re.finditer(r"  Window #", w)] + [len(w)]
    for a, b in zip(i, i[1:]):
        s = w[a:b]
        if P in s and re.search(r"APPLICATION_OVERLAY|ty=(2038|2006|SYSTEM_OVERLAY)", s):
            m = re.search(r"(?:mFrame|[^a-zA-Z]frame)=\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", s)
            if m: return list(map(int, m.groups()))
            print("NO FRAME", s[:1500])
def saver(on):
    for _ in range(20):
        sh(f"settings put global low_power {int(on)}" if API < "26" else f"cmd power set-mode {int(on)}"); time.sleep(.5)
        if (sh("settings get global low_power").strip() == "1") == on: return
    raise SystemExit("battery saver does not change")
def look(extra): print(sh(f"am start -n {P}/{C}.LookActivity -f 0x10008000 {extra}").strip().splitlines()[-3:]); time.sleep(4)  # -W never returns on old Android for a screen that closes at once
rows = []
def record(name):
    time.sleep(3); im = shot(); im.save(f"{OUT}/{name}.png"); f = frame(); w = im.size[0]
    r = dict(name=name, screen=im.size, bar=f, status=im.getpixel((w // 2, 30)))
    if f: y = (f[1] + f[3]) // 2; r.update(remaining=im.getpixel((f[0] + 30, y)), used=im.getpixel((min(f[2], w) - 30, y)), above=im.getpixel((w // 2, f[1] - 2)) if f[1] > 2 else None, below=im.getpixel((w // 2, f[3] + 2)))
    rows.append(r); print(json.dumps(r), flush=True)
def main():
    for a in (("power", "capacity", "20"), ("power", "ac", "off"), ("power", "status", "discharging")): print(adb("emu", *a))
    sh("dumpsys battery unplug; svc power stayon true; settings put system screen_off_timeout 1800000; settings put system accelerometer_rotation 0")
    print(adb("install", "-r", "apk.apk", t=180)); sh(f"appops set {P} SYSTEM_ALERT_WINDOW allow"); time.sleep(3)
    for thick in (6, 20):
        look(f"--ei limit 30 --ei thick {thick}")
        for r, way in ((0, "portrait"), (1, "landscape")):
            sh(f"settings put system user_rotation {r}"); time.sleep(3)
            look("--es page '#FFFFFF'")
            for on in (False, True): saver(on); record(f"{way}-{thick}px-{'on' if on else 'off'}")
            saver(False)
    # How long the bar is hidden while the saver changes: a video has a picture for each change of the screen
    sh("settings put system user_rotation 0"); time.sleep(3); look("--es page '#FFFFFF'"); adb("emu", "power", "capacity", "20")
    v = subprocess.Popen(["adb", "shell", "screenrecord --time-limit 24 --bit-rate 12000000 /data/local/tmp/v.mp4"]); time.sleep(3)
    for k in range(6): saver(k % 2 == 0); time.sleep(2.2)
    v.wait(60); adb("pull", "/data/local/tmp/v.mp4", "/tmp/v.mp4")
    o = subprocess.run("ffmpeg -v error -y -i /tmp/v.mp4 -vf showinfo,crop=iw:200:0:0 -vsync 0 /tmp/f%05d.png 2>&1; ffmpeg -i /tmp/v.mp4 -vf showinfo -vsync 0 -f null - 2>&1 | grep -o 'pts_time:[0-9.]*'", shell=True, stdout=subprocess.PIPE, text=True).stdout
    times = [float(x.split(":")[1]) for x in o.split("\n") if x.startswith("pts_time")]
    last = None; log = []
    for n, t in enumerate(times, 1):
        im = Image.open(f"/tmp/f{n:05d}.png").convert("RGB"); w, h = im.size
        ys = [y for y in range(0, 190) if (lambda c: c[0] > 60 and c[1] < 75 and c[2] < 75 and c[0] < 200)(im.getpixel((w - 60, y)))]  # the dark red part, which looks like no status bar
        state = dict(dark_red_rows=[ys[0], ys[-1]] if ys else None, status=im.getpixel((w // 2, 40)))
        key = (str(state["dark_red_rows"]), tuple(v // 24 for v in state["status"]))
        if key != last: log.append(dict(t=t, **state)); last = key; im.save(f"{OUT}/video-{len(log):02d}.png")
    print("VIDEO", len(times), json.dumps(log)); json.dump(dict(rows=rows, video=log, frames=len(times)), open(f"{OUT}/rows.json", "w"), indent=1)
try: main()
except BaseException: traceback.print_exc(file=sys.stdout); shot().save(f"{OUT}/failed.png"); print(sh("logcat -b crash -d | tail -40"))
json.dump(rows, open(f"{OUT}/shots.json", "w"), indent=1)
