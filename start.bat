@echo off
echo =======================================================================
echo Building Software Development Document Environment...
echo =======================================================================
call mvn clean package -DskipTests
if %ERRORLEVEL% neq 0 (
    echo [ERROR] Maven build failed.
    pause
    exit /b %ERRORLEVEL%
)

echo =======================================================================
echo Starting Application...
echo =======================================================================
java -jar target/sdm-1.0.0.jar
pause
