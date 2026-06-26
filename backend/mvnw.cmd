@echo off
setlocal
where mvn >NUL 2>NUL
if %ERRORLEVEL%==0 (
  mvn %*
  exit /b %ERRORLEVEL%
)
set MAVEN_VERSION=3.9.9
set MAVEN_DIR=%USERPROFILE%\.ezcart\apache-maven-%MAVEN_VERSION%
set MAVEN_BIN=%MAVEN_DIR%\bin\mvn.cmd
if not exist "%MAVEN_BIN%" (
  echo Maven was not found. Downloading Apache Maven %MAVEN_VERSION%...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "New-Item -ItemType Directory -Force -Path $env:USERPROFILE\.ezcart | Out-Null; Invoke-WebRequest -Uri https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip -OutFile $env:USERPROFILE\.ezcart\maven.zip; Expand-Archive -Force $env:USERPROFILE\.ezcart\maven.zip $env:USERPROFILE\.ezcart"
)
"%MAVEN_BIN%" %*
