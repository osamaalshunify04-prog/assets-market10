@echo off
setlocal

set "APP_HOME=%~dp0"
set "GRADLE_VERSION=8.9"
set "GRADLE_CACHE=%USERPROFILE%\.gradle\assets-market-gradle-%GRADLE_VERSION%"
set "GRADLE_EXECUTABLE=%GRADLE_CACHE%\bin\gradle.bat"

if not exist "%GRADLE_EXECUTABLE%" (
    set "GRADLE_ZIP=%TEMP%\gradle-%GRADLE_VERSION%-bin.zip"
    powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $zip=Join-Path $env:TEMP 'gradle-%GRADLE_VERSION%-bin.zip'; Invoke-WebRequest 'https://services.gradle.org/distributions/gradle-%GRADLE_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -Force $zip '%USERPROFILE%\.gradle'; Move-Item -Force '%USERPROFILE%\.gradle\gradle-%GRADLE_VERSION%' '%GRADLE_CACHE%'; Remove-Item $zip"
    if errorlevel 1 exit /b 1
)

call "%GRADLE_EXECUTABLE%" -p "%APP_HOME%" %*
exit /b %ERRORLEVEL%
