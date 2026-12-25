@echo off
setlocal
cd /d "%~dp0"
title Hangman Browser Server

where java > nul 2>&1
if errorlevel 1 (
    echo Java was not found. Open this project in IntelliJ and run BrowserGameServer instead.
    pause
    exit /b 1
)

java src\BrowserGameServer.java
if errorlevel 1 pause
