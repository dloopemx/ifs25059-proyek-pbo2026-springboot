@echo off
setlocal
set "BASE_DIR=%~dp0"
set "MAVEN_VERSION=3.9.11"
set "LOCAL_MAVEN=%BASE_DIR%.mvn\wrapper\apache-maven-%MAVEN_VERSION%\bin\mvn.cmd"
if exist "%LOCAL_MAVEN%" (
  call "%LOCAL_MAVEN%" -f "%BASE_DIR%pom.xml" %*
  exit /b %ERRORLEVEL%
)
where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
  call mvn -f "%BASE_DIR%pom.xml" %*
  exit /b %ERRORLEVEL%
)
where powershell >nul 2>nul
if not %ERRORLEVEL% EQU 0 (
  echo PowerShell tidak ditemukan. Pasang Maven %MAVEN_VERSION% secara manual.
  exit /b 1
)
echo Mengunduh Apache Maven %MAVEN_VERSION%...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $base='%BASE_DIR%'; $dir=Join-Path $base '.mvn\wrapper'; New-Item -ItemType Directory -Force -Path $dir ^| Out-Null; $zip=Join-Path $dir 'apache-maven-%MAVEN_VERSION%-bin.zip'; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -LiteralPath $zip -DestinationPath $dir -Force"
if not %ERRORLEVEL% EQU 0 exit /b %ERRORLEVEL%
call "%LOCAL_MAVEN%" -f "%BASE_DIR%pom.xml" %*
exit /b %ERRORLEVEL%
