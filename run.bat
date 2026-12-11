@echo off
rem Run CollabHub (builds first if the jar is missing). Requires Java 11+.
cd /d "%~dp0"
if not exist CollabHub.jar call build.bat
java -jar CollabHub.jar
