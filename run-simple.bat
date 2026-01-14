@echo off
echo Starting VoyageConnect - Simple Version...

set JAVA_HOME=C:\Java\java-1.8.0-openjdk-1.8.0.392-1.b08.redhat.windows.x86_64
set PATH=%PATH%;%JAVA_HOME%\bin
set MAVEN_PROJECTBASEDIR=%CD%

echo Java 8 configured
echo.

echo Fixing imports for Java 8...
powershell -Command "Get-ChildItem -Recurse 'src\main\java\*.java' | ForEach-Object { (Get-Content $_.FullName) -replace 'jakarta\.', 'javax.' | Set-Content $_.FullName }"

echo.
echo Compiling with simple POM...
"%JAVA_HOME%\bin\java.exe" -Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR% -cp ".mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain clean compile -q -f pom-simple.xml

if %ERRORLEVEL% neq 0 (
    echo Compilation failed
    pause
    exit /b 1
)

echo.
echo Starting VoyageConnect application...
echo Application will be available at: http://localhost:8080
echo Press Ctrl+C to stop
echo.

"%JAVA_HOME%\bin\java.exe" -Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR% -cp ".mvn\wrapper\maven-wrapper.jar" org.apache.maven.wrapper.MavenWrapperMain spring-boot:run -f pom-simple.xml

pause
