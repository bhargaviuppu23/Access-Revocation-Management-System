@echo off
setlocal
set "MAVEN_VERSION=3.9.9"
set "MAVEN_HOME=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MAVEN_EXE=%MAVEN_HOME%\bin\mvn.cmd"

if not exist "%MAVEN_EXE%" (
    echo Maven %MAVEN_VERSION% is not present. Downloading it to your user profile...
    powershell -NoProfile -ExecutionPolicy Bypass -Command ^
      "$ErrorActionPreference='Stop'; $base=Join-Path $env:USERPROFILE '.m2\wrapper\dists'; New-Item -ItemType Directory -Force -Path $base | Out-Null; $zip=Join-Path $env:TEMP 'apache-maven-%MAVEN_VERSION%-bin.zip'; Invoke-WebRequest 'https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -Path $zip -DestinationPath $base -Force; Move-Item (Join-Path $base 'apache-maven-%MAVEN_VERSION%') '%MAVEN_HOME%' -Force"
    if errorlevel 1 (
        echo Maven download failed. Check your internet connection and try again.
        exit /b 1
    )
)

call "%MAVEN_EXE%" %*
exit /b %ERRORLEVEL%
