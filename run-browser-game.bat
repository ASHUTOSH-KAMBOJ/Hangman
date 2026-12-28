@echo off
setlocal
cd /d "%~dp0"
title Hangman Browser Server
call gradlew.bat runBrowser
if errorlevel 1 pause
