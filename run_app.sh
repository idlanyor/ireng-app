#!/bin/bash
# Script to build, install, and run the Android app on a connected device
set -e

echo "=== 1. Building and Installing App... ==="
./gradlew installDebug

echo "=== 2. Launching App on Device... ==="
# Launch MainActivity using ADB
adb shell am start -n com.aistudio.irengcloudmanager.wfnyzb/com.example.MainActivity

echo "=== Success! App is now running on your device. ==="
