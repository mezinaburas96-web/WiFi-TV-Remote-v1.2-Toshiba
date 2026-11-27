#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
d=$(mktemp -d)
trap 'rm -rf "$d"' EXIT
javac -d "$d" app/src/main/java/com/local/tvremote/Wire.java tests/WireTest.java
java -cp "$d" com.local.tvremote.WireTest
javac -d "$d" app/src/main/java/com/local/tvremote/Remote.java app/src/main/java/com/local/tvremote/VestelRemote.java tests/VestelTest.java
java -cp "$d" com.local.tvremote.VestelTest
javac -d "$d" app/src/main/java/com/local/tvremote/HardwareVolumeKeys.java tests/HardwareVolumeKeysTest.java
java -cp "$d" com.local.tvremote.HardwareVolumeKeysTest
