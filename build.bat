@echo off
setlocal EnableDelayedExpansion
title Ethane - Build
pushd "%~dp0"

:: Builds the Ethane client into out\Ethane.jar, the file you drop into a Fabric mods folder.
::   build.bat            build out\Ethane.jar
::   build.bat run        build, then start Minecraft with Ethane loaded (dev client)
::   build.bat clean      delete every build output, then build from scratch
::   add /nopause to any of these to skip the "press any key" at the end

set "TASK=build"
set "PAUSE_AT_END=1"
for %%A in (%*) do (
    if /i "%%~A"=="run" set "TASK=run"
    if /i "%%~A"=="clean" set "TASK=clean"
    if /i "%%~A"=="/nopause" set "PAUSE_AT_END="
)

:: ---------------------------------------------------------------- Java check
:: Gradle needs a JDK (not just a JRE), version 21 or newer.
set "JAVA_EXE=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
set "JAVA_INFO=%TEMP%\ethane-java-version.txt"
"%JAVA_EXE%" -version 2> "%JAVA_INFO%"
if errorlevel 1 (
    echo [ERROR] Java was not found.
    echo         Install a JDK 21, for example Temurin 21 from https://adoptium.net/temurin/releases/?version=21
    echo         and tick "Set JAVA_HOME" in its installer. Then run build.bat again.
    goto fail
)
:: The first line reads e.g.  openjdk version "21.0.5" 2024-10-15  (or "1.8.0_402" for Java 8).
set "JAVA_VER="
set "JAVA_MAJOR="
for /f "usebackq tokens=3" %%V in (`findstr /i "version" "%JAVA_INFO%"`) do if not defined JAVA_VER set "JAVA_VER=%%~V"
del "%JAVA_INFO%" >nul 2>&1
for /f "delims=." %%M in ("%JAVA_VER%") do set "JAVA_MAJOR=%%M"
if not defined JAVA_MAJOR set "JAVA_MAJOR=0"
if %JAVA_MAJOR% LSS 21 (
    echo [ERROR] Found Java %JAVA_VER%, but Ethane needs Java 21 or newer.
    echo         Install a JDK 21 from https://adoptium.net/temurin/releases/?version=21
    echo         and point JAVA_HOME at it.
    goto fail
)
echo Using Java %JAVA_VER%

:: ---------------------------------------------------------------- Gradle
:: The first run downloads Gradle, Minecraft and the libraries (a few hundred MB) and takes a while.
if /i "%TASK%"=="clean" (
    call "%~dp0gradlew.bat" clean --console=plain || goto fail
    set "TASK=build"
)

if /i "%TASK%"=="run" (
    echo Starting Minecraft with Ethane. Close the game window to come back here.
    call "%~dp0gradlew.bat" runClient --console=plain || goto fail
    goto done
)

call "%~dp0gradlew.bat" build --console=plain || goto fail

:: build\libs holds the mod jar plus a -sources jar; copy the mod jar to out\Ethane.jar.
set "JAR="
for %%F in (build\libs\*.jar) do (
    set "NAME=%%~nF"
    if "!NAME:-sources=!"=="!NAME!" set "JAR=%%F"
)
if not defined JAR (
    echo [ERROR] The build finished but no jar was found in build\libs.
    goto fail
)
if not exist out mkdir out
copy /y "%JAR%" "out\Ethane.jar" >nul || goto fail

echo.
echo   Built out\Ethane.jar  (from %JAR%)
echo   Put it in your mods folder next to Fabric API, or upload it to the JAR release
echo   on GitHub so the Ethane Launcher picks it up.
echo.

:done
if defined PAUSE_AT_END pause
popd
exit /b 0

:fail
echo.
echo [ERROR] Build failed. Scroll up for the first error.
if defined PAUSE_AT_END pause
popd
exit /b 1
