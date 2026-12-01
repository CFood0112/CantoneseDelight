@echo off
setlocal
cd /d "%~dp0"

set "CD_CLIENT_LOADER="
if /i "%~1"=="Fabric" set "CD_CLIENT_LOADER=Fabric"
if /i "%~1"=="NeoForge" set "CD_CLIENT_LOADER=NeoForge"
if defined CD_CLIENT_LOADER goto launch
if not "%~1"=="" goto usage

echo.
echo Cantonese Delight - Minecraft 1.21.1
echo.
echo   1. Start Fabric client
echo   2. Start NeoForge client
echo   Q. Exit
echo.
choice /c 12Q /n /m "Choose [1/2/Q]: "
if errorlevel 3 exit /b 0
if errorlevel 2 goto neoforge
set "CD_CLIENT_LOADER=Fabric"
goto launch

:neoforge
set "CD_CLIENT_LOADER=NeoForge"

:launch
echo.
echo Launching %CD_CLIENT_LOADER% using the latest built production JAR...
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\Start-ManualClient.ps1" -Loader "%CD_CLIENT_LOADER%"
set "CD_CLIENT_EXIT=%ERRORLEVEL%"
if "%CD_CLIENT_EXIT%"=="0" exit /b 0
echo.
echo Client startup or execution failed. See the error above.
echo Logs are in the selected 1.21.1-* environment directory.
pause
exit /b %CD_CLIENT_EXIT%

:usage
echo Usage: Start-Client.cmd [Fabric^|NeoForge]
pause
exit /b 2
