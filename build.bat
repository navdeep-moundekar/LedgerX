@echo off
setlocal
cd /d "%~dp0"
where javac >nul 2>&1 || (echo Install JDK 17 or newer and add it to PATH. & exit /b 1)
if not exist build\classes mkdir build\classes
if not exist lib mkdir lib
setlocal EnableDelayedExpansion
(for /r src\main\java %%F in (*.java) do (set "srcfile=%%F" & echo "!srcfile:\=/!")) > build\sources.txt
endlocal
javac --release 17 -encoding UTF-8 -d build\classes @build\sources.txt
if errorlevel 1 exit /b 1
echo Build successful.
