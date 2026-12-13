@echo off
setlocal
pushd "%~dp0" || exit /b 1

call :checkjdk
if not errorlevel 1 goto findmaven
set "JAVA_HOME=%ProgramFiles%\JetBrains\PyCharm Community Edition 2024.2.1\jbr"
call :checkjdk
if not errorlevel 1 goto findmaven
for /f "delims=" %%J in ('where.exe javac.exe 2^>nul') do (
    for %%D in ("%%~dpJ..") do set "JAVA_HOME=%%~fD"
    call :checkjdk
    if not errorlevel 1 goto findmaven
)
echo [ERROR] JDK 17+ was not found. Set JAVA_HOME to the JDK folder.
popd
exit /b 1

:findmaven
set "PATH=%JAVA_HOME%\bin;%PATH%"
set "LAB_MAVEN="
for /f "delims=" %%M in ('where.exe mvn.cmd 2^>nul') do if not defined LAB_MAVEN set "LAB_MAVEN=%%M"
if not defined LAB_MAVEN if exist "C:\Temp\selenium-tools\apache-maven-3.10.2\bin\mvn.cmd" set "LAB_MAVEN=C:\Temp\selenium-tools\apache-maven-3.10.2\bin\mvn.cmd"
if defined LAB_MAVEN goto run
echo [ERROR] Maven was not found. Add the Maven bin folder to PATH.
popd
exit /b 1

:run
call "%LAB_MAVEN%" -version
if errorlevel 1 goto done
if "%~1"=="" (
    call "%LAB_MAVEN%" "-Dscreenshots=true" test
) else (
    call "%LAB_MAVEN%" "-Dscreenshots=true" "-Dtest=%~1" test
)

:done
set "LAB_RESULT=%ERRORLEVEL%"
popd
exit /b %LAB_RESULT%

:checkjdk
if not defined JAVA_HOME exit /b 1
if not exist "%JAVA_HOME%\bin\javac.exe" exit /b 1
powershell.exe -NoProfile -Command "$v = & (Join-Path $env:JAVA_HOME 'bin/javac.exe') -version 2>&1; if (($v -join ' ') -match 'javac\s+(\d+)' -and [int]$Matches[1] -ge 17) { exit 0 }; exit 1"
exit /b %ERRORLEVEL%
