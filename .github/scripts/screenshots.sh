#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

launch
shot cities "Ankara"

# CI has no OpenWeatherMap key, so this checks the message a new user gets.
tap "London"
shot missing-key "Add OPENWEATHER_API_KEY to local.properties and build the app again."

# The back button returns to the list.
adb shell input keyevent KEYCODE_BACK
sleep 2
shot after-back "Ankara"
