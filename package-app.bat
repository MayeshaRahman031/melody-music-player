@echo off
setlocal
cd /d "%~dp0"

set "MVN=mvn"
if exist ".tools\apache-maven-3.9.9\bin\mvn.cmd" (
    set "MVN=.tools\apache-maven-3.9.9\bin\mvn.cmd"
)

echo [1/3] Building JAR and collecting JavaFX dependencies...
call "%MVN%" clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target\jpackage-input
if errorlevel 1 goto :fail

copy /Y "target\music-player-1.0.0.jar" "target\jpackage-input\" >nul
if errorlevel 1 goto :fail

echo [2/3] Cleaning previous app output...
if exist "target\dist" rmdir /S /Q "target\dist"

echo [3/3] Packaging standalone Windows app with jpackage...
jpackage ^
  --type app-image ^
  --name "Melody" ^
  --app-version "1.0.0" ^
  --input "target\jpackage-input" ^
  --main-jar "music-player-1.0.0.jar" ^
  --main-class "com.melody.Launcher" ^
  --dest "target\dist"
if errorlevel 1 goto :fail

echo.
echo Done! Your app is ready at: target\dist\Melody\Melody.exe
pause
exit /b 0

:fail
echo.
echo Packaging failed. Make sure JDK 17+ is installed and run.bat has been run at least once.
pause
exit /b 1