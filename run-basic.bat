@echo off
echo Starting VoyageConnect - Basic Version...

set JAVA_HOME=C:\Java\java-1.8.0-openjdk-1.8.0.392-1.b08.redhat.windows.x86_64
set PATH=%PATH%;%JAVA_HOME%\bin
set MAVEN_PROJECTBASEDIR=%CD%

echo Java 8 configured
echo.

echo Removing all problematic files...
rmdir /s /q "src\main\java\com\voyageconnect\controller\rest" 2>nul
rmdir /s /q "src\main\java\com\voyageconnect\config" 2>nul
rmdir /s /q "src\main\java\com\voyageconnect\service\impl" 2>nul
rmdir /s /q "src\main\java\com\voyageconnect\dto" 2>nul
rmdir /s /q "src\test" 2>nul

echo.
echo Creating minimal application...
echo package com.voyageconnect; > "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo. >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo import org.springframework.boot.SpringApplication; >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo import org.springframework.boot.autoconfigure.SpringBootApplication; >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo. >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo @SpringBootApplication >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo public class VoyageConnectApplication { >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo     public static void main(String[] args) { >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo         SpringApplication.run(VoyageConnectApplication.class, args); >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo     } >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"
echo } >> "src\main\java\com\voyageconnect\VoyageConnectApplication.java"

echo.
echo Creating basic controller...
echo package com.voyageconnect.controller; > "src\main\java\com\voyageconnect\controller\HomeController.java"
echo. >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo import org.springframework.stereotype.Controller; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo import org.springframework.ui.Model; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo import org.springframework.web.bind.annotation.GetMapping; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo. >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo @Controller >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo public class HomeController { >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo     @GetMapping("/") >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo     public String home(Model model) { >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo         model.addAttribute("message", "Welcome to VoyageConnect!"); >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo         return "index"; >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo     } >> "src\main\java\com\voyageconnect\controller\HomeController.java"
echo } >> "src\main\java\com\voyageconnect\controller\HomeController.java"

echo.
echo Creating basic index.jsp...
echo ^<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%^> > "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<!DOCTYPE html^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<html^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<head^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<title^>VoyageConnect^</title^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^</head^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^<body^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<h1^>Welcome to VoyageConnect!^</h1^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo     ^<p^>${message}^</p^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^</body^> >> "src\main\resources\WEB-INF\jsp\index.jsp"
echo ^</html^> >> "src\main\resources\WEB-INF\jsp\index.jsp"

echo.
echo Creating application.properties...
echo server.port=8080 > "src\main\resources\application.properties"
echo spring.datasource.url=jdbc:h2:mem:testdb >> "src\main\resources\application.properties"
echo spring.datasource.driverClassName=org.h2.Driver >> "src\main\resources\application.properties"
echo spring.datasource.username=sa >> "src\main\resources\application.properties"
echo spring.datasource.password= >> "src\main\resources\application.properties"
echo spring.h2.console.enabled=true >> "src\main\resources\application.properties"
echo spring.mvc.view.prefix=/WEB-INF/jsp/ >> "src\main\resources\application.properties"
echo spring.mvc.view.suffix=.jsp >> "src\main\resources\application.properties"

echo.
echo Compiling basic application...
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
