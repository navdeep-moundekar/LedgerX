@echo off
setlocal
cd /d "%~dp0"
call build.bat
if errorlevel 1 exit /b 1
if not exist build\tests mkdir build\tests
setlocal EnableDelayedExpansion
(for /r src\test\java %%F in (*.java) do (set "srcfile=%%F" & echo "!srcfile:\=/!")) > build\tests.txt
endlocal
javac --release 17 -encoding UTF-8 -cp "build\classes" -d build\tests @build\tests.txt
if errorlevel 1 exit /b 1
java -cp "build\classes;build\tests" com.ledgerx.UnitChecks
if errorlevel 1 exit /b 1
if /i "%~1"=="integration" java -cp "build\classes;build\tests;lib\*;target\ledgerx-1.0.0.jar" com.ledgerx.IntegrationChecks
