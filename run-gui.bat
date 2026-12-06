@echo off
cd /d "%~dp0"
if exist "target\abac-policy-engine-0.1.0-SNAPSHOT.jar" (
  java -jar "target\abac-policy-engine-0.1.0-SNAPSHOT.jar" --gui
) else if exist "dist\abac.jar" (
  java -jar "dist\abac.jar" --gui
) else (
  echo JAR not found. Run: mvn clean package
  pause
)
