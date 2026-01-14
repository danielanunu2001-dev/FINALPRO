@echo off
echo Testing VoyageConnect project structure and dependencies...
echo.

echo Checking project structure...
if not exist "src\main\java\com\voyageconnect" (
    echo ERROR: Main source directory not found
    pause
    exit /b 1
)

if not exist "src\test\java\com\voyageconnect" (
    echo ERROR: Test source directory not found
    pause
    exit /b 1
)

echo ✓ Project structure OK

echo.
echo Checking key files...
if not exist "pom.xml" (
    echo ERROR: pom.xml not found
    pause
    exit /b 1
)

if not exist "src\main\java\com\voyageconnect\VoyageConnectApplication.java" (
    echo ERROR: Main application class not found
    pause
    exit /b 1
)

echo ✓ Key files OK

echo.
echo Checking test files...
if not exist "src\test\java\com\voyageconnect\service\UserServiceTest.java" (
    echo ERROR: UserServiceTest not found
    pause
    exit /b 1
)

echo ✓ Test files OK

echo.
echo Checking dependencies...
if not exist ".mvn\wrapper\maven-wrapper.jar" (
    echo Downloading Maven wrapper...
    if not exist ".mvn\wrapper" mkdir ".mvn\wrapper"
    powershell -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.1.0/maven-wrapper-3.1.0.jar' -OutFile '.mvn\wrapper\maven-wrapper.jar'"
    if %ERRORLEVEL% neq 0 (
        echo ERROR: Failed to download Maven wrapper
        pause
        exit /b 1
    )
)

echo ✓ Maven wrapper OK

echo.
echo Attempting to compile without Java PATH check...
.\mvnw.cmd.cmd compile -q 2>nul
if %ERRORLEVEL% neq 0 (
    echo ⚠ Compilation failed - Java may not be properly installed
    echo Please ensure Java 21+ is installed and JAVA_HOME is set
    pause
    exit /b 1
)

echo ✓ Compilation successful!

echo.
echo ========================================
echo VoyageConnect project validation PASSED
echo ========================================
echo.
echo Next steps:
echo 1. Install Java 21+ if not already installed
echo 2. Set JAVA_HOME environment variable
echo 3. Add Java bin directory to PATH
echo 4. Run: .\mvnw.cmd spring-boot:run
echo.
pause
