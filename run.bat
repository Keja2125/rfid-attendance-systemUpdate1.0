::[Bat To Exe Converter]
::
::YAwzoRdxOk+EWAjk
::fBw5plQjdCyDJGyX8VAjFBlbTgabAE+/Fb4I5/jH/eyOpgAcQPY6dova1LeLbfMK+VHheKoB+V111sIPA3s=
::YAwzuBVtJxjWCl3EqQJgSA==
::ZR4luwNxJguZRRnk
::Yhs/ulQjdF+5
::cxAkpRVqdFKZSDk=
::cBs/ulQjdF+5
::ZR41oxFsdFKZSDk=
::eBoioBt6dFKZSDk=
::cRo6pxp7LAbNWATEpCI=
::egkzugNsPRvcWATEpCI=
::dAsiuh18IRvcCxnZtBJQ
::cRYluBh/LU+EWAnk
::YxY4rhs+aU+JeA==
::cxY6rQJ7JhzQF1fEqQJQ
::ZQ05rAF9IBncCkqN+0xwdVs0
::ZQ05rAF9IAHYFVzEqQJQ
::eg0/rx1wNQPfEVWB+kM9LVsJDGQ=
::fBEirQZwNQPfEVWB+kM9LVsJDGQ=
::cRolqwZ3JBvQF1fEqQJQ
::dhA7uBVwLU+EWDk=
::YQ03rBFzNR3SWATElA==
::dhAmsQZ3MwfNWATElA==
::ZQ0/vhVqMQ3MEVWAtB9wSA==
::Zg8zqx1/OA3MEVWAtB9wSA==
::dhA7pRFwIByZRRnk
::Zh4grVQjdCyDJGyX8VAjFBlbTgabAE+/Fb4I5/jH/eyOpgAcQPY6dova1LeLbfMK+VHheKoG01BbgIUJFB44
::YB416Ek+ZG8=
::
::
::978f952a14a936cc963da21a135fa983
@echo off
title RFID Attendance System
echo ========================================
echo   RFID ATTENDANCE SYSTEM
echo   St. Nazareth Learning Center
echo ========================================
echo.

REM Check if compiled
if not exist "bin\Main.class" (
    echo ERROR: Project not compiled!
    echo Please run compile.bat first.
    echo.
    pause
    exit /b 1
)

REM Set classpath - ORDER IS IMPORTANT!
set CLASSPATH=^
bin;^
lib\mysql-connector-j-8.3.0.jar;^
lib\javax.mail.jar;^
lib\activation.jar;^
resources

REM Load MySQL driver explicitly before starting
echo Loading database drivers...
java -cp "lib\mysql-connector-j-8.3.0.jar" com.mysql.cj.jdbc.Driver 2>nul
if errorlevel 1 (
    echo WARNING: Could not load MySQL driver from JAR
    echo The JAR file might be corrupted or missing.
    echo.
)

REM Run the application
echo.
echo Starting application...
echo.
java -cp "%CLASSPATH%" Main

REM Check exit code
if errorlevel 1 (
    echo.
    echo ========================================
    echo APPLICATION EXITED WITH ERROR!
    echo ========================================
    echo Exit code: %errorlevel%
    echo.
    echo Possible issues:
    echo 1. Database not running/configured
    echo 2. config.properties missing or incorrect
    echo 3. Missing JAR files in lib folder
    echo.
    echo Check that these files exist:
    echo - lib\mysql-connector-j-8.3.0.jar
    echo - lib\javax.mail.jar
    echo - lib\activation.jar
    echo - resources\config.properties
    echo.
    pause
    exit /b %errorlevel%
) else (
    echo.
    echo ========================================
    echo Application closed successfully.
    echo ========================================
    echo.
    pause
)