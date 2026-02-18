@echo off
setlocal enabledelayedexpansion
cls

echo ============================================
echo      RFID ATTENDANCE SYSTEM COMPILER
echo ============================================
echo.

cd /d "%~dp0"

REM Clean bin directory
echo [STEP 1] Cleaning old compiled files...
if exist bin (
    rmdir /s /q bin
    echo        Removed old bin directory
) else (
    echo        No previous bin directory found
)
mkdir bin 2>nul
mkdir bin\util 2>nul
mkdir bin\model 2>nul
mkdir bin\database 2>nul
mkdir bin\service 2>nul
mkdir bin\ui 2>nul
echo        Created fresh bin directory
echo.

REM Set classpath
set CP=lib\*

REM Check if source files exist
if not exist src\Main.java (
    echo ERROR: No source files found in 'src' folder.
    echo Please ensure your Java files are in the 'src' folder.
    pause
    exit /b
)

echo [STEP 2] Compiling source files...
echo.

REM Try single-pass compilation first
javac -d bin -cp "%CP%;." src\Main.java src\util\*.java src\model\*.java src\database\*.java src\service\*.java src\ui\*.java 2>compile_errors.tmp

if errorlevel 1 (
    echo Single-pass compilation failed. Trying multi-pass mode...
    echo.
    
    REM Step 1: Util
    echo Compiling Utility Classes...
    javac -d bin -cp "%CP%;." src\util\*.java 2>util_errors.tmp
    
    REM Step 2: Model
    echo Compiling Model Classes...
    javac -d bin -cp "%CP%;.;bin" src\model\*.java 2>model_errors.tmp
    
    REM Step 3: Database
    echo Compiling Database Classes...
    javac -d bin -cp "%CP%;.;bin" src\database\*.java 2>database_errors.tmp
    
    REM Step 4: Service
    echo Compiling Service Classes...
    javac -d bin -cp "%CP%;.;bin" src\service\*.java 2>service_errors.tmp
    
    REM Step 5: UI
    echo Compiling UI Classes...
    javac -d bin -cp "%CP%;.;bin" src\ui\*.java 2>ui_errors.tmp
    
    REM Step 6: Main
    echo Compiling Main Entry Point...
    javac -d bin -cp "%CP%;.;bin" src\Main.java 2>main_errors.tmp
)

echo.
echo [STEP 3] Verifying compilation...
echo.

if exist bin\Main.class (
    echo SUCCESS: Main.class compiled
) else (
    echo FAILED: Main.class NOT FOUND
)

if exist bin\ui\MainFrame.class (
    echo SUCCESS: MainFrame.class compiled
) else (
    echo FAILED: MainFrame.class NOT FOUND
)

echo.
echo ============================================
echo              COMPILATION COMPLETE
echo ============================================
echo.
echo Check the messages above for any errors.
echo.
pause