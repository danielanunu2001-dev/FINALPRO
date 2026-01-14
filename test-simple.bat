@echo off
echo Testing without JAVA_HOME requirement...

echo Creating simple test to check compilation...
echo.

echo Checking if Java is available...
java -version
if %ERRORLEVEL% neq 0 (
    echo Java not found in PATH. Please install Java 21+.
    pause
    exit /b 1
)

echo.
echo Checking if Maven wrapper is available...
if not exist ".\mvnw.cmd" (
    echo Maven wrapper not found.
    pause
    exit /b 1
)

echo.
echo Running simple compilation test...
.\mvnw.cmd compile -q

if %ERRORLEVEL% neq 0 (
    echo Compilation failed.
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.
echo You can now run the application with:
echo .\mvnw.cmd spring-boot:run
echo.
pause
