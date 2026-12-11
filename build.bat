@echo off
rem Build CollabHub (requires JDK 11+). Produces CollabHub.jar
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 goto :fail
where jar >nul 2>nul
if errorlevel 1 (
  for %%I in (javac.exe) do set "JDKBIN=%%~dp$PATH:I"
  "%JDKBIN%jar.exe" cfe CollabHub.jar collabhub.Main -C out collabhub
) else (
  jar cfe CollabHub.jar collabhub.Main -C out collabhub
)
echo Built CollabHub.jar - run it with: java -jar CollabHub.jar
goto :eof
:fail
echo Build failed. Make sure a JDK (javac) is on your PATH.
exit /b 1
