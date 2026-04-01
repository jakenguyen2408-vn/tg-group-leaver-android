#!/usr/bin/env bash
# Downloads the prebuilt TDLib AAR for Android and places it in app/libs/
# Run this once before opening the project in Android Studio.
#
# Source: https://github.com/tdlib/td

set -e

TDLIB_VERSION="1.8.19"
AAR_URL="https://github.com/tdlib/td/releases/download/v${TDLIB_VERSION}/tdlib-android.zip"
DEST="$(dirname "$0")/../app/libs"

mkdir -p "$DEST"

echo "Downloading TDLib v${TDLIB_VERSION}..."
curl -L "$AAR_URL" -o /tmp/tdlib-android.zip

echo "Extracting..."
unzip -o /tmp/tdlib-android.zip -d /tmp/tdlib-android/

cp /tmp/tdlib-android/tdlib.aar "$DEST/tdlib.aar"
rm -rf /tmp/tdlib-android /tmp/tdlib-android.zip

echo "Done. TDLib AAR placed at app/libs/tdlib.aar"
