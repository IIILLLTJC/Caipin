$ErrorActionPreference = 'Stop'

$javaHome = 'G:\Data\Java17'
$jarPath = Join-Path $PSScriptRoot 'target\enterprise-canteen-management-system-0.0.1-SNAPSHOT.jar'

if (!(Test-Path $javaHome)) {
    throw "Java 17 path not found: $javaHome"
}

$env:JAVA_HOME = $javaHome
$env:Path = (Join-Path $javaHome 'bin') + ';' + $env:Path

Write-Host '[1/2] Packaging project...'
mvn -DskipTests package

if (!(Test-Path $jarPath)) {
    throw "Jar not found: $jarPath"
}

Write-Host '[2/2] Starting application...'
& (Join-Path $javaHome 'bin\java.exe') -jar $jarPath --spring.profiles.active=dev