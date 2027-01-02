set -u
adb install -r "$(find sample/build/outputs/apk/debug -name '*.apk' | head -1)"
adb install -r "$(find sample/build/outputs/apk/androidTest -name '*.apk' | head -1)"
I=$(adb shell pm list instrumentation | tr -d '\r' | grep overlayviewmanager | head -1 | sed 's/instrumentation:\([^ ]*\).*/\1/')
echo "$I"; C=com.nagopy.android.overlayviewmanager.sample.DragGeometryTest; end=$((SECONDS + 3000)); n=0; bad=0
while [ $SECONDS -lt $end ] && [ $bad -lt 6 ]; do
  n=$((n+1)); adb logcat -c
  out=$(adb shell am instrument -w -e class $C "$I" | tr -d '\r')
  if echo "$out" | grep -q "^OK ("; then echo "RESULT $n $(echo "$out" | grep '^OK (')"; else
    bad=$((bad+1)); echo "RESULT $n FAILED"; echo "$out" | grep -vE "^\s+at (androidx|java|android|org.junit)" | head -40
    t=$(echo "$out" | grep -m1 -oE "^[0-9]+\) [A-Za-z_]+" | sed 's/.* //')
    adb logcat -d -v time | sed -n "/started: $t(/,/finished: $t(/p" | grep -vE "Choreographer|chatty" | cut -c1-220 | tail -250
  fi
done
