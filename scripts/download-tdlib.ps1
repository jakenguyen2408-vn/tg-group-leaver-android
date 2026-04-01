# Downloads the prebuilt TDLib AAR for Android and places it in app/libs/
# Run this once before opening the project in Android Studio.
# Usage: powershell -ExecutionPolicy Bypass -File scripts\download-tdlib.ps1

$TdlibVersion = "1.8.19"
$AarUrl = "https://github.com/tdlib/td/releases/download/v$TdlibVersion/tdlib-android.zip"
$Dest = "$PSScriptRoot\..\app\libs"
$TmpZip = "$env:TEMP\tdlib-android.zip"
$TmpDir = "$env:TEMP\tdlib-android"

New-Item -ItemType Directory -Force -Path $Dest | Out-Null

Write-Host "Downloading TDLib v$TdlibVersion..."
Invoke-WebRequest -Uri $AarUrl -OutFile $TmpZip

Write-Host "Extracting..."
Expand-Archive -Path $TmpZip -DestinationPath $TmpDir -Force

Copy-Item "$TmpDir\tdlib.aar" "$Dest\tdlib.aar" -Force
Remove-Item $TmpZip, $TmpDir -Recurse -Force

Write-Host "Done. TDLib AAR placed at app\libs\tdlib.aar"
