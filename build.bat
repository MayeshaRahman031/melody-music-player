@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoLogo -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\run.ps1" -Task build
set "result=%ERRORLEVEL%"
if not "%result%"=="0" echo Operation failed. Read the message above or README.md.
pause
exit /b %result%
