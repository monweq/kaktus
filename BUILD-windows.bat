@echo off
cd /d "%~dp0"
call gradlew.bat build
echo.
echo If it says BUILD SUCCESSFUL, your mod is in build\libs\kaktus-mod-1.0.0.jar
pause
