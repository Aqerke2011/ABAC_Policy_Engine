@echo off
cd /d "%~dp0"
call mvn -q package -DskipTests
if errorlevel 1 pause & exit /b 1
java -jar target\abac-policy-engine-0.1.0-SNAPSHOT.jar --web
pause
