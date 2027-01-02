adb emu power capacity 50; adb logcat -G 16M; cd obb
timeout 800 ./gradlew :acceptance:connectedFossAcceptanceAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.nagopy.android.overlaybatterybar.acceptance.AcceptanceTest#barStaysVisibleInBatterySaver --console=plain 2>&1 | tail -40
adb logcat -d | grep -a "DIAG\|BatterySaver\|ANR in"
