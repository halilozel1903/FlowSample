#!/usr/bin/env bash
source "$(dirname "$0")/lib.sh"

launch
sleep 18 # the countdown takes 13 seconds, the last operator 2 more
shot countdown "Multiples of 4, squared: 144, 64, 16, 0"
tap "LiveData: 0"
tap "StateFlow: 0"
tap "StateFlow: 1"
tap "SharedFlow: send an event"
adb exec-out screencap -p > screenshots/event.png
