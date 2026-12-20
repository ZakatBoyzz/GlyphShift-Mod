@echo off
setlocal
set VERSION=8.12.1
set BASE=%USERPROFILE%\.gradle\glyphshift-bootstrap
set GRADLE_HOME=%BASE%\gradle-%VERSION%
set ZIP=%BASE%\gradle-%VERSION%-bin.zip
if not exist "%GRADLE_HOME%\bin\gradle.bat" (
  where gradle >nul 2>nul
  if not errorlevel 1 (
    gradle %*
    exit /b %errorlevel%
  )
  if not exist "%BASE%" mkdir "%BASE%"
  if not exist "%ZIP%" (
    powershell -NoProfile -ExecutionPolicy Bypass -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip' -OutFile '%ZIP%'"
    if errorlevel 1 exit /b 1
  )
  powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -Path '%ZIP%' -DestinationPath '%BASE%' -Force"
  if errorlevel 1 exit /b 1
)
call "%GRADLE_HOME%\bin\gradle.bat" %*
endlocal
