Set-Location $PSScriptRoot
if (Test-Path "target\abac-policy-engine-0.1.0-SNAPSHOT.jar") {
    java -jar "target\abac-policy-engine-0.1.0-SNAPSHOT.jar" --gui
} elseif (Test-Path "dist\abac.jar") {
    java -jar "dist\abac.jar" --gui
} else {
    Write-Error "JAR не найден. Выполните: mvn clean package"
}
