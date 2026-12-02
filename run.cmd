@echo off
setlocal
pushd "%~dp0" || exit /b 1
set "JAVA=java"
set "JAVAC=javac"
set "JAR=jar"
if not defined JAVA_HOME goto checkjdk
if not exist "%JAVA_HOME%\bin\javac.exe" goto checkjdk
set "JAVA=%JAVA_HOME%\bin\java.exe"
set "JAVAC=%JAVA_HOME%\bin\javac.exe"
set "JAR=%JAVA_HOME%\bin\jar.exe"
:checkjdk
"%JAVAC%" -version >nul 2>nul
if errorlevel 1 (
    echo JDK 21 or newer is required. Install it and reopen PowerShell or set JAVA_HOME.
    goto failed
)
if not exist build\classes mkdir build\classes
"%JAVAC%" --release 21 -encoding UTF-8 -d build\classes src\billiards\*.java
if errorlevel 1 goto failed
"%JAR%" --create --file build\billiards.jar --main-class billiards.BilliardsApp -C build\classes .
if errorlevel 1 goto failed
if /i "%~1"=="build" goto done
if /i "%~1"=="test" goto tests
"%JAVA%" -jar build\billiards.jar
if errorlevel 1 goto failed
goto done
:tests
if not exist build\test-classes mkdir build\test-classes
"%JAVAC%" --release 21 -encoding UTF-8 -cp build\classes -d build\test-classes test\billiards\ModelChecks.java
if errorlevel 1 goto failed
if "%~2"=="" (
    "%JAVA%" -Djava.awt.headless=true -cp "build\classes;build\test-classes" billiards.ModelChecks
) else (
    "%JAVA%" -Djava.awt.headless=true -cp "build\classes;build\test-classes" billiards.ModelChecks "%~2"
)
if errorlevel 1 goto failed
:done
popd
exit /b 0
:failed
popd
exit /b 1
